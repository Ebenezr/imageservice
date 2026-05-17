package com.blind.chatservice.chatservice.atachments.temporal.config;

import com.blind.chatservice.chatservice.atachments.temporal.TemporalQueues;
import com.blind.chatservice.chatservice.atachments.temporal.activities.ProcessingActivitiesImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("processing")
@RequiredArgsConstructor
public class ImageProcessingWorkerConfig {

    private final WorkflowClient
            workflowClient;

    private final ProcessingActivitiesImpl
            processingActivities;

    @PostConstruct
    public void startWorker()
            throws Exception {

        Thread.sleep(15000);

        WorkerFactory factory =
                WorkerFactory.newInstance(
                        workflowClient
                );

        Worker worker =
                factory.newWorker(
                        TemporalQueues.IMAGE_PROCESSING
                );

        worker.registerActivitiesImplementations(
                processingActivities
        );

        factory.start();
    }
}