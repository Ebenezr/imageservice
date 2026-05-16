package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface StorageActivities {

    StoredFiles store(
            ProcessedImages images
    );
}