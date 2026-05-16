package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.storage.StorageService;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StorageActivitiesImpl
        implements StorageActivities {

    private final StorageService
            storageService;

    @Override
    public StoredFiles store(
            EncryptedFiles files
    ) {

        return storageService.store(
                files
        );
    }
}