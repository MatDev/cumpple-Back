package com.cumpple.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "spring.cloud.gateway")
@Getter
@Setter
public class OpenPathsProperties {
    private List<String> openPaths = List.of();
}
