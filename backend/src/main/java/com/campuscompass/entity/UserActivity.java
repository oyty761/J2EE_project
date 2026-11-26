package com.campuscompass.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户报名表 user_activity
 */
@Data
public class UserActivity {

    private Long id;
    private Long userId;
    private Long activityId;
    private LocalDateTime joinedAt;
}
