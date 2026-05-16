package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.scan.VirusScanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@RequiredArgsConstructor
public class ScanActivitiesImpl
        implements ScanActivities {

    private final VirusScanService
            virusScanService;

    @Override
    public void scan(
            UploadRequest request
    ) {

        virusScanService.scan(
                Path.of(request.tempFilePath())
        );
    }
}