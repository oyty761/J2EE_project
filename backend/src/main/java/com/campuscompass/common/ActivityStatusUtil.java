package com.campuscompass.common;

import com.campuscompass.entity.Activity;

import java.time.LocalDateTime;

/**
 * 活动状态计算：upcoming / ongoing / ended（不落库，实时计算）
 */
public class ActivityStatusUtil {

    public static final String UPCOMING = "upcoming";
    public static final String ONGOING = "ongoing";
    public static final String ENDED = "ended";

    public static String statusOf(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime())) {
            return UPCOMING;
        }
        if (now.isAfter(activity.getEndTime())) {
            return ENDED;
        }
        return ONGOING;
    }

    public static boolean isValidStatus(String status) {
        return UPCOMING.equals(status) || ONGOING.equals(status) || ENDED.equals(status);
    }

    public static boolean isValidSort(String sort) {
        return "time_desc".equals(sort) || "time_asc".equals(sort) || "hot".equals(sort);
    }
}
