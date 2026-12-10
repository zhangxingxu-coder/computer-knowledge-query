package com.ckq.mobile.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.ckq.mobile.data.repository.AuthRepository
import com.ckq.mobile.data.repository.UserManagerRepository
import com.ckq.mobile.model.SessionDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify

/**
 * 认证 ViewModel 单元测试（AND-T-046）
 * 验证登录、登出、会话校验、401 自动登出、权限检查（FR-05.1/4, MFR-05.1~05.4）
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var userManagerRepository: UserManagerRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        authRepository = mock<AuthRepository>()
        userManagerRepository = mock<UserManagerRepository>()
        viewModel = AuthViewModel(authRepository, userManagerRepository)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialize_defaultLoggedOutState() {
        assertFalse(viewModel.isLoggedIn.value)
        assertNull(viewModel.currentUser.value)
        assertNull(viewModel.error.value)
        assertNull(viewModel.lockMessage.value)
    }

    @Test
    fun login_success_setsLoggedIn() = kotlinx.coroutines.test.runTest {
        val response = com.ckq.mobile.model.LoginResponse("jwt-token", "u1", "learner")
        whenever(authRepository.login("admin", "123456")).thenReturn(response)

        viewModel.login("admin", "123456")
        advanceUntilIdle()

        assertTrue(viewModel.isLoggedIn.value)
        assertNotNull(viewModel.currentUser.value)
        assertEquals("u1", viewModel.currentUser.value!!.用户标识)
        assertEquals("learner", viewModel.currentUser.value!!.角色)
        assertEquals("active", viewModel.currentUser.value!!.状态)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun login_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(authRepository.login("admin", "wrong")).thenThrow(RuntimeError("账号或密码错误"))

        viewModel.login("admin", "wrong")
        advanceUntilIdle()

        assertFalse(viewModel.isLoggedIn.value)
        assertTrue(viewModel.error.value?.contains("账号或密码错误") == true)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun login_failureWithLock_setsLockMessage() = kotlinx.coroutines.test.runTest {
        // MFR-05.4: 锁定提示
        whenever(authRepository.login("admin", "wrong")).thenThrow(RuntimeError("账号已锁定"))

        viewModel.login("admin", "wrong")
        advanceUntilIdle()

        assertTrue(viewModel.lockMessage.value?.contains("锁定") == true)
        assertTrue(viewModel.lockMessage.value?.contains("15 分钟") == true)
    }

    @Test
    fun login_failureGeneric_setsAccountPasswordMessage() = kotlinx.coroutines.test.runTest {
        // FR-05.4: 不泄露账号/密码错误细节
        whenever(authRepository.login("admin", "wrong")).thenThrow(RuntimeError("账号或密码错误"))

        viewModel.login("admin", "wrong")
        advanceUntilIdle()

        // 非锁定错误 → lockMessage 为 "账号或密码错误"
        assertEquals("账号或密码错误", viewModel.lockMessage.value)
        // 不泄露具体是账号还是密码错误
        assertFalse(viewModel.lockMessage.value?.contains("账号错误") == true)
        assertFalse(viewModel.lockMessage.value?.contains("密码错误") == true)
    }

    @Test
    fun logout_clearsSession() = kotlinx.coroutines.test.runTest {
        // 先登录
        val response = com.ckq.mobile.model.LoginResponse("jwt-token", "u1", "learner")
        whenever(authRepository.login("admin", "123456")).thenReturn(response)
        viewModel.login("admin", "123456")
        advanceUntilIdle()
        assertTrue(viewModel.isLoggedIn.value)

        // 再登出
        viewModel.logout()
        advanceUntilIdle()

        assertFalse(viewModel.isLoggedIn.value)
        assertNull(viewModel.currentUser.value)
    }

    @Test
    fun checkSession_success_setsLoggedIn() = kotlinx.coroutines.test.runTest {
        val session = SessionDTO("u1", "learner", "active")
        whenever(authRepository.getSession()).thenReturn(session)

        viewModel.checkSession()
        advanceUntilIdle()

        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("learner", viewModel.currentUser.value!!.角色)
    }

    @Test
    fun checkSession_nullSession_setsLoggedOut() = kotlinx.coroutines.test.runTest {
        whenever(authRepository.getSession()).thenReturn(null)

        viewModel.checkSession()
        advanceUntilIdle()

        assertFalse(viewModel.isLoggedIn.value)
    }

    @Test
    fun onUnauthorized_clearsSession() = kotlinx.coroutines.test.runTest {
        // 先登录
        val response = com.ckq.mobile.model.LoginResponse("jwt-token", "u1", "learner")
        whenever(authRepository.login("admin", "123456")).thenReturn(response)
        viewModel.login("admin", "123456")
        advanceUntilIdle()

        // 401 自动登出
        viewModel.onUnauthorized()
        advanceUntilIdle()

        assertFalse(viewModel.isLoggedIn.value)
        assertNull(viewModel.currentUser.value)
    }

    @Test
    fun loadUsers_success() = kotlinx.coroutines.test.runTest {
        whenever(userManagerRepository.getUsers()).thenReturn(emptyList())

        viewModel.loadUsers()
        advanceUntilIdle()

        assertTrue(viewModel.users.value.isEmpty())
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadUsers_failure_setsError() = kotlinx.coroutines.test.runTest {
        whenever(userManagerRepository.getUsers()).thenThrow(RuntimeError("无权限"))

        viewModel.loadUsers()
        advanceUntilIdle()

        assertTrue(viewModel.error.value?.contains("无权限") == true)
    }

    @Test
    fun toggleUserStatus_success_reloadsUsers() = kotlinx.coroutines.test.runTest {
        whenever(userManagerRepository.updateUserStatus("u1", "禁用")).thenReturn(com.ckq.mobile.model.SuccessResponse(true))
        whenever(userManagerRepository.getUsers()).thenReturn(emptyList())

        viewModel.toggleUserStatus("u1", "启用")
        advanceUntilIdle()

        // 切换后重新加载用户列表
        verify(userManagerRepository).getUsers()
    }
}