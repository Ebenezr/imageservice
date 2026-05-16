package com.blind.chatservice.chatservice.atachments.temporal.workflow;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import com.blind.chatservice.chatservice.atachments.temporal.activities.*;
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

    private final EncryptionActivities
            encryptionActivities =
            Workflow.newActivityStub(
                    EncryptionActivities.class,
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

        ProcessedImages processed =
                processingActivities.process(
                        request
                );

        EncryptedFiles encrypted =
                encryptionActivities.encrypt(
                        processed
                );

        storageActivities.store(
                encrypted
        );
    }
}