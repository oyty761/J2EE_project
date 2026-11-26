package com.campuscompass.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应：token + 用户基本信息
 */
@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private UserBrief user;

    @Data
    @AllArgsConstructor
    public static class UserBrief {
        private Long id;
        private String username;
        private String nickname;
        private String college;
        private String avatar;
    }
}
