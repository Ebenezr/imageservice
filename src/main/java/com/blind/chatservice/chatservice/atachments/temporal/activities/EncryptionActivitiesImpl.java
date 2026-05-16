package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.encryption.FileEncryptionService;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EncryptionActivitiesImpl
        implements EncryptionActivities {

    private final FileEncryptionService
            fileEncryptionService;

    @Override
    public EncryptedFiles encrypt(
            ProcessedImages images
    ) {

        return fileEncryptionService.encrypt(
                images
        );
    }
}