package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface UploadActivities {

    void validateTempFile(
            UploadRequest request
    );
}