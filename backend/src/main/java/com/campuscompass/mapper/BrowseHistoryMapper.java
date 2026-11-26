package com.campuscompass.mapper;

import com.campuscompass.entity.HistoryRecord;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BrowseHistoryMapper {

    /**
     * 记录浏览：同一用户同一活动仅一条，重复浏览更新 viewed_at
     */
    @Insert("INSERT INTO browse_history (user_id, activity_id, viewed_at) " +
            "VALUES (#{userId}, #{activityId}, NOW()) " +
            "ON DUPLICATE KEY UPDATE viewed_at = NOW()")
    int upsert(@Param("userId") Long userId, @Param("activityId") Long activityId);

    /**
     * 最近浏览列表：按浏览时间倒序
     */
    @Select("SELECT a.*, bh.viewed_at FROM browse_history bh " +
            "JOIN activities a ON a.id = bh.activity_id " +
            "WHERE bh.user_id = #{userId} " +
            "ORDER BY bh.viewed_at DESC LIMIT #{limit}")
    List<HistoryRecord> selectByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    @Delete("DELETE FROM browse_history WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
