package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.domain.AttachmentStatus;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptionMetadata;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface PersistenceActivities {

    void create(
            UploadRequest request
    );

    void updateStatus(
            String attachmentId,
            AttachmentStatus status
    );

    void updateStorage(
            String attachmentId,
            StoredFiles files
    );

    void saveEncryption(
            String attachmentId,
            EncryptionMetadata metadata
    );
}