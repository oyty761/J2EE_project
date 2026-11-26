package com.campuscompass.mapper;

import com.campuscompass.entity.JoinedActivity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserActivityMapper {

    @Insert("INSERT INTO user_activity (user_id, activity_id) VALUES (#{userId}, #{activityId})")
    int insert(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Delete("DELETE FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int delete(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Select("SELECT COUNT(*) FROM user_activity WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int exists(@Param("userId") Long userId, @Param("activityId") Long activityId);

    @Select("SELECT COUNT(*) FROM user_activity WHERE activity_id = #{activityId}")
    Long countByActivityId(@Param("activityId") Long activityId);

    /**
     * 批量查询某用户在给定活动集合中已报名的活动 ID
     */
    @Select("<script>" +
            "SELECT activity_id FROM user_activity " +
            "WHERE user_id = #{userId} AND activity_id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<Long> selectJoinedIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);

    /**
     * 我的活动分页（联表，含报名时间，可按状态筛选）
     */
    @Select("<script>" +
            "SELECT a.*, ua.joined_at FROM user_activity ua " +
            "JOIN activities a ON a.id = ua.activity_id " +
            "WHERE ua.user_id = #{userId}" +
            "<if test='status == \"upcoming\"'> AND a.start_time &gt; NOW()</if>" +
            "<if test='status == \"ongoing\"'> AND a.start_time &lt;= NOW() AND a.end_time &gt;= NOW()</if>" +
            "<if test='status == \"ended\"'> AND a.end_time &lt; NOW()</if>" +
            " ORDER BY ua.joined_at DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<JoinedActivity> selectMyActivities(@Param("userId") Long userId,
                                            @Param("status") String status,
                                            @Param("offset") int offset,
                                            @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM user_activity ua " +
            "JOIN activities a ON a.id = ua.activity_id " +
            "WHERE ua.user_id = #{userId}" +
            "<if test='status == \"upcoming\"'> AND a.start_time &gt; NOW()</if>" +
            "<if test='status == \"ongoing\"'> AND a.start_time &lt;= NOW() AND a.end_time &gt;= NOW()</if>" +
            "<if test='status == \"ended\"'> AND a.end_time &lt; NOW()</if>" +
            "</script>")
    Long countMyActivities(@Param("userId") Long userId, @Param("status") String status);
}
