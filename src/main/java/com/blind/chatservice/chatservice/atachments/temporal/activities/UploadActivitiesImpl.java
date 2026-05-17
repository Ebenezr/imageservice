package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.upload.FileUploadService;
import com.blind.chatservice.chatservice.atachments.upload.model.UploadedOriginal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@RequiredArgsConstructor
public class UploadActivitiesImpl
        implements UploadActivities {

    private final FileUploadService
            fileUploadService;

    @Override
    public void validateTempFile(
            UploadRequest request
    ) {

        Path path =
                Path.of(request.tempFilePath());

        if (!Files.exists(path)) {
            throw new RuntimeException(
                    "Temp file does not exist"
            );
        }

        log.info(
                "Validated temp file: {}",
                path
        );
    }

    @Override
    public UploadedOriginal uploadOriginal(
            UploadRequest request
    ) {

        return fileUploadService
                .uploadOriginal(request);
    }
}