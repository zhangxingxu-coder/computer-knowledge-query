package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ckq.mobile.platform.BiometricAuthUtil

/**
 * 登录表单（AND-T-025）
 * 账号密码输入 + 生物识别登录按钮（FR-05.1/MFR-05.1）。
 *
 * S.AUTH.02 修复：改为受控组件，用户名/密码状态提升到 LoginPage，
 * 使生物识别登录回调可获取凭据调用 viewModel.login。
 */
@Composable
fun LoginForm(
    username: String,
    password: String,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onBiometricLogin: () -> Unit,
    biometricAuthUtil: BiometricAuthUtil,
    lockMessage: String? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "登录",
            style = MaterialTheme.typography.titleLarge
        )
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text(text = "账号") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text(text = "密码") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
        if (lockMessage != null) {
            ValidationHint(message = lockMessage, modifier = Modifier.fillMaxWidth())
        }
        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "登录")
        }
        if (biometricAuthUtil.isAvailable()) {
            Button(
                onClick = onBiometricLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "生物识别登录")
            }
        }
    }
}
