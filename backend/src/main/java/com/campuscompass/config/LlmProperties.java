package com.campuscompass.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 学校大模型（OpenAI 兼容格式）配置，对应 application.yml 的 llm 段
 */
@Data
@Component
@ConfigurationProperties(prefix = "llm")
public class LlmProperties {

    /** API 基础地址，如 https://chat.ecnu.edu.cn/open/api/v1 */
    private String baseUrl;

    /** API Key */
    private String apiKey;

    /** 模型名称 */
    private String model;

    /** 请求超时时间（秒） */
    private int timeoutSeconds = 30;
}
