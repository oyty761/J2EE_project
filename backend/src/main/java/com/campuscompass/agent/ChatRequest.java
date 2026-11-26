package com.campuscompass.agent;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 活动问答助手请求
 */
@Data
public class ChatRequest {

    @NotBlank(message = "message 不能为空")
    private String message;
}
