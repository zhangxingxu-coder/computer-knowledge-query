package com.ckq.controller;

import com.ckq.dto.CreateUserRequest;
import com.ckq.dto.IdResponse;
import com.ckq.dto.StatusUpdateRequest;
import com.ckq.dto.SuccessResponse;
import com.ckq.dto.UserDTO;
import com.ckq.service.UserManagerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户管理 Controller（需系统管理员权限，RbacInterceptor 校验）
 * FR-05 用户管理
 */
@RestController
@RequestMapping("/api/v1")
public class UserManagerController {

    @Autowired
    private UserManagerService userManagerService;

    /**
     * GET /api/v1/admin/users — 用户列表（不含密码哈希）
     */
    @GetMapping("/admin/users")
    public List<UserDTO> listUsers() {
        return userManagerService.listUsers();
    }

    /**
     * POST /api/v1/admin/users — 创建用户
     */
    @PostMapping("/admin/users")
    public IdResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return new IdResponse(userManagerService.createUser(
                request.getUsername(), request.getPassword(), request.getRole()));
    }

    /**
     * PATCH /api/v1/admin/users/{userId}/status — 用户启用/禁用
     */
    @PatchMapping("/admin/users/{userId}/status")
    public SuccessResponse updateUserStatus(
            @PathVariable String userId,
            @Valid @RequestBody StatusUpdateRequest request) {
        userManagerService.updateUserStatus(userId, request.getStatus());
        return new SuccessResponse(true);
    }
}