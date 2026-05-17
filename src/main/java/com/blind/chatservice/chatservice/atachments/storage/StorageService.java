package com.blind.chatservice.chatservice.atachments.storage;


import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import io.minio.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket.attachments}")
    private String bucket;

    @PostConstruct
    public void initBucket() {

        try {

            boolean exists =
                    minioClient.bucketExists(
                            BucketExistsArgs.builder()
                                    .bucket(bucket)
                                    .build()
                    );

            if (!exists) {

                minioClient.makeBucket(
                        MakeBucketArgs.builder()
                                .bucket(bucket)
                                .build()
                );

                log.info(
                        "Created bucket: {}",
                        bucket
                );
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to initialize bucket",
                    e
            );
        }
    }

    public StoredFiles store(
            EncryptedFiles images
    ) {

        try {

            String thumbKey =
                    "thumbs/"
                            + UUID.randomUUID()
                            + ".webp";

            String optimizedKey =
                    "optimized/"
                            + UUID.randomUUID()
                            + ".webp";

            uploadFile(
                    images.encryptedThumbnailObjectKey(),
                    thumbKey
            );

            uploadFile(
                    images.encryptedOptimizedObjectKey(),
                    optimizedKey
            );

            return new StoredFiles(
                    thumbKey,
                    optimizedKey
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Storage failed",
                    e
            );
        }
    }

    private void uploadFile(
            String filePath,
            String objectKey
    ) throws Exception {

        minioClient.uploadObject(
                UploadObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .filename(filePath)
                        .build()
        );

        log.info(
                "Uploaded object: {}",
                objectKey
        );
    }
}