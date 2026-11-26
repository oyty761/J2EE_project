package com.campuscompass.service;

import com.campuscompass.auth.UserContext;
import com.campuscompass.common.BizException;
import com.campuscompass.dto.LoginRequest;
import com.campuscompass.dto.LoginResponse;
import com.campuscompass.dto.RegisterRequest;
import com.campuscompass.entity.User;
import com.campuscompass.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    /**
     * 已移除 Token 认证，返回固定占位 token，仅用于兼容前端登录流程
     */
    private static final String PLACEHOLDER_TOKEN = "dev-token";

    private final UserMapper userMapper;

    /**
     * 注册：用户名唯一校验 → MD5 加密入库
     */
    public Map<String, Object> register(RegisterRequest request) {
        if (userMapper.selectByUsername(request.getUsername()) != null) {
            throw BizException.conflict("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(md5(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setCollege(request.getCollege());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        userMapper.insert(user);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        return data;
    }

    /**
     * 登录：按用户名查找用户并切换为当前用户（不校验密码、不签发 Token）
     */
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        UserContext.setUserId(user.getId());
        LoginResponse.UserBrief brief = new LoginResponse.UserBrief(
                user.getId(), user.getUsername(), user.getNickname(),
                user.getCollege(), user.getAvatar());
        return new LoginResponse(PLACEHOLDER_TOKEN, brief);
    }

    /**
     * 退出登录：重置为默认用户
     */
    public void logout() {
        UserContext.clear();
    }

    public static String md5(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }
}
