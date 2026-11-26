package com.campuscompass.mapper;

import com.campuscompass.dto.ActivityQuery;
import com.campuscompass.entity.Activity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;
import java.util.Map;

public interface ActivityMapper {

    @Select("SELECT * FROM activities WHERE id = #{id}")
    Activity selectById(@Param("id") Long id);

    @SelectProvider(type = ActivitySqlProvider.class, method = "selectPage")
    List<Activity> selectPage(@Param("query") ActivityQuery query,
                              @Param("offset") int offset,
                              @Param("size") int size);

    @SelectProvider(type = ActivitySqlProvider.class, method = "countPage")
    Long countPage(@Param("query") ActivityQuery query);

    @Select("SELECT DISTINCT category FROM activities ORDER BY category")
    List<String> selectCategories();

    /**
     * 查询未结束的活动（含进行中），按开始时间升序，供推荐 Agent 作上下文
     */
    @Select("SELECT * FROM activities WHERE end_time >= NOW() ORDER BY start_time LIMIT #{limit}")
    List<Activity> selectUpcoming(@Param("limit") int limit);

    /**
     * 查询与指定月份有交集的活动（跨天/跨月活动都包含）
     */
    @Select("SELECT * FROM activities " +
            "WHERE start_time <= #{monthEnd} AND end_time >= #{monthStart} " +
            "ORDER BY start_time")
    List<Activity> selectByMonth(@Param("monthStart") String monthStart,
                                 @Param("monthEnd") String monthEnd);

    /**
     * 批量统计报名人数，避免 N+1
     */
    @Select("<script>" +
            "SELECT activity_id AS activityId, COUNT(*) AS cnt FROM user_activity " +
            "WHERE activity_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach> " +
            "GROUP BY activity_id" +
            "</script>")
    List<Map<String, Object>> countJoinByIds(@Param("ids") List<Long> ids);
}
