package com.blind.chatservice.chatservice.atachments.upload;

import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.upload.model.UploadedOriginal;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final MinioClient minioClient;

    @Value("${app.upload.temp-dir}")
    private String uploadDir;

    @Value("${minio.bucket.attachments}")
    private String bucket;



    public UploadedOriginal uploadOriginal(
            UploadRequest request
    ) {

        try {

            String objectKey =
                    "originals/"
                            + request.metadata()
                            .attachmentId()
                            + "-"
                            + request.metadata()
                            .originalFilename();

            Path filePath =
                    Path.of(
                            request.tempFilePath()
                    );

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectKey)
                            .stream(
                                    Files.newInputStream(
                                            filePath
                                    ),
                                    Files.size(filePath),
                                    -1
                            )
                            .contentType(
                                    request.metadata()
                                            .mimeType()
                            )
                            .build()
            );

            return new UploadedOriginal(
                    objectKey
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to upload original file",
                    e
            );
        }
    }

    public Mono<Path> saveTempFile(
            FilePart filePart
    ) {

        return Mono.fromCallable(() -> {

            Path uploadPath =
                    Path.of(uploadDir);

            Files.createDirectories(uploadPath);

            String generatedName =
                    UUID.randomUUID()
                            + "-"
                            + filePart.filename();

            Path destination =
                    uploadPath.resolve(
                            generatedName
                    );

            return destination;

        }).flatMap(destination ->
                filePart.transferTo(destination)
                        .thenReturn(destination)
        );
    }




}