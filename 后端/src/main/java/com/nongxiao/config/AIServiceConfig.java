package com.nongxiao.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 服务配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai.service")
public class AIServiceConfig {
    private String url;
    private String recognitionPath;
    private String ragQaPath;
}
