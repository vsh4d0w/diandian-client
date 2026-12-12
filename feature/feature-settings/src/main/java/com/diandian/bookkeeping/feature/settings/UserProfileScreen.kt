package com.diandian.bookkeeping.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.AppTextFieldLabel
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.BrandTitleStyle
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
    onNavigateBack: () -> Unit,
    authRepository: AuthRepository,
    modifier: Modifier = Modifier,
) {
    val username by authRepository.currentUsername.collectAsStateWithLifecycle(initialValue = null)
    val phone by authRepository.currentPhone.collectAsStateWithLifecycle(initialValue = null)
    val uid by authRepository.currentUid.collectAsStateWithLifecycle(initialValue = null)
    val avatarUri by authRepository.currentAvatarUri.collectAsStateWithLifecycle(initialValue = null)
    val marked by authRepository.currentMarked.collectAsStateWithLifecycle(initialValue = false)
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeactivateDialog by remember { mutableStateOf(false) }
    var isDeactivating by remember { mutableStateOf(false) }
    var deactivateError by remember { mutableStateOf<String?>(null) }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult

        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }

        if (!avatarUri.isNullOrBlank() && avatarUri != uri.toString()) {
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(avatarUri),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }

        scope.launch {
            authRepository.updateAvatarUri(uri.toString())
        }
    }

    SecondaryPageScaffold(
        title = "用户信息",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) { metrics ->
            AvatarHeroCard(
                avatarUri = avatarUri,
                username = username.orEmpty(),
                phone = phone.orEmpty(),
                wideLayout = metrics.wideLayout,
                onChangeAvatar = {
                    avatarPickerLauncher.launch(SupportedAvatarMimeTypes)
                },
                onResetAvatar = {
                    if (!avatarUri.isNullOrBlank()) {
                        runCatching {
                            context.contentResolver.releasePersistableUriPermission(
                                Uri.parse(avatarUri),
                                Intent.FLAG_GRANT_READ_URI_PERMISSION,
                            )
                        }
                        scope.launch {
                            authRepository.updateAvatarUri(null)
                        }
                    }
                },
            )

            ProfileInfoFormCard(
                username = username.orEmpty(),
                phone = phone.orEmpty(),
                uid = uid.orEmpty(),
            )

            DangerZoneCard(
                isMarked = marked,
                isDeactivating = isDeactivating,
                errorMessage = deactivateError,
                onDeactivateClick = {
                    showDeactivateDialog = true
                },
            )
        }
    }

    if (showDeactivateDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeactivating) showDeactivateDialog = false },
            title = { Text("确定吗？") },
            text = { Text("这会导致本地数据删除！") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isDeactivating = true
                            deactivateError = null
                            authRepository.deactivateCurrentUser()
                                .onFailure { error ->
                                    deactivateError = error.message ?: "注销失败"
                                }
                            isDeactivating = false
                            showDeactivateDialog = false
                        }
                    },
                    enabled = !isDeactivating,
                ) {
                    Text("yes", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeactivateDialog = false },
                    enabled = !isDeactivating,
                ) {
                    Text("no")
                }
            },
        )
    }
}

@Composable
private fun AvatarHeroCard(
    avatarUri: String?,
    username: String,
    phone: String,
    wideLayout: Boolean,
    onChangeAvatar: () -> Unit,
    onResetAvatar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer,
                            ),
                        ),
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 24.dp, y = (-18).dp)
                        .size(116.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-28).dp, y = 28.dp)
                        .size(88.dp)
                        .background(Color.White.copy(alpha = 0.08f), CircleShape),
                )

                if (!wideLayout) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ProfileAvatar(
                            avatarUri = avatarUri,
                            fallbackLabel = username,
                            modifier = Modifier.size(92.dp),
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            textStyle = MaterialTheme.typography.displaySmall,
                        )
                        AvatarHeroText(
                            username = username,
                            phone = phone,
                            centered = true,
                        )
                        AvatarActionButtons(
                            hasCustomAvatar = !avatarUri.isNullOrBlank(),
                            stacked = true,
                            onChangeAvatar = onChangeAvatar,
                            onResetAvatar = onResetAvatar,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(
                            avatarUri = avatarUri,
                            fallbackLabel = username,
                            modifier = Modifier.size(88.dp),
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            textStyle = MaterialTheme.typography.headlineLarge,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AvatarHeroText(
                                username = username,
                                phone = phone,
                                centered = false,
                            )
                            AvatarActionButtons(
                                hasCustomAvatar = !avatarUri.isNullOrBlank(),
                                stacked = false,
                                onChangeAvatar = onChangeAvatar,
                                onResetAvatar = onResetAvatar,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarHeroText(
    username: String,
    phone: String,
    centered: Boolean,
) {
    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "点点记账",
            style = BrandTitleStyle,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = username.ifBlank { "未设置用户名" },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.2f),
        ) {
            Text(
                text = phone.ifBlank { "未绑定手机号" },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Text(
            text = "支持 $SupportedAvatarFormatsLabel",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
        )
    }
}

@Composable
private fun AvatarActionButtons(
    hasCustomAvatar: Boolean,
    stacked: Boolean,
    onChangeAvatar: () -> Unit,
    onResetAvatar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (stacked) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onChangeAvatar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("更换头像")
            }
            OutlinedButton(
                onClick = onResetAvatar,
                enabled = hasCustomAvatar,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("恢复默认")
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onChangeAvatar,
                modifier = Modifier.weight(1f),
            ) {
                Text("更换头像")
            }
            OutlinedButton(
                onClick = onResetAvatar,
                enabled = hasCustomAvatar,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "恢复默认",
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoFormCard(
    username: String,
    phone: String,
    uid: String,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "基础信息",
        subtitle = "当前阶段仅调整资料表单样式，不改变账号信息来源与提交逻辑",
        modifier = modifier,
    ) {
        ProfileInfoField(
            label = "用户名",
            value = username.ifBlank { "未获取到用户名" },
            icon = Icons.Filled.Person,
        )
        ProfileInfoField(
            label = "手机号",
            value = phone.ifBlank { "未绑定手机号" },
            icon = Icons.Filled.Call,
        )
        ProfileInfoField(
            label = "用户 UID",
            value = uid.ifBlank { "未生成 UID" },
            icon = Icons.Filled.Fingerprint,
        )
    }
}

@Composable
private fun ProfileInfoField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    AppTextField(
        value = value,
        onValueChange = {},
        modifier = modifier,
        readOnly = true,
        singleLine = true,
        label = {
            AppTextFieldLabel(text = label)
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
        },
    )
}

@Composable
private fun DangerZoneCard(
    isMarked: Boolean,
    isDeactivating: Boolean,
    errorMessage: String?,
    onDeactivateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "账号操作",
        subtitle = if (isMarked) "当前账号已被标记，等待服务端后续处理" else "注销后会清空当前设备上的本地数据",
        modifier = modifier,
    ) {
        Button(
            onClick = onDeactivateClick,
            enabled = !isMarked && !isDeactivating,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.38f),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isDeactivating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onError,
                )
            } else {
                Text("注销账号")
            }
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
