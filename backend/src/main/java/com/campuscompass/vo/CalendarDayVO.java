package com.campuscompass.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日历视图：某日的活动分布
 */
@Data
@AllArgsConstructor
public class CalendarDayVO {

    /** 日期，yyyy-MM-dd */
    private String date;
    private Integer count;
    private List<CalendarActivity> activities;

    @Data
    @AllArgsConstructor
    public static class CalendarActivity {
        private Long id;
        private String title;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;

        private String status;
    }
}
