package com.ckq.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ckq.common.AppConstants;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.common.exception.ValidationFailedException;
import com.ckq.common.util.IdUtil;
import com.ckq.entity.User;
import com.ckq.dto.UserDTO;
import com.ckq.enums.UserRole;
import com.ckq.enums.UserStatus;
import com.ckq.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理服务：用户账号 CRUD、启用/禁用（系统管理员）
 * 禁用用户不可登录
 */
@Service
public class UserManagerService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户列表（不含密码哈希）
     */
    public List<UserDTO> listUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(User::getCreatedAt);
        return userMapper.selectList(wrapper).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * 创建用户（密码 bcrypt 加盐哈希）
     */
    public String createUser(String username, String password, String role) {
        if (username == null || username.length() < 4 || username.length() > 30) {
            throw new ValidationFailedException("账号长度需在 4-30 字符之间");
        }
        // 账号唯一校验
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (userMapper.exists(wrapper)) {
            throw new ValidationFailedException("账号已存在");
        }
        UserRole userRole = parseRole(role);
        User user = new User();
        user.setUserId(IdUtil.generateId());
        user.setUsername(username);
        user.setPasswordHash(BCrypt.withDefaults().hashToString(12, password.toCharArray()));
        user.setRole(userRole);
        user.setStatus(UserStatus.启用);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user.getUserId();
    }

    /**
     * 用户启用/禁用
     */
    public void updateUserStatus(String userId, String status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在");
        }
        user.setStatus(AppConstants.USER_STATUS_DISABLED.equals(status) ? UserStatus.禁用 : UserStatus.启用);
        userMapper.updateById(user);
    }

    private UserRole parseRole(String role) {
        if (role == null || role.isBlank()) {
            throw new ValidationFailedException("角色不能为空");
        }
        try {
            return UserRole.valueOf(role);
        } catch (IllegalArgumentException e) {
            throw new ValidationFailedException("无效的角色: " + role);
        }
    }

    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole() != null ? user.getRole().getValue() : null);
        dto.setStatus(user.getStatus() != null ? user.getStatus().getValue() : null);
        dto.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        return dto;
    }
}