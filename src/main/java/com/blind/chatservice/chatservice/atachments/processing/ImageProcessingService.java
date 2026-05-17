package com.blind.chatservice.chatservice.atachments.processing;


import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageProcessingService {

    private final MinioClient minioClient;

    @Value("${app.upload.processed-dir}")
    private String processedDir;

    @Value("${minio.bucket.attachments}")
    private String bucket;

    private void convertToWebP(
            Path input,
            Path output
    ) {

        try {

            ProcessBuilder builder =
                    new ProcessBuilder(
                            "cwebp",
                            "-q",
                            "85",
                            input.toString(),
                            "-o",
                            output.toString()
                    );

            Process process =
                    builder.start();

            int exitCode =
                    process.waitFor();

            if (exitCode != 0) {

                throw new RuntimeException(
                        "WebP conversion failed"
                );
            }

            log.info(
                    "Converted to WebP: {}",
                    output
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to convert WebP",
                    e
            );
        }
    }

    public ProcessedImages process(
            String originalObjectKey
    ) {

        Path localOriginal = null;

        try {

            // create processed directory
            Path outputDir =
                    Path.of(processedDir);

            Files.createDirectories(outputDir);

            // download original image from MinIO
            localOriginal =
                    Files.createTempFile(
                            "original-",
                            ".jpg"
                    );

            try (
                    var stream =
                            minioClient.getObject(
                                    io.minio.GetObjectArgs
                                            .builder()
                                            .bucket(bucket)
                                            .object(originalObjectKey)
                                            .build()
                            )
            ) {

                Files.copy(
                        stream,
                        localOriginal,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

            String baseName =
                    UUID.randomUUID().toString();

            Path tempThumb =
                    outputDir.resolve(
                            baseName + "-thumb.jpg"
                    );

            Path tempOptimized =
                    outputDir.resolve(
                            baseName + "-optimized.jpg"
                    );

            Path thumbnailPath =
                    outputDir.resolve(
                            baseName + "-thumb.webp"
                    );

            Path optimizedPath =
                    outputDir.resolve(
                            baseName + "-optimized.webp"
                    );

            // generate thumbnail jpg
            Thumbnails.of(localOriginal.toFile())
                    .size(300, 300)
                    .outputQuality(0.8)
                    .toFile(tempThumb.toFile());

            // generate optimized jpg
            Thumbnails.of(localOriginal.toFile())
                    .size(1200, 1200)
                    .outputQuality(0.85)
                    .toFile(tempOptimized.toFile());

            // convert thumbnail to webp
            convertToWebP(
                    tempThumb,
                    thumbnailPath
            );

            // convert optimized to webp
            convertToWebP(
                    tempOptimized,
                    optimizedPath
            );

            String thumbnailObjectKey =
                    "processed/"
                            + baseName
                            + "-thumb.webp";

            String optimizedObjectKey =
                    "processed/"
                            + baseName
                            + "-optimized.webp";

            uploadProcessedFile(
                    thumbnailPath,
                    thumbnailObjectKey
            );

            uploadProcessedFile(
                    optimizedPath,
                    optimizedObjectKey
            );

            // cleanup temp jpg files
            Files.deleteIfExists(tempThumb);
            Files.deleteIfExists(tempOptimized);

            // cleanup downloaded original
            Files.deleteIfExists(localOriginal);

            log.info(
                    "Generated thumbnail: {}",
                    thumbnailPath
            );

            log.info(
                    "Generated optimized image: {}",
                    optimizedPath
            );

            return new ProcessedImages(
                    thumbnailObjectKey,
                    optimizedObjectKey
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Image processing failed",
                    e
            );
        }
    }

    private void uploadProcessedFile(
            Path file,
            String objectKey
    ) throws Exception {

        minioClient.putObject(
                io.minio.PutObjectArgs
                        .builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .stream(
                                Files.newInputStream(file),
                                Files.size(file),
                                -1
                        )
                        .contentType("image/webp")
                        .build()
        );
    }
}