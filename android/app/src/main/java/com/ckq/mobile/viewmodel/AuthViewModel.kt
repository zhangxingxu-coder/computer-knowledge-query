package com.ckq.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ckq.mobile.data.repository.AuthRepository
import com.ckq.mobile.data.repository.UserManagerRepository
import com.ckq.mobile.model.LoginResponse
import com.ckq.mobile.model.SessionDTO
import com.ckq.mobile.model.UserDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 认证 ViewModel（AND-T-039）
 * 实现认证状态管理，StateFlow 响应式。
 * 满足 FR-05.1/4、MFR-05.1/05.2/05.3/05.4。
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userManagerRepository: UserManagerRepository
) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean> = MutableStateFlow(false)
    val currentUser: StateFlow<SessionDTO?> = MutableStateFlow(null)
    val users: StateFlow<List<UserDTO>> = MutableStateFlow(emptyList())
    val isLoading: StateFlow<Boolean> = MutableStateFlow(false)
    val error: StateFlow<String?> = MutableStateFlow(null)
    val lockMessage: StateFlow<String?> = MutableStateFlow(null)

    private val _isLoggedIn get() = isLoggedIn as MutableStateFlow
    private val _currentUser get() = currentUser as MutableStateFlow
    private val _users get() = users as MutableStateFlow
    private val _isLoading get() = isLoading as MutableStateFlow
    private val _error get() = error as MutableStateFlow
    private val _lockMessage get() = lockMessage as MutableStateFlow

    /**
     * 登录（API-17）。
     */
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _lockMessage.value = null
            try {
                val response = authRepository.login(username, password)
                _isLoggedIn.value = true
                _currentUser.value = SessionDTO(response.用户标识, response.角色, "active")
            } catch (e: Exception) {
                _error.value = e.message
                // 登录失败锁定提示（MFR-05.4）
                if (e.message?.contains("锁定") == true) {
                    _lockMessage.value = "账号已锁定，请 15 分钟后重试"
                } else {
                    _lockMessage.value = "账号或密码错误"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 退出登录（API-18）。
     */
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isLoggedIn.value = false
            _currentUser.value = null
        }
    }

    /**
     * 校验会话状态（API-19）。
     */
    fun checkSession() {
        viewModelScope.launch {
            val session = authRepository.getSession()
            if (session != null) {
                _isLoggedIn.value = true
                _currentUser.value = session
            } else {
                _isLoggedIn.value = false
            }
        }
    }

    /**
     * 401 会话超时自动登出（MFR-05.3）。
     */
    fun onUnauthorized() {
        authRepository.onUnauthorized()
        _isLoggedIn.value = false
        _currentUser.value = null
    }

    /**
     * 加载用户列表（API-27）。
     */
    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _users.value = userManagerRepository.getUsers()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 切换用户状态（API-29）。
     */
    fun toggleUserStatus(userId: String, currentStatus: String) {
        viewModelScope.launch {
            try {
                val newStatus = if (currentStatus == "启用") "禁用" else "启用"
                userManagerRepository.updateUserStatus(userId, newStatus)
                loadUsers()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}
