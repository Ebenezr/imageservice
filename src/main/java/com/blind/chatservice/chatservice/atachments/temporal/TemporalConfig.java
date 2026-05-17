package com.blind.chatservice.chatservice.atachments.temporal;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TemporalConfig {

    @Value("${temporal.connection.target}")
    private String target;


    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {

        WorkflowServiceStubsOptions options =
                WorkflowServiceStubsOptions
                        .newBuilder()
                        .setTarget(target)
                        .build();

        return WorkflowServiceStubs
                .newServiceStubs(options);
    }

    @Bean
    public WorkflowClient workflowClient(
            WorkflowServiceStubs stubs
    ) {

        return WorkflowClient.newInstance(
                stubs
        );
    }
}