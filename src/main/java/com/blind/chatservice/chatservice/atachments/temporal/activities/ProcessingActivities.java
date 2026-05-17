package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface ProcessingActivities {

    ProcessedImages process(
            String originalObjectKey
    );
}