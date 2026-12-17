package com.diandian.bookkeeping.feature.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.AppTextFieldLabel

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var username by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showAsciiDialog by rememberSaveable { mutableStateOf(false) }
    val isUsernameValid = username.isNotEmpty() && username.length <= 10 && username.all { it.code in 33..126 }
    val isPhoneValid = phone.length == 11

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onRegisterSuccess()
        }
    }

    AuthScreenScaffold(
        title = "注册账号",
        subtitle = "",
        alternateActionText = "已有账号？登录",
        onAlternateAction = onNavigateToLogin,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) {
        AppTextField(
            value = username,
            onValueChange = { username = it },
            label = { AppTextFieldLabel("用户名") },
            placeholder = {
                Text(
                    text = "例如：lanzq",
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            supportingText = {
                val linkColor = MaterialTheme.colorScheme.primary
                val textColor = MaterialTheme.colorScheme.onSurfaceVariant
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = textColor)) {
                            append("1-10 个字符，仅允许 ")
                        }
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "ascii_rule",
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = linkColor,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                ),
                                linkInteractionListener = {
                                    showAsciiDialog = true
                                },
                            ),
                        ) {
                            append("ASCII 33-126")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            isError = username.isNotEmpty() && !isUsernameValid,
            modifier = Modifier.fillMaxWidth(),
        )

        AppTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { AppTextFieldLabel("手机号") },
            placeholder = {
                Text(
                    text = "11 位大陆手机号",
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            supportingText = { Text("仅支持大陆手机号码") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
            isError = phone.isNotEmpty() && !isPhoneValid,
            modifier = Modifier.fillMaxWidth(),
        )

        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = { AppTextFieldLabel("密码") },
            placeholder = {
                Text(
                    text = "至少 6 个字符",
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            supportingText = { Text("至少 6 个字符") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
            ),
            isError = password.isNotEmpty() && password.length < 6,
            trailingIcon = {
                PasswordVisibilityToggle(
                    passwordVisible = passwordVisible,
                    onToggle = { passwordVisible = !passwordVisible },
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        AppTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { AppTextFieldLabel("确认密码") },
            placeholder = {
                Text(
                    text = "再次输入密码",
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            isError = confirmPassword.isNotEmpty() && confirmPassword != password,
            supportingText = {
                if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                    Text("两次密码不一致", color = MaterialTheme.colorScheme.error)
                }
            },
            trailingIcon = {
                PasswordVisibilityToggle(
                    passwordVisible = passwordVisible,
                    onToggle = { passwordVisible = !passwordVisible },
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        val isValid = isUsernameValid && isPhoneValid && password.length >= 6 && password == confirmPassword

        Button(
            onClick = { viewModel.register(username, phone, password) },
            enabled = !uiState.isLoading && isValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("注册")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }

    if (showAsciiDialog) {
        AlertDialog(
            onDismissRequest = { showAsciiDialog = false },
            title = { Text("支持的字符") },
            text = {
                Text(
                    "数字 (0-9):\n0 1 2 3 4 5 6 7 8 9\n\n" +
                        "大写字母 (A-Z):\nA B C D E F G H I J K L M\nN O P Q R S T U V W X Y Z\n\n" +
                        "小写字母 (a-z):\na b c d e f g h i j k l m\nn o p q r s t u v w x y z\n\n" +
                        "标点/符号 (32 个):\n! \" # \$ % & ' ( ) * + , - . /\n: ; < = > ? @ [ \\ ] ^ _ ` { | } ~",
                )
            },
            confirmButton = {
                TextButton(onClick = { showAsciiDialog = false }) {
                    Text("知道了")
                }
            },
        )
    }
}
