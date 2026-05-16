package com.blind.chatservice.chatservice.atachments.temporal.workflow;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import com.blind.chatservice.chatservice.atachments.temporal.activities.ProcessingActivities;
import com.blind.chatservice.chatservice.atachments.temporal.activities.ScanActivities;
import com.blind.chatservice.chatservice.atachments.temporal.activities.StorageActivities;
import com.blind.chatservice.chatservice.atachments.temporal.activities.UploadActivities;
import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;

public class AttachmentWorkflowImpl
        implements AttachmentWorkflow {

    private final UploadActivities uploadActivities =
            Workflow.newActivityStub(
                    UploadActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(1)
                            )
                            .build()
            );

    private final ScanActivities scanActivities =
            Workflow.newActivityStub(
                    ScanActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(2)
                            )
                            .build()
            );

    private final ProcessingActivities
            processingActivities =
            Workflow.newActivityStub(
                    ProcessingActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(5)
                            )
                            .build()
            );

    private final StorageActivities
            storageActivities =
            Workflow.newActivityStub(
                    StorageActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(5)
                            )
                            .build()
            );

    @Override
    public void process(
            UploadRequest request
    ) {

        uploadActivities.validateTempFile(
                request
        );

        scanActivities.scan(
                request
        );

        ProcessedImages images = processingActivities.process(
                request
        );

        storageActivities.store(
                images
        );
    }
}