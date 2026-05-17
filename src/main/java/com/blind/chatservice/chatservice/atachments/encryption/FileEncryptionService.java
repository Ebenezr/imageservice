package com.blind.chatservice.chatservice.atachments.encryption;

import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptionMetadata;
import com.blind.chatservice.chatservice.atachments.encryption.security.KeyManagementService;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileEncryptionService {

    private final MinioClient minioClient;

    private static final String ALGORITHM =
            "AES/GCM/NoPadding";

    private static final int GCM_TAG_LENGTH =
            128;

    @Value("${minio.bucket.attachments}")
    private String bucket;

    @Value("${app.upload.encrypted-dir}")
    private String encryptedDir;

    private final KeyManagementService
            keyManagementService;

    public EncryptedFiles encrypt(
            ProcessedImages images
    ) {

        try {

            Files.createDirectories(
                    Path.of(encryptedDir)
            );

            SecretKey dataKey =
                    keyManagementService
                            .generateDataKey();

            byte[] iv = new byte[12];

            new SecureRandom()
                    .nextBytes(iv);

            String baseName =
                    UUID.randomUUID()
                            .toString();

            Path encryptedThumb =
                    Path.of(encryptedDir)
                            .resolve(
                                    baseName
                                            + "-thumb.enc"
                            );

            Path encryptedOptimized =
                    Path.of(encryptedDir)
                            .resolve(
                                    baseName
                                            + "-optimized.enc"
                            );

            Path localThumbnail =
                    downloadObject(
                            images.thumbnailObjectKey()
                    );

            Path localOptimized =
                    downloadObject(
                            images.optimizedObjectKey()
                    );

            encryptFile(
                    localThumbnail.toString(),
                    encryptedThumb,
                    dataKey,
                    iv
            );

            encryptFile(
                    localOptimized.toString(),
                    encryptedOptimized,
                    dataKey,
                    iv
            );

            String encryptedDek =
                    keyManagementService
                            .encryptDataKey(
                                    dataKey
                            );

            EncryptionMetadata metadata =
                    new EncryptionMetadata(
                            encryptedDek,
                            Base64.getEncoder()
                                    .encodeToString(iv),
                            ALGORITHM
                    );

            return new EncryptedFiles(
                    encryptedThumb.toString(),
                    encryptedOptimized.toString(),
                    metadata
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Encryption failed",
                    e
            );
        }
    }

    private void encryptFile(
            String inputFile,
            Path outputFile,
            SecretKey key,
            byte[] iv
    ) throws Exception {

        Cipher cipher =
                Cipher.getInstance(
                        ALGORITHM
                );

        cipher.init(
                Cipher.ENCRYPT_MODE,
                key,
                new GCMParameterSpec(
                        GCM_TAG_LENGTH,
                        iv
                )
        );

        try (
                FileInputStream fis =
                        new FileInputStream(
                                inputFile
                        );

                FileOutputStream fos =
                        new FileOutputStream(
                                outputFile.toFile()
                        )
        ) {

            byte[] inputBytes =
                    fis.readAllBytes();

            byte[] encryptedBytes =
                    cipher.doFinal(inputBytes);

            fos.write(encryptedBytes);
        }

        log.info(
                "Encrypted file: {}",
                outputFile
        );
    }


    private Path downloadObject(
            String objectKey
    ) throws Exception {

        Path tempFile =
                Files.createTempFile(
                        "encrypt-",
                        ".webp"
                );

        try (
                var stream =
                        minioClient.getObject(
                                io.minio.GetObjectArgs
                                        .builder()
                                        .bucket(bucket)
                                        .object(objectKey)
                                        .build()
                        )
        ) {

            Files.copy(
                    stream,
                    tempFile,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
        }

        return tempFile;
    }
}