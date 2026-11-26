package com.campuscompass.service;

import com.campuscompass.common.BizException;
import com.campuscompass.dto.ChangePasswordRequest;
import com.campuscompass.dto.UpdateProfileRequest;
import com.campuscompass.entity.User;
import com.campuscompass.mapper.UserMapper;
import com.campuscompass.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    /**
     * 获取当前用户资料
     */
    public UserVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        return toVO(user);
    }

    /**
     * 修改个人资料（传哪个字段改哪个），返回修改后的完整资料
     */
    public UserVO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setCollege(request.getCollege());
        user.setAvatar(request.getAvatar());
        userMapper.updateProfile(user);
        return toVO(userMapper.selectById(userId));
    }

    /**
     * 修改密码：校验原密码 → 更新
     */
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        if (!user.getPassword().equals(AuthService.md5(request.getOldPassword()))) {
            throw BizException.badRequest("原密码错误");
        }
        userMapper.updatePassword(userId, AuthService.md5(request.getNewPassword()));
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setCollege(user.getCollege());
        vo.setAvatar(user.getAvatar());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
