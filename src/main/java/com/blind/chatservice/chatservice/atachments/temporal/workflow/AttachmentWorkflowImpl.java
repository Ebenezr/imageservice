package com.blind.chatservice.chatservice.atachments.temporal.workflow;


import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import com.blind.chatservice.chatservice.atachments.domain.AttachmentStatus;
import com.blind.chatservice.chatservice.atachments.encryption.model.EncryptedFiles;
import com.blind.chatservice.chatservice.atachments.processing.model.ProcessedImages;
import com.blind.chatservice.chatservice.atachments.storage.model.StoredFiles;
import com.blind.chatservice.chatservice.atachments.temporal.TemporalQueues;
import com.blind.chatservice.chatservice.atachments.temporal.activities.*;
import com.blind.chatservice.chatservice.atachments.upload.model.UploadedOriginal;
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
                            .setTaskQueue(
                                    TemporalQueues.IMAGE_PROCESSING
                            )
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(10)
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

    private final PersistenceActivities persistenceActivities=
            Workflow.newActivityStub(
                    PersistenceActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(
                                    Duration.ofMinutes(1)
                            )
                            .build()
            );



    @Override
    public void process(
            UploadRequest request
    ) {
        String attachmentId =
                request.metadata()
                        .attachmentId();

        persistenceActivities.create(
                request
        );

        uploadActivities.validateTempFile(
                request
        );

        persistenceActivities.updateStatus(
                attachmentId,
                AttachmentStatus.SCANNING
        );

        scanActivities.scan(
                request
        );

        UploadedOriginal original =
                uploadActivities.uploadOriginal(
                        request
                );

        persistenceActivities.updateStatus(
                attachmentId,
                AttachmentStatus.PROCESSING
        );

        ProcessedImages processed =
                processingActivities.process(
                        original.objectKey()
                );

        persistenceActivities.updateStatus(
                attachmentId,
                AttachmentStatus.ENCRYPTING
        );

        EncryptedFiles encrypted =
                encryptionActivities.encrypt(
                        processed
                );

        persistenceActivities.updateStatus(
                attachmentId,
                AttachmentStatus.STORING
        );

        StoredFiles stored =
                storageActivities.store(
                        encrypted
                );



        persistenceActivities.updateStorage(
                attachmentId,
                stored
        );

        persistenceActivities.saveEncryption(
                attachmentId,
                encrypted.metadata()
        );

        persistenceActivities.updateStatus(
                attachmentId,
                AttachmentStatus.READY
        );
    }
}