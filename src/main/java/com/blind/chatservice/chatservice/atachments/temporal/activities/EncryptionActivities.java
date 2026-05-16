package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface EncryptionActivities {

    EncryptedFiles encrypt(
            ProcessedImages images
    );
}