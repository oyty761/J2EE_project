package com.campuscompass.service;

import com.campuscompass.common.ActivityStatusUtil;
import com.campuscompass.common.BizException;
import com.campuscompass.common.PageResult;
import com.campuscompass.entity.Activity;
import com.campuscompass.entity.JoinedActivity;
import com.campuscompass.mapper.ActivityMapper;
import com.campuscompass.mapper.UserActivityMapper;
import com.campuscompass.vo.ActivityVO;
import com.campuscompass.vo.JoinResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserActivityMapper userActivityMapper;
    private final ActivityMapper activityMapper;
    private final ActivityService activityService;

    /**
     * 我要参加（幂等）。判断顺序：
     * 1. 已有报名记录 → 直接返回 200（joined=true，joinCount 不变）
     * 2. 活动不存在 → 404
     * 3. 活动已结束 → 409
     * 4. 写入报名记录
     */
    public JoinResultVO join(Long userId, Long activityId) {
        if (userActivityMapper.exists(userId, activityId) > 0) {
            return new JoinResultVO(activityId, true, userActivityMapper.countByActivityId(activityId));
        }
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw BizException.notFound("活动不存在");
        }
        if (ActivityStatusUtil.ENDED.equals(ActivityStatusUtil.statusOf(activity))) {
            throw BizException.conflict("活动已结束，无法报名");
        }
        try {
            userActivityMapper.insert(userId, activityId);
        } catch (DuplicateKeyException e) {
            // 并发重复报名，按幂等成功处理
        }
        return new JoinResultVO(activityId, true, userActivityMapper.countByActivityId(activityId));
    }

    /**
     * 取消参加
     */
    public JoinResultVO cancel(Long userId, Long activityId) {
        if (activityMapper.selectById(activityId) == null) {
            throw BizException.notFound("活动不存在");
        }
        if (userActivityMapper.delete(userId, activityId) == 0) {
            throw BizException.notFound("报名记录不存在");
        }
        return new JoinResultVO(activityId, false, userActivityMapper.countByActivityId(activityId));
    }

    /**
     * 我的活动列表：联表分页，joined 恒为 true，空结果返回空分页对象
     */
    public PageResult<ActivityVO> myActivities(Long userId, String status, Integer page, Integer size) {
        activityService.validateStatus(status);
        int offset = (page - 1) * size;
        List<JoinedActivity> records = userActivityMapper.selectMyActivities(userId, status, offset, size);
        Long total = userActivityMapper.countMyActivities(userId, status);
        List<ActivityVO> list = activityService.assemble(records, userId, false);
        return PageResult.of(list, total, page, size);
    }
}
