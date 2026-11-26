package com.campuscompass.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动视图：列表卡片 / 详情 / 我的活动共用
 * description 仅详情返回，joinedAt 仅“我的活动”返回
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivityVO {

    private Long id;
    private String title;
    private String category;
    private String college;
    private String image;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private String location;
    private String description;
    private String organizer;

    /** upcoming / ongoing / ended，实时计算 */
    private String status;
    /** 报名人数 */
    private Long joinCount;
    /** 当前用户是否已参加，游客恒为 false */
    private Boolean joined;
    /** 报名时间，仅“我的活动”返回 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime joinedAt;
}
