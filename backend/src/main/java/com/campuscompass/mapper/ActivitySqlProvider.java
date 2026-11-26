package com.campuscompass.mapper;

import com.campuscompass.dto.ActivityQuery;
import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

/**
 * 活动列表动态 SQL：keyword/category/college/status 筛选 + 排序 + 分页
 */
public class ActivitySqlProvider {

    private static final String BASE_COLUMNS =
            "a.id, a.title, a.category, a.college, a.image, a.start_time, a.end_time, " +
            "a.location, a.description, a.organizer, a.created_at";

    public String selectPage(Map<String, Object> params) {
        ActivityQuery query = (ActivityQuery) params.get("query");
        String where = buildWhere(query);
        String orderBy = switch (query.getSort()) {
            case "time_asc" -> "ORDER BY a.start_time ASC";
            case "hot" -> "ORDER BY (SELECT COUNT(*) FROM user_activity ua WHERE ua.activity_id = a.id) DESC, a.start_time DESC";
            default -> "ORDER BY a.start_time DESC";
        };
        return new SQL()
                .SELECT(BASE_COLUMNS)
                .FROM("activities a")
                .WHERE(where)
                .toString() + " " + orderBy + " LIMIT #{offset}, #{size}";
    }

    public String countPage(Map<String, Object> params) {
        ActivityQuery query = (ActivityQuery) params.get("query");
        return new SQL()
                .SELECT("COUNT(*)")
                .FROM("activities a")
                .WHERE(buildWhere(query))
                .toString();
    }

    /**
     * 状态筛选直接翻译为时间比较，保证与实时计算规则一致
     */
    private String buildWhere(ActivityQuery query) {
        StringBuilder where = new StringBuilder("1 = 1");
        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            where.append(" AND a.title LIKE CONCAT('%', #{query.keyword}, '%')");
        }
        if (query.getCategory() != null && !query.getCategory().isBlank()) {
            where.append(" AND a.category = #{query.category}");
        }
        if (query.getCollege() != null && !query.getCollege().isBlank()) {
            where.append(" AND a.college = #{query.college}");
        }
        if (query.getStatus() != null && !query.getStatus().isBlank()) {
            switch (query.getStatus()) {
                case "upcoming" -> where.append(" AND a.start_time > NOW()");
                case "ongoing" -> where.append(" AND a.start_time <= NOW() AND a.end_time >= NOW()");
                case "ended" -> where.append(" AND a.end_time < NOW()");
                default -> {
                    // 非法 status 由 Service 层提前校验为 400，此处忽略
                }
            }
        }
        return where.toString();
    }
}
