package com.campuscompass.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动表 activities
 * 状态（upcoming/ongoing/ended）不落库，由 startTime/endTime 实时计算
 */
@Data
public class Activity {

    private Long id;
    private String title;
    private String category;
    private String college;
    private String image;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String description;
    private String organizer;
    private LocalDateTime createdAt;
}
