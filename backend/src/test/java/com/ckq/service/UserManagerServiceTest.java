package com.ckq.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.common.exception.ValidationFailedException;
import com.ckq.entity.User;
import com.ckq.enums.UserRole;
import com.ckq.enums.UserStatus;
import com.ckq.mapper.UserMapper;
import com.ckq.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UserManagerService 单元测试
 * 覆盖用户创建（账号长度/重复/角色校验、bcrypt 哈希）、用户状态更新、用户列表
 */
@ExtendWith(MockitoExtension.class)
public class UserManagerServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserManagerService userManagerService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUserId("U-001");
        user.setUsername("user1");
        user.setPasswordHash("hash");
        user.setRole(UserRole.学习者);
        user.setStatus(UserStatus.启用);
    }

    // 测试场景：用户列表不含密码哈希
    @Test
    void shouldReturnUserDtosWithoutPasswordHash_whenListUsers() {
        when(userMapper.selectList(any())).thenReturn(Arrays.asList(user));

        List<UserDTO> result = userManagerService.listUsers();

        assertEquals(1, result.size());
        assertEquals("U-001", result.get(0).getUserId());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("学习者", result.get(0).getRole());
        verify(userMapper).selectList(any());
    }

    // 测试场景：创建用户成功，密码以 bcrypt 加盐哈希存储
    @Test
    void shouldCreateUserWithBcryptHash_whenValidInput() {
        when(userMapper.exists(any())).thenReturn(false);

        String userId = userManagerService.createUser("newuser", "password123", "学习者");

        assertNotNull(userId);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User inserted = captor.getValue();
        assertEquals("newuser", inserted.getUsername());
        assertEquals(UserRole.学习者, inserted.getRole());
        assertEquals(UserStatus.启用, inserted.getStatus());
        // bcrypt 验证明文密码与哈希匹配
        assertTrue(BCrypt.verifyer().verify("password123".toCharArray(), inserted.getPasswordHash()).verified);
    }

    // 测试场景：账号过短时拒绝创建
    @Test
    void shouldThrowValidationFailed_whenUsernameTooShort() {
        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> userManagerService.createUser("ab", "password123", "学习者"));

        assertEquals("账号长度需在 4-30 字符之间", ex.getMessage());
        verify(userMapper, never()).exists(any());
        verify(userMapper, never()).insert(any());
    }

    // 测试场景：账号过长时拒绝创建
    @Test
    void shouldThrowValidationFailed_whenUsernameTooLong() {
        String longName = "a".repeat(31);
        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> userManagerService.createUser(longName, "password123", "学习者"));

        assertEquals("账号长度需在 4-30 字符之间", ex.getMessage());
        verify(userMapper, never()).exists(any());
    }

    // 测试场景：账号重复时拒绝创建
    @Test
    void shouldThrowValidationFailed_whenUsernameDuplicate() {
        when(userMapper.exists(any())).thenReturn(true);

        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> userManagerService.createUser("existing", "password123", "学习者"));

        assertEquals("账号已存在", ex.getMessage());
        verify(userMapper, never()).insert(any());
    }

    // 测试场景：无效角色时拒绝创建
    @Test
    void shouldThrowValidationFailed_whenRoleInvalid() {
        when(userMapper.exists(any())).thenReturn(false);

        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> userManagerService.createUser("newuser", "password123", "无效角色"));

        assertTrue(ex.getMessage().contains("无效的角色"));
        verify(userMapper, never()).insert(any());
    }

    // 测试场景：角色为空时拒绝创建
    @Test
    void shouldThrowValidationFailed_whenRoleBlank() {
        when(userMapper.exists(any())).thenReturn(false);

        ValidationFailedException ex = assertThrows(ValidationFailedException.class,
                () -> userManagerService.createUser("newuser", "password123", null));

        assertEquals("角色不能为空", ex.getMessage());
        verify(userMapper, never()).insert(any());
    }

    // 测试场景：用户状态更新为禁用
    @Test
    void shouldUpdateUserStatusToDisabled_whenStatusIsDisabled() {
        when(userMapper.selectById("U-001")).thenReturn(user);

        userManagerService.updateUserStatus("U-001", "禁用");

        assertEquals(UserStatus.禁用, user.getStatus());
        verify(userMapper).updateById(user);
    }

    // 测试场景：用户状态更新为启用
    @Test
    void shouldUpdateUserStatusToEnabled_whenStatusIsEnabled() {
        user.setStatus(UserStatus.禁用);
        when(userMapper.selectById("U-001")).thenReturn(user);

        userManagerService.updateUserStatus("U-001", "启用");

        assertEquals(UserStatus.启用, user.getStatus());
        verify(userMapper).updateById(user);
    }

    // 测试场景：用户不存在时状态更新抛出 404
    @Test
    void shouldThrowResourceNotFound_whenUpdateStatusUserNotFound() {
        when(userMapper.selectById("U-999")).thenReturn(null);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> userManagerService.updateUserStatus("U-999", "禁用"));

        assertEquals("用户不存在", ex.getMessage());
        verify(userMapper, never()).updateById(any());
    }
}