package com.blind.chatservice.chatservice.atachments.temporal;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "temporal")
public class TemporalProperties {

    private String target;
}