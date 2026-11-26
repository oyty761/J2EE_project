package com.campuscompass.controller;

import com.campuscompass.auth.UserContext;
import com.campuscompass.common.PageResult;
import com.campuscompass.common.Result;
import com.campuscompass.dto.ChangePasswordRequest;
import com.campuscompass.dto.UpdateProfileRequest;
import com.campuscompass.service.HistoryService;
import com.campuscompass.service.RegistrationService;
import com.campuscompass.service.UserService;
import com.campuscompass.vo.ActivityVO;
import com.campuscompass.vo.HistoryVO;
import com.campuscompass.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户模块：个人中心资料 / 密码 / 我的活动 / 最近浏览
 */
@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RegistrationService registrationService;
    private final HistoryService historyService;

    /**
     * 获取当前登录用户资料
     */
    @GetMapping
    public Result<UserVO> profile() {
        return Result.ok(userService.getProfile(UserContext.getUserId()));
    }

    /**
     * 修改个人资料（传哪个字段改哪个）
     */
    @PutMapping
    public Result<UserVO> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return Result.ok("资料已更新", userService.updateProfile(UserContext.getUserId(), request));
    }

    /**
     * 修改密码（成功后旧 Token 失效，需重新登录）
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(UserContext.getUserId(), request);
        return Result.ok("密码修改成功，请重新登录", null);
    }

    /**
     * 我的活动列表
     */
    @GetMapping("/activities")
    public Result<PageResult<ActivityVO>> myActivities(@RequestParam(required = false) String status,
                                                       @RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size) {
        return Result.ok(registrationService.myActivities(UserContext.getUserId(), status, page, size));
    }

    /**
     * 最近浏览活动列表（扩展）
     */
    @GetMapping("/history")
    public Result<List<HistoryVO>> history(@RequestParam(required = false) Integer limit) {
        return Result.ok(historyService.list(UserContext.getUserId(), limit));
    }

    /**
     * 清空最近浏览（扩展）
     */
    @DeleteMapping("/history")
    public Result<Void> clearHistory() {
        historyService.clear(UserContext.getUserId());
        return Result.ok("已清空最近浏览", null);
    }
}
