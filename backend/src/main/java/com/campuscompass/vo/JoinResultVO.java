package com.campuscompass.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 报名/取消报名结果
 */
@Data
@AllArgsConstructor
public class JoinResultVO {

    private Long activityId;
    private Boolean joined;
    private Long joinCount;
}
