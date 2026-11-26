package com.campuscompass.service;

import com.campuscompass.common.ActivityStatusUtil;
import com.campuscompass.common.BizException;
import com.campuscompass.common.PageResult;
import com.campuscompass.dto.ActivityQuery;
import com.campuscompass.entity.Activity;
import com.campuscompass.entity.JoinedActivity;
import com.campuscompass.mapper.ActivityMapper;
import com.campuscompass.mapper.BrowseHistoryMapper;
import com.campuscompass.mapper.UserActivityMapper;
import com.campuscompass.vo.ActivityVO;
import com.campuscompass.vo.CalendarDayVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityMapper activityMapper;
    private final UserActivityMapper userActivityMapper;
    private final BrowseHistoryMapper browseHistoryMapper;

    /**
     * 活动列表：搜索/筛选/排序/分页，装配 joinCount 与 joined
     */
    public PageResult<ActivityVO> list(ActivityQuery query, Long userId) {
        validateStatus(query.getStatus());
        if (!ActivityStatusUtil.isValidSort(query.getSort())) {
            throw BizException.badRequest("sort 取值不合法");
        }
        int offset = (query.getPage() - 1) * query.getSize();
        List<Activity> activities = activityMapper.selectPage(query, offset, query.getSize());
        Long total = activityMapper.countPage(query);
        List<ActivityVO> list = assemble(activities, userId, false);
        return PageResult.of(list, total, query.getPage(), query.getSize());
    }

    /**
     * 活动详情：登录用户访问时记录最近浏览
     */
    public ActivityVO detail(Long id, Long userId) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw BizException.notFound("活动不存在");
        }
        if (userId != null) {
            browseHistoryMapper.upsert(userId, id);
        }
        List<ActivityVO> list = assemble(List.of(activity), userId, true);
        return list.get(0);
    }

    /**
     * 活动类别枚举（去重）
     */
    public List<String> categories() {
        return activityMapper.selectCategories();
    }

    /**
     * 日历视图：返回当月每日活动分布，跨天活动在覆盖的每个日期下出现一次
     */
    public List<CalendarDayVO> calendar(Integer year, Integer month) {
        if (year == null || month == null || month < 1 || month > 12) {
            throw BizException.badRequest("year/month 参数缺失或不合法");
        }
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());
        DateTimeFormatter dateTimeFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Activity> activities = activityMapper.selectByMonth(
                firstDay.atStartOfDay().format(dateTimeFmt),
                lastDay.atTime(23, 59, 59).format(dateTimeFmt));

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, List<CalendarDayVO.CalendarActivity>> dayMap = new TreeMap<>();
        for (Activity activity : activities) {
            LocalDate from = activity.getStartTime().toLocalDate().isBefore(firstDay)
                    ? firstDay : activity.getStartTime().toLocalDate();
            LocalDate to = activity.getEndTime().toLocalDate().isAfter(lastDay)
                    ? lastDay : activity.getEndTime().toLocalDate();
            String status = ActivityStatusUtil.statusOf(activity);
            for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
                dayMap.computeIfAbsent(day.format(dateFmt), k -> new ArrayList<>())
                        .add(new CalendarDayVO.CalendarActivity(
                                activity.getId(), activity.getTitle(), activity.getStartTime(), status));
            }
        }
        List<CalendarDayVO> result = new ArrayList<>();
        dayMap.forEach((date, items) -> result.add(new CalendarDayVO(date, items.size(), items)));
        return result;
    }

    /**
     * 批量装配 VO：状态实时计算 + 批量 joinCount + 批量 joined，避免 N+1
     */
    List<ActivityVO> assemble(List<? extends Activity> activities, Long userId, boolean withDescription) {
        List<ActivityVO> result = new ArrayList<>();
        if (activities.isEmpty()) {
            return result;
        }
        List<Long> ids = activities.stream().map(Activity::getId).toList();

        Map<Long, Long> joinCountMap = new HashMap<>();
        activityMapper.countJoinByIds(ids).forEach(row ->
                joinCountMap.put(((Number) row.get("activityId")).longValue(),
                        ((Number) row.get("cnt")).longValue()));

        Set<Long> joinedIds = new HashSet<>();
        if (userId != null) {
            joinedIds.addAll(userActivityMapper.selectJoinedIds(userId, ids));
        }

        for (Activity activity : activities) {
            ActivityVO vo = new ActivityVO();
            vo.setId(activity.getId());
            vo.setTitle(activity.getTitle());
            vo.setCategory(activity.getCategory());
            vo.setCollege(activity.getCollege());
            vo.setImage(activity.getImage());
            vo.setStartTime(activity.getStartTime());
            vo.setEndTime(activity.getEndTime());
            vo.setLocation(activity.getLocation());
            vo.setOrganizer(activity.getOrganizer());
            vo.setStatus(ActivityStatusUtil.statusOf(activity));
            vo.setJoinCount(joinCountMap.getOrDefault(activity.getId(), 0L));
            vo.setJoined(joinedIds.contains(activity.getId()));
            if (withDescription) {
                vo.setDescription(activity.getDescription());
            }
            if (activity instanceof JoinedActivity joinedActivity) {
                vo.setJoinedAt(joinedActivity.getJoinedAt());
            }
            result.add(vo);
        }
        return result;
    }

    void validateStatus(String status) {
        if (status != null && !status.isBlank() && !ActivityStatusUtil.isValidStatus(status)) {
            throw BizException.badRequest("status 取值不合法");
        }
    }
}
