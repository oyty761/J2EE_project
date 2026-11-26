package com.campuscompass.mapper;

import com.campuscompass.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserMapper {

    @Select("SELECT * FROM users WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User selectById(@Param("id") Long id);

    @Insert("INSERT INTO users (username, password, nickname, email, phone, college, avatar) " +
            "VALUES (#{username}, #{password}, #{nickname}, #{email}, #{phone}, #{college}, #{avatar})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    /**
     * 动态更新资料：传哪个字段改哪个
     */
    @Update("<script>" +
            "UPDATE users" +
            "<set>" +
            "  <if test='nickname != null'>nickname = #{nickname},</if>" +
            "  <if test='email != null'>email = #{email},</if>" +
            "  <if test='phone != null'>phone = #{phone},</if>" +
            "  <if test='college != null'>college = #{college},</if>" +
            "  <if test='avatar != null'>avatar = #{avatar},</if>" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    int updateProfile(User user);

    @Update("UPDATE users SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
