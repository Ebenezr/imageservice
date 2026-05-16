package com.blind.chatservice.chatservice.atachments.temporal.config;


import com.blind.chatservice.chatservice.atachments.temporal.activities.*;
import com.blind.chatservice.chatservice.atachments.temporal.workflow.AttachmentWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TemporalWorkerConfig {

    private final WorkflowClient workflowClient;

    private final UploadActivitiesImpl
            uploadActivities;

    private final ScanActivitiesImpl
            scanActivities;

    private final ProcessingActivitiesImpl
            processingActivities;

    private final StorageActivitiesImpl
            storageActivities;

    private final EncryptionActivitiesImpl
            encryptionActivities;

    private final PersistenceActivitiesImpl
            persistenceActivities;

    @PostConstruct
    public void startWorkers() {

        WorkerFactory factory =
                WorkerFactory.newInstance(
                        workflowClient
                );

        Worker worker =
                factory.newWorker(
                        "ATTACHMENTS"
                );

        worker.registerWorkflowImplementationTypes(
                AttachmentWorkflowImpl.class
        );

        worker.registerActivitiesImplementations(
                uploadActivities,
                scanActivities,
                processingActivities,
                encryptionActivities,
                storageActivities,
                persistenceActivities
        );

        factory.start();
    }
}