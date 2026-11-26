package com.campuscompass.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 浏览记录表 browse_history
 */
@Data
public class BrowseHistory {

    private Long id;
    private Long userId;
    private Long activityId;
    private LocalDateTime viewedAt;
}
