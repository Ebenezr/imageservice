package com.blind.chatservice.chatservice.atachments.temporal.activities;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.upload.model.UploadedOriginal;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface UploadActivities {



    void validateTempFile(
            UploadRequest request
    );

    UploadedOriginal uploadOriginal(
            UploadRequest request
    );
}