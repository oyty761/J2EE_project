package com.campuscompass.controller;

import com.campuscompass.auth.UserContext;
import com.campuscompass.common.PageResult;
import com.campuscompass.common.Result;
import com.campuscompass.dto.ActivityQuery;
import com.campuscompass.service.ActivityService;
import com.campuscompass.service.RegistrationService;
import com.campuscompass.vo.ActivityVO;
import com.campuscompass.vo.CalendarDayVO;
import com.campuscompass.vo.JoinResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 活动模块：列表 / 详情 / 类别 / 日历 / 报名
 */
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final RegistrationService registrationService;

    /**
     * 活动列表（可选认证：游客 joined 恒为 false）
     */
    @GetMapping
    public Result<PageResult<ActivityVO>> list(ActivityQuery query) {
        return Result.ok(activityService.list(query, UserContext.getUserId()));
    }

    /**
     * 活动详情（可选认证：登录用户记录最近浏览）
     */
    @GetMapping("/{id}")
    public Result<ActivityVO> detail(@PathVariable Long id) {
        return Result.ok(activityService.detail(id, UserContext.getUserId()));
    }

    /**
     * 活动类别枚举
     */
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.ok(activityService.categories());
    }

    /**
     * 日历视图数据（扩展）
     */
    @GetMapping("/calendar")
    public Result<List<CalendarDayVO>> calendar(@RequestParam(required = false) Integer year,
                                                @RequestParam(required = false) Integer month) {
        return Result.ok(activityService.calendar(year, month));
    }

    /**
     * 我要参加（幂等）
     */
    @PostMapping("/{id}/join")
    public Result<JoinResultVO> join(@PathVariable Long id) {
        return Result.ok("报名成功", registrationService.join(UserContext.getUserId(), id));
    }

    /**
     * 取消参加
     */
    @DeleteMapping("/{id}/join")
    public Result<JoinResultVO> cancelJoin(@PathVariable Long id) {
        return Result.ok("已取消参加", registrationService.cancel(UserContext.getUserId(), id));
    }
}
