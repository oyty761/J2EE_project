package com.campuscompass.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * “我的活动”联表查询投影：活动信息 + 报名时间
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class JoinedActivity extends Activity {

    private LocalDateTime joinedAt;
}
