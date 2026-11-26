package com.campuscompass.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人资料请求（字段均为可选，传哪个改哪个）
 */
@Data
public class UpdateProfileRequest {

    @Size(max = 32, message = "昵称长度不能超过 32 位")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;
    private String college;
    private String avatar;
}
