package com.campuscompass.dto;

import lombok.Data;

/**
 * 活动列表查询参数
 */
@Data
public class ActivityQuery {

    /** 活动名称模糊搜索 */
    private String keyword;
    /** 活动类别筛选 */
    private String category;
    /** 主办学院筛选 */
    private String college;
    /** 状态筛选：upcoming / ongoing / ended */
    private String status;
    /** 排序：time_desc（默认）/ time_asc / hot */
    private String sort = "time_desc";
    private Integer page = 1;
    private Integer size = 10;
}
