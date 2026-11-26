package com.campuscompass.agent;

import com.campuscompass.entity.Activity;
import com.campuscompass.entity.User;
import com.campuscompass.mapper.ActivityMapper;
import com.campuscompass.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 活动推荐 Agent / 活动问答助手
 * 单轮问答：将当前活动数据 + 用户信息注入 system 提示词，调用学校大模型生成回答
 */
@Service
@RequiredArgsConstructor
public class AgentService {

    /** 注入提示词的活动条数上限，控制上下文长度 */
    private static final int ACTIVITY_CONTEXT_LIMIT = 20;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LlmClient llmClient;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;

    public ChatResponse chat(String message, Long userId) {
        User user = userMapper.selectById(userId);
        List<Activity> activities = activityMapper.selectUpcoming(ACTIVITY_CONTEXT_LIMIT);
        String systemPrompt = buildSystemPrompt(user, activities);
        String answer = llmClient.chat(systemPrompt, message);
        return new ChatResponse(answer);
    }

    private String buildSystemPrompt(User user, List<Activity> activities) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是校园活动平台 CampusCompass（校园活动发现与个人计划平台）的智能助手，")
                .append("负责回答用户关于校园活动的问题，并根据用户信息为其推荐合适的活动。\n");
        sb.append("当前时间：").append(LocalDateTime.now().format(TIME_FMT)).append("\n\n");

        sb.append("【当前用户信息】\n");
        if (user != null) {
            sb.append("昵称：").append(user.getNickname()).append("\n");
            sb.append("学院：").append(user.getCollege() == null ? "未知" : user.getCollege()).append("\n");
        } else {
            sb.append("未登录游客\n");
        }

        sb.append("\n【平台上未结束的活动列表】（共").append(activities.size()).append("条）\n");
        for (Activity a : activities) {
            sb.append("- 标题：").append(a.getTitle())
                    .append("｜类别：").append(a.getCategory())
                    .append("｜主办学院：").append(a.getCollege() == null ? "全校" : a.getCollege())
                    .append("｜时间：").append(a.getStartTime().format(TIME_FMT))
                    .append(" 至 ").append(a.getEndTime().format(TIME_FMT))
                    .append("｜地点：").append(a.getLocation())
                    .append("｜主办方：").append(a.getOrganizer());
            if (a.getDescription() != null && !a.getDescription().isBlank()) {
                String desc = a.getDescription().replaceAll("\\s+", " ");
                sb.append("｜简介：").append(desc.length() > 100 ? desc.substring(0, 100) + "…" : desc);
            }
            sb.append("\n");
        }

        sb.append("\n【行为要求】\n")
                .append("1. 只基于上方活动列表回答和推荐，不得编造不存在的活动。\n")
                .append("2. 推荐活动时说明推荐理由（可结合用户学院、时间、兴趣），并给出活动标题、时间和地点。\n")
                .append("3. 没有匹配的活动时如实告知，并可给出参与建议。\n")
                .append("4. 使用中文回答，语气友好简洁。\n");
        return sb.toString();
    }
}
