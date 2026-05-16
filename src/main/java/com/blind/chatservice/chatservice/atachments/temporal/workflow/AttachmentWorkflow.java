package com.blind.chatservice.chatservice.atachments.temporal.workflow;

import com.blind.chatservice.chatservice.atachments.application.model.UploadRequest;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface AttachmentWorkflow {

    @WorkflowMethod
    void process(UploadRequest request);
}