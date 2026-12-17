package com.diandian.bookkeeping.feature.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.sync.SyncDirection
import com.diandian.bookkeeping.core.data.sync.SyncState
import com.diandian.bookkeeping.core.data.sync.SyncStatusSnapshot
import com.diandian.bookkeeping.core.ui.component.CompactInfoRow
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SyncViewModel = hiltViewModel(),
) {
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingCount.collectAsStateWithLifecycle()
    val statusSnapshot by viewModel.statusSnapshot.collectAsStateWithLifecycle()
    val lastAdvancedResult by viewModel.lastAdvancedResult.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val serverConfig by viewModel.serverConfig.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "云同步",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            ServerConfigCard(
                config = serverConfig,
                isLoggedIn = isLoggedIn,
                onSave = viewModel::saveServerConfig,
                onClear = viewModel::clearServerConfig,
                onNavigateToLogin = onNavigateToLogin,
            )

            if (!isLoggedIn) {
                LocalModeNotice(onNavigateToLogin = onNavigateToLogin)
            } else {
                SyncStatusSection(
                    syncState = syncState,
                    pendingCount = pendingCount,
                    statusSnapshot = statusSnapshot,
                    serverAddress = serverConfig?.address ?: "未配置",
                )
                SyncAdvancedSection(
                    enabled = syncState !is SyncState.Syncing,
                    lastAction = lastAdvancedResult?.let {
                        "${it.action} · 账单 ${it.billCount} / 分类 ${it.categoryCount} / 账户 ${it.accountCount} · ${formatTimestamp(it.timestamp)}"
                    },
                    onAdvancedSync = viewModel::onAdvancedSyncClick,
                )
            }
        }
    }
}

@Composable
private fun SyncStatusSection(
    syncState: SyncState,
    pendingCount: Int,
    statusSnapshot: SyncStatusSnapshot,
    serverAddress: String,
) {
    val local = statusSnapshot.local
    val remote = statusSnapshot.remote

    ResponsiveSectionCard(title = "同步状态") {
        CompactInfoRow(label = "当前状态", value = syncStateLabel(syncState))
        CompactInfoRow(label = "待同步记录", value = "$pendingCount 条")
        CompactInfoRow(
            label = "本机数据",
            value = if (local.hasData) "有数据（${local.counts.totalCount} 条）" else "空",
        )
        CompactInfoRow(label = "本机账单/分类/账户", value = formatCounts(local.counts.billCount, local.counts.categoryCount, local.counts.accountCount))

        if (remote == null) {
            CompactInfoRow(label = "服务器地址", value = serverAddress)
            CompactInfoRow(label = "云端状态", value = statusSnapshot.remoteErrorMessage ?: "暂未获取云端状态")
        } else {
            CompactInfoRow(label = "云端状态", value = if (remote.hasData) "有数据（${remote.counts.totalCount} 条）" else "空")
            CompactInfoRow(label = "云端账单/分类/账户", value = formatCounts(remote.counts.billCount, remote.counts.categoryCount, remote.counts.accountCount))
            CompactInfoRow(label = "云端版本", value = "v${remote.serverVersion}")
            CompactInfoRow(label = "最后写入", value = if (remote.lastUpdated > 0L) formatTimestamp(remote.lastUpdated) else "暂无")
        }

        CompactInfoRow(
            label = "上次成功同步",
            value = if (local.lastSyncTime > 0L) formatTimestamp(local.lastSyncTime) else "还没有成功同步记录",
        )
        if (syncState is SyncState.Error) {
            Text(
                text = syncState.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SyncAdvancedSection(
    enabled: Boolean,
    lastAction: String?,
    onAdvancedSync: (SyncDirection) -> Unit,
) {
    var pendingAction by remember { mutableStateOf<SyncDirection?>(null) }

    ResponsiveSectionCard(
        title = "高级操作",
        subtitle = "直接覆盖一端数据，仅用于纠偏排障",
    ) {
        OutlinedButton(
            onClick = { pendingAction = SyncDirection.PUSH_ONLY },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("用本机覆盖云端")
        }
        OutlinedButton(
            onClick = { pendingAction = SyncDirection.PULL_ONLY },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("从云端恢复本机")
        }
        if (lastAction != null) {
            Text(
                text = "上次高级操作：$lastAction",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    pendingAction?.let { direction ->
        val title = if (direction == SyncDirection.PUSH_ONLY) "确认用本机覆盖云端？" else "确认从云端恢复本机？"
        val message = if (direction == SyncDirection.PUSH_ONLY) {
            "此操作会把当前设备的数据直接覆盖到云端。系统会先备份云端数据，但仍属于高风险操作。"
        } else {
            "此操作会用云端数据替换当前设备本地数据。本机尚未同步的变更将会丢失。"
        }
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingAction = null
                        onAdvancedSync(direction)
                    },
                ) {
                    Text(
                        text = if (direction == SyncDirection.PUSH_ONLY) "确认继续" else "确认恢复",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) { Text("取消") }
            },
        )
    }
}

private fun syncStateLabel(syncState: SyncState): String {
    return when (syncState) {
        is SyncState.Idle -> "空闲"
        is SyncState.Syncing -> "同步中"
        is SyncState.Success -> "同步成功"
        is SyncState.Error -> "同步失败"
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

private fun formatCounts(billCount: Int, categoryCount: Int, accountCount: Int): String {
    return "$billCount / $categoryCount / $accountCount"
}
