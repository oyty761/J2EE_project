package com.campuscompass.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表 users
 */
@Data
public class User {

    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String college;
    private String avatar;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
