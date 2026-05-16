package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.processing.ImageProcessingService;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@RequiredArgsConstructor
public class ProcessingActivitiesImpl
        implements ProcessingActivities {

    private final ImageProcessingService
            imageProcessingService;

    @Override
    public ProcessedImages process(
            UploadRequest request
    ) {

        return imageProcessingService.process(
                Path.of(request.tempFilePath())
        );
    }
}