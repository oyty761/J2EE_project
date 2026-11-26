package com.campuscompass.agent;

import com.campuscompass.common.BizException;
import com.campuscompass.config.LlmProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 学校大模型调用客户端（OpenAI Chat Completions 兼容格式）
 */
@Component
public class LlmClient {

    private final LlmProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestClient restClient;

    public LlmClient(LlmProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getTimeoutSeconds() * 1000);
        factory.setReadTimeout(properties.getTimeoutSeconds() * 1000);
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    /**
     * 单轮对话：system 提示词 + user 消息，返回助手回答文本
     */
    public String chat(String systemPrompt, String userMessage) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new BizException(500, "大模型 API Key 未配置，请在 application.yml 的 llm.api-key 中填写");
        }

        ObjectNode request = objectMapper.createObjectNode();
        request.put("model", properties.getModel());
        request.put("stream", false);
        ArrayNode messages = request.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", userMessage);

        JsonNode response;
        try {
            response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (Exception e) {
            throw new BizException(500, "大模型服务调用失败：" + e.getMessage());
        }

        JsonNode content = response == null ? null
                : response.path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.asText().isBlank()) {
            throw new BizException(500, "大模型返回结果为空");
        }
        return content.asText();
    }
}
