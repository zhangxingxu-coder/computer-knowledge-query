package com.ckq.mobile.ui.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.navigation.RouterUtil
import com.ckq.mobile.platform.BiometricAuthUtil
import com.ckq.mobile.ui.components.BiometricAuthenticator
import com.ckq.mobile.ui.components.EmptyState
import com.ckq.mobile.ui.components.LoginForm
import com.ckq.mobile.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

/**
 * 登录页（AND-T-038）
 * 登录（账号/密码输入、生物识别登录、登录失败锁定提示 MFR-05.4）。
 * 满足 FR-05.1/4、MFR-05.1/05.4。
 *
 * S.AUTH.02 修复：用户名/密码状态提升到 LoginPage，
 * onBiometricLogin 触发 biometricAuthUtil.authenticate(activity)，
 * onAuthenticated 回调调用 viewModel.login(username, password) 实现实际登录。
 */
@Composable
fun LoginPage(
    routerUtil: RouterUtil,
    viewModel: AuthViewModel = hiltViewModel(),
    biometricAuthUtil: BiometricAuthUtil,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState(false)
    val isLoading by viewModel.isLoading.collectAsState(false)
    val lockMessage by viewModel.lockMessage.collectAsState(null)

    // S.AUTH.02 修复：用户名/密码状态提升到 LoginPage，供生物识别登录使用
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            routerUtil.popBack()
        }
    }

    /**
     * S.AUTH.02 修复：触发生物识别认证，成功后调用 viewModel.login
     */
    fun triggerBiometricLogin() {
        if (activity == null) {
            return
        }
        scope.launch {
            val result = biometricAuthUtil.authenticate(activity)
            if (result is BiometricAuthUtil.BiometricResult.Success) {
                viewModel.login(username, password)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "登录") }) }
    ) { padding ->
        if (isLoading) {
            EmptyState(message = "登录中…", modifier = Modifier.padding(padding))
        } else {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(padding).fillMaxSize()
            ) {
                LoginForm(
                    username = username,
                    password = password,
                    onUsernameChange = { username = it },
                    onPasswordChange = { password = it },
                    onLogin = { viewModel.login(username, password) },
                    onBiometricLogin = { triggerBiometricLogin() },
                    biometricAuthUtil = biometricAuthUtil,
                    lockMessage = lockMessage,
                    modifier = Modifier.fillMaxSize()
                )
                BiometricAuthenticator(
                    biometricAuthUtil = biometricAuthUtil,
                    // S.AUTH.02 修复：onAuthenticated 回调有实际登录逻辑
                    onAuthenticated = { viewModel.login(username, password) },
                    onNotSupported = { /* 降级密码登录 */ },
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
