package com.blind.chatservice.chatservice.atachments.download;

import com.blind.chatservice.chatservice.atachments.encryption.security.KeyManagementService;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentEntity;
import com.blind.chatservice.chatservice.atachments.persistence.AttachmentRepository;
import com.blind.chatservice.chatservice.atachments.persistence.encryption.AttachmentEncryptionEntity;
import com.blind.chatservice.chatservice.atachments.persistence.encryption.AttachmentEncryptionRepository;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.InputStream;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AttachmentDownloadService {

    private static final int GCM_TAG_LENGTH =
            128;

    private final AttachmentRepository
            attachmentRepository;

    private final AttachmentEncryptionRepository
            encryptionRepository;

    private final KeyManagementService
            keyManagementService;

    private final MinioClient
            minioClient;

    public Mono<DownloadResult> download(
            String attachmentId
    ) {

        Mono<AttachmentEntity> attachmentMono =
                attachmentRepository.findByAttachmentId(
                        attachmentId
                );

        Mono<AttachmentEncryptionEntity> encryptionMono =
                encryptionRepository.findByAttachmentId(
                        attachmentId
                );

        return Mono.zip(
                attachmentMono,
                encryptionMono
        ).map(tuple -> {

            AttachmentEntity attachment =
                    tuple.getT1();

            AttachmentEncryptionEntity encryption =
                    tuple.getT2();

            try {

                SecretKey dek =
                        keyManagementService
                                .decryptDataKey(
                                        encryption.getEncryptedDek()
                                );

                byte[] iv =
                        Base64.getDecoder()
                                .decode(
                                        encryption.getIv()
                                );

                InputStream encryptedStream =
                        minioClient.getObject(
                                GetObjectArgs.builder()
                                        .bucket("attachments")
                                        .object(
                                                attachment.getOptimizedObjectKey()
                                        )
                                        .build()
                        );

                Cipher cipher =
                        Cipher.getInstance(
                                encryption.getAlgorithm()
                        );

                cipher.init(
                        Cipher.DECRYPT_MODE,
                        dek,
                        new GCMParameterSpec(
                                GCM_TAG_LENGTH,
                                iv
                        )
                );

                CipherInputStream decryptedStream =
                        new CipherInputStream(
                                encryptedStream,
                                cipher
                        );

                return new DownloadResult(
                        attachment,
                        decryptedStream
                );

            } catch (Exception e) {

                throw new RuntimeException(
                        "Download failed",
                        e
                );
            }
        });
    }


    public Mono<InputStream> thumbnail(
            String attachmentId
    ) {

        return attachmentRepository
                .findByAttachmentId(
                        attachmentId
                )
                .handle((attachment, sink) -> {

                    try {

                        sink.next(minioClient.getObject(
                                GetObjectArgs.builder()
                                        .bucket("attachments")
                                        .object(
                                                attachment.getThumbnailObjectKey()
                                        )
                                        .build()
                        ));

                    } catch (Exception e) {

                        sink.error(new RuntimeException(
                                "Thumbnail download failed",
                                e
                        ));
                    }
                });
    }
}