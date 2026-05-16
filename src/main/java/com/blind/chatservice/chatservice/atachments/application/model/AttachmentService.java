package com.blind.chatservice.chatservice.atachments.application.model;


import com.blind.chatservice.chatservice.atachments.temporal.workflow.AttachmentWorkflow;
import com.blind.chatservice.chatservice.atachments.upload.FileUploadService;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final FileUploadService
            fileUploadService;

    private final WorkflowClient workflowClient;

    public Mono<Void> upload(
            FilePart file
    ) {

        return fileUploadService
                .saveTempFile(file)
                .flatMap(path -> Mono.fromRunnable(() -> {
                    

                    String attachmentId =
                            UUID.randomUUID()
                                    .toString();

                    AttachmentMetadata metadata =
                            new AttachmentMetadata(
                                    attachmentId,
                                    file.filename(),
                                    file.headers()
                                            .getContentType()
                                            .toString(),
                                    file.headers()
                                            .getContentLength()
                            );

                    UploadRequest request =
                            new UploadRequest(
                                    metadata,
                                    path.toString()
                            );

                    AttachmentWorkflow workflow =
                            workflowClient
                                    .newWorkflowStub(
                                            AttachmentWorkflow.class,
                                            WorkflowOptions
                                                    .newBuilder()
                                                    .setTaskQueue(
                                                            "ATTACHMENTS"
                                                    )
                                                    .build()
                                    );

                    WorkflowClient.start(
                            workflow::process,
                            request
                    );

                }).subscribeOn(
                        Schedulers.boundedElastic()
                )).then();
    }
}