package com.campuscompass.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 最近浏览联表查询投影：活动信息 + 最近浏览时间
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HistoryRecord extends Activity {

    private LocalDateTime viewedAt;
}
