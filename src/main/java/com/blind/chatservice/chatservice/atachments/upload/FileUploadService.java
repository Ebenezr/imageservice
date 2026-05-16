package com.blind.chatservice.chatservice.atachments.upload;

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

    @Value("${app.upload.temp-dir}")
    private String uploadDir;

    public Mono<Path> saveTempFile(
            FilePart filePart
    ) {

        return Mono.fromCallable(() -> {

            Path uploadPath =
                    Path.of(uploadDir);

            Files.createDirectories(uploadPath);

            String generatedName =
                    UUID.randomUUID() + "-"
                            + filePart.filename();

            Path destination =
                    uploadPath.resolve(generatedName);

            return destination;

        }).flatMap(destination ->
                filePart.transferTo(destination)
                        .thenReturn(destination)
        );
    }
}