package com.diandian.bookkeeping.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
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
        title = "账号资料",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) {
            ResponsiveSectionCard(title = "基础信息") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileAvatar(
                        avatarUri = avatarUri,
                        fallbackLabel = username.orEmpty(),
                        modifier = Modifier.size(64.dp),
                        textStyle = MaterialTheme.typography.titleLarge,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = username.orEmpty().ifBlank { "未设置用户名" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = phone.orEmpty().ifBlank { "未绑定手机号" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "UID ${uid.orEmpty().ifBlank { "未生成" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { avatarPickerLauncher.launch(SupportedAvatarMimeTypes) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("更换头像")
                    }
                    if (!avatarUri.isNullOrBlank()) {
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.contentResolver.releasePersistableUriPermission(
                                        Uri.parse(avatarUri),
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                                    )
                                }
                                scope.launch { authRepository.updateAvatarUri(null) }
                            },
                        ) {
                            Text("恢复默认")
                        }
                    }
                }
                Text(
                    text = "头像支持 ${SupportedAvatarFormatsLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            ResponsiveSectionCard(
                title = "账号操作",
                subtitle = if (marked) "当前账号已被标记，等待服务端后续处理" else "注销后会清空当前设备上的本地数据",
            ) {
                Button(
                    onClick = { showDeactivateDialog = true },
                    enabled = !marked && !isDeactivating,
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
                deactivateError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (showDeactivateDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeactivating) showDeactivateDialog = false },
            title = { Text("注销账号？") },
            text = { Text("此操作会清空当前设备上的本地数据，且不可恢复。") },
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
                    Text("确认注销", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeactivateDialog = false },
                    enabled = !isDeactivating,
                ) {
                    Text("取消")
                }
            },
        )
    }
}
