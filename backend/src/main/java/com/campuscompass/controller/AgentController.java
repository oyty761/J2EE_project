package com.campuscompass.controller;

import com.campuscompass.agent.AgentService;
import com.campuscompass.agent.ChatRequest;
import com.campuscompass.agent.ChatResponse;
import com.campuscompass.auth.UserContext;
import com.campuscompass.common.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 活动推荐 Agent / 活动问答助手（单轮问答）
 */
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * 活动问答 / 推荐：传入用户消息，返回大模型回答
     */
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return Result.ok(agentService.chat(request.getMessage(), UserContext.getUserId()));
    }
}
