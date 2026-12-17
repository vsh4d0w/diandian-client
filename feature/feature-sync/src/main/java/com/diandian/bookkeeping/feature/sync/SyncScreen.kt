package com.diandian.bookkeeping.feature.sync

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.sync.AdvancedSyncResult
import com.diandian.bookkeeping.core.data.sync.SmartSyncAction
import com.diandian.bookkeeping.core.data.sync.SmartSyncDecision
import com.diandian.bookkeeping.core.data.sync.SyncDirection
import com.diandian.bookkeeping.core.data.sync.SyncEntityCounts
import com.diandian.bookkeeping.core.data.sync.SyncState
import com.diandian.bookkeeping.core.data.sync.SyncStatusSnapshot
import com.diandian.bookkeeping.core.ui.component.CompactInfoRow
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.appAccentOutline
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundEnd
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundStart
import com.diandian.bookkeeping.core.ui.theme.appPageSurface
import com.diandian.bookkeeping.core.ui.theme.appTintedSurface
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
    val lastDecision by viewModel.lastDecision.collectAsStateWithLifecycle()
    val lastAdvancedResult by viewModel.lastAdvancedResult.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val serverConfig by viewModel.serverConfig.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "云同步",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        val palette = rememberSyncPalette()

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.backgroundTop, palette.backgroundBottom),
                    ),
                ),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 10.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                ResponsivePageContentWidth {
                    ServerConfigCard(
                        config = serverConfig,
                        isLoggedIn = isLoggedIn,
                        onSave = viewModel::saveServerConfig,
                        onClear = viewModel::clearServerConfig,
                        onNavigateToLogin = onNavigateToLogin,
                    )
                }
            }

            if (!isLoggedIn) {
                item {
                    ResponsivePageContentWidth {
                        LocalModeNotice(onNavigateToLogin = onNavigateToLogin)
                    }
                }
            }

            if (isLoggedIn) {
            item {
                ResponsivePageContentWidth {
                    SyncHeroCard(
                        syncState = syncState,
                        pendingCount = pendingCount,
                        statusSnapshot = statusSnapshot,
                        lastDecision = lastDecision,
                        palette = palette,
                    )
                }
            }

            item {
                ResponsivePageContentWidth {
                    SyncActionHub(
                        syncState = syncState,
                        lastDecision = lastDecision,
                        onSmartSync = viewModel::onSmartSyncClick,
                        onAdvancedSync = viewModel::onAdvancedSyncClick,
                        palette = palette,
                    )
                }
            }

            item {
                ResponsivePageContentWidth {
                    SyncStatusOverviewCard(
                        syncState = syncState,
                        statusSnapshot = statusSnapshot,
                        pendingCount = pendingCount,
                        serverAddress = serverConfig?.address ?: "未配置",
                        palette = palette,
                    )
                }
            }

            item {
                ResponsivePageContentWidth {
                    SyncDecisionDetailCard(
                        lastDecision = lastDecision,
                        lastResult = lastAdvancedResult,
                        palette = palette,
                    )
                }
            }
            }
        }
    }
}

private data class SyncPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroOutline: Color,
    val heroTitle: Color,
    val heroText: Color,
    val cardColor: Color,
    val cardBorder: Color,
    val chipColor: Color,
    val chipText: Color,
    val subtleText: Color,
    val accentSurface: Color,
    val cautionSurface: Color,
)

private data class SyncMetric(
    val label: String,
    val value: String,
)

private data class SyncInfoItem(
    val label: String,
    val value: String,
)

@Composable
private fun rememberSyncPalette(): SyncPalette {
    val colorScheme = MaterialTheme.colorScheme
    return SyncPalette(
        backgroundTop = appPageBackgroundStart(lightAlpha = 0.09f, darkAlpha = 0.16f),
        backgroundBottom = appPageBackgroundEnd(lightAlpha = 0.05f, darkAlpha = 0.1f),
        heroStart = appTintedSurface(
            tint = colorScheme.primaryContainer,
            lightAlpha = 0.9f,
            darkAlpha = 0.84f,
            base = colorScheme.background,
        ),
        heroEnd = appTintedSurface(
            tint = colorScheme.tertiaryContainer,
            lightAlpha = 0.8f,
            darkAlpha = 0.72f,
            base = colorScheme.background,
        ),
        heroOutline = appAccentOutline(
            accent = colorScheme.onPrimaryContainer,
            lightAlpha = 0.12f,
            darkAlpha = 0.22f,
        ),
        heroTitle = colorScheme.onPrimaryContainer,
        heroText = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        cardColor = appPageSurface(lightAlpha = 0.96f, darkAlpha = 0.84f),
        cardBorder = appOutlineVariant(lightAlpha = 0.18f, darkAlpha = 0.3f),
        chipColor = appTintedSurface(
            tint = colorScheme.surface,
            lightAlpha = 0.72f,
            darkAlpha = 0.2f,
            base = Color.Transparent,
        ),
        chipText = colorScheme.onSurface,
        subtleText = colorScheme.onSurfaceVariant,
        accentSurface = appTintedSurface(
            tint = colorScheme.primary,
            lightAlpha = 0.1f,
            darkAlpha = 0.16f,
        ),
        cautionSurface = appTintedSurface(
            tint = colorScheme.error,
            lightAlpha = 0.08f,
            darkAlpha = 0.14f,
        ),
    )
}

@Composable
private fun SyncHeroCard(
    syncState: SyncState,
    pendingCount: Int,
    statusSnapshot: SyncStatusSnapshot,
    lastDecision: SmartSyncDecision?,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    val heroCopy = heroCopy(syncState = syncState, pendingCount = pendingCount, lastDecision = lastDecision)
    val local = statusSnapshot.local
    val remote = statusSnapshot.remote
    val metrics = listOf(
        SyncMetric(
            label = "待同步",
            value = "${pendingCount} 条",
        ),
        SyncMetric(
            label = "本机数据",
            value = if (local.hasData) "${local.counts.totalCount} 条" else "空",
        ),
        SyncMetric(
            label = "云端状态",
            value = when {
                remote == null && statusSnapshot.remoteErrorMessage != null -> "读取失败"
                remote == null -> "未获取"
                remote.hasData -> "${remote.counts.totalCount} 条"
                else -> "空"
            },
        ),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, palette.heroOutline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.heroStart, palette.heroEnd),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    SyncStatusBadge(
                        syncState = syncState,
                        large = true,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = heroCopy.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.heroTitle,
                        )
                        Text(
                            text = heroCopy.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.heroText,
                        )
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (maxWidth < 420.dp) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            metrics.forEach { metric ->
                                SyncMetricChip(
                                    label = metric.label,
                                    value = metric.value,
                                    palette = palette,
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            metrics.forEach { metric ->
                                SyncMetricChip(
                                    label = metric.label,
                                    value = metric.value,
                                    palette = palette,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                val lastSyncText = if (local.lastSyncTime > 0L) {
                    "上次成功同步于 ${formatTimestamp(local.lastSyncTime)}"
                } else {
                    "当前还没有成功同步记录"
                }
                Text(
                    text = lastSyncText,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.heroText,
                )
            }
        }
    }
}

private data class SyncHeroCopy(
    val title: String,
    val description: String,
)

private fun heroCopy(
    syncState: SyncState,
    pendingCount: Int,
    lastDecision: SmartSyncDecision?,
): SyncHeroCopy {
    return when (syncState) {
        is SyncState.Idle -> {
            if (pendingCount > 0) {
                SyncHeroCopy(
                    title = "有待同步变更",
                    description = "建议执行智能同步",
                )
            } else {
                SyncHeroCopy(
                    title = "同步已就绪",
                    description = lastDecision?.let { "最近判断：${it.label}" } ?: "无进行中的同步任务",
                )
            }
        }

        is SyncState.Syncing -> SyncHeroCopy(
            title = "正在同步",
            description = "请等待完成",
        )

        is SyncState.Success -> SyncHeroCopy(
            title = "同步完成",
            description = "本机与云端已刷新",
        )

        is SyncState.Error -> SyncHeroCopy(
            title = "同步出错",
            description = syncState.message,
        )
    }
}

@Composable
private fun SyncMetricChip(
    label: String,
    value: String,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = palette.chipColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = palette.chipText,
            )
        }
    }
}

@Composable
private fun SyncActionHub(
    syncState: SyncState,
    lastDecision: SmartSyncDecision?,
    onSmartSync: () -> Unit,
    onAdvancedSync: (SyncDirection) -> Unit,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    val isSyncing = syncState is SyncState.Syncing
    var pendingAction by remember { mutableStateOf<SyncDirection?>(null) }

    ResponsiveSectionCard(
        title = "同步操作",
        modifier = modifier,
        containerColor = palette.cardColor,
        borderColor = palette.cardBorder,
    ) {
        AuthoredDecisionPanel(
            lastDecision = lastDecision,
            palette = palette,
        )

        Button(
            onClick = onSmartSync,
            enabled = !isSyncing,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("同步中...")
            } else {
                Icon(
                    imageVector = Icons.Filled.Sync,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("执行智能同步")
            }
        }

        Text(
            text = "自动判断上传、拉取或合并",
            style = MaterialTheme.typography.bodySmall,
            color = palette.subtleText,
        )

        SyncDangerPanel(
            onPushOnly = { pendingAction = SyncDirection.PUSH_ONLY },
            onPullOnly = { pendingAction = SyncDirection.PULL_ONLY },
            enabled = !isSyncing,
            palette = palette,
        )

        pendingAction?.let { direction ->
            val title = if (direction == SyncDirection.PUSH_ONLY) {
                "确认用本机覆盖云端？"
            } else {
                "确认从云端恢复本机？"
            }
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
                    TextButton(onClick = { pendingAction = null }) {
                        Text("取消")
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthoredDecisionPanel(
    lastDecision: SmartSyncDecision?,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    val icon = when (lastDecision?.action) {
        SmartSyncAction.ALREADY_UP_TO_DATE -> Icons.Filled.DoneAll
        SmartSyncAction.RESTORE_LOCAL_FROM_CLOUD -> Icons.Filled.Download
        SmartSyncAction.INITIALIZE_CLOUD_FROM_LOCAL,
        SmartSyncAction.PUSH_LOCAL_CHANGES -> Icons.Filled.Upload
        SmartSyncAction.PULL_REMOTE_CHANGES -> Icons.Filled.Download
        SmartSyncAction.MERGE_LOCAL_AND_REMOTE -> Icons.Filled.Hub
        null -> Icons.Filled.Insights
    }
    val title = lastDecision?.label ?: "还没有智能判断记录"
    val description = lastDecision?.reason ?: "执行智能同步后，这里会展示判断依据。"

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.accentSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.52f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp).size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtleText,
                )
            }
        }
    }
}

@Composable
private fun SyncDangerPanel(
    onPushOnly: () -> Unit,
    onPullOnly: () -> Unit,
    enabled: Boolean,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "高级操作",
        subtitle = "直接覆盖一端数据，仅用于纠偏排障",
        modifier = modifier,
        containerColor = palette.cautionSurface,
        borderColor = palette.cardBorder,
    ) {
        OutlinedButton(
            onClick = onPushOnly,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("用本机覆盖云端")
        }

        OutlinedButton(
            onClick = onPullOnly,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.CloudSync,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("从云端恢复本机")
        }
    }
}

@Composable
private fun SyncStatusOverviewCard(
    syncState: SyncState,
    statusSnapshot: SyncStatusSnapshot,
    pendingCount: Int,
    serverAddress: String,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    val local = statusSnapshot.local
    val remote = statusSnapshot.remote
    val localItems = listOf(
        SyncInfoItem("当前状态", syncStateLabel(syncState)),
        SyncInfoItem("待同步记录", "${pendingCount} 条"),
        SyncInfoItem("本机数据", if (local.hasData) "有数据（${local.counts.totalCount} 条）" else "空"),
        SyncInfoItem("账单/分类/账户", formatCounts(local.counts)),
        SyncInfoItem("版本游标", "确认 v${local.lastAckServerVersion} / 拉取 v${local.lastPulledServerVersion}"),
        SyncInfoItem("上次同步", if (local.lastSyncTime > 0) formatTimestamp(local.lastSyncTime) else "从未同步"),
    )
    val remoteItems = if (remote == null) {
        listOf(
            SyncInfoItem("服务器地址", serverAddress),
            SyncInfoItem(
                label = "云端状态",
                value = statusSnapshot.remoteErrorMessage ?: "暂未获取云端状态",
            ),
        )
    } else {
        listOf(
            SyncInfoItem("服务器地址", serverAddress),
            SyncInfoItem("云端数据", if (remote.hasData) "有数据（${remote.counts.totalCount} 条）" else "空"),
            SyncInfoItem("云端版本", "v${remote.serverVersion}"),
            SyncInfoItem("最后写入", if (remote.lastUpdated > 0L) formatTimestamp(remote.lastUpdated) else "暂无"),
            SyncInfoItem("账单/分类/账户", formatCounts(remote.counts)),
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val wide = maxWidth >= 720.dp

        if (wide) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SyncInfoCard(
                    title = "本机状态",
                    icon = Icons.Filled.Security,
                    items = localItems,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                SyncInfoCard(
                    title = "云端状态",
                    icon = Icons.Filled.CloudDone,
                    items = remoteItems,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SyncInfoCard(
                    title = "本机状态",
                    icon = Icons.Filled.Security,
                    items = localItems,
                    palette = palette,
                )
                SyncInfoCard(
                    title = "云端状态",
                    icon = Icons.Filled.CloudDone,
                    items = remoteItems,
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun SyncInfoCard(
    title: String,
    icon: ImageVector,
    items: List<SyncInfoItem>,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = title,
        modifier = modifier,
        containerColor = palette.cardColor,
        borderColor = palette.cardBorder,
        headerLeadingContent = {
            Surface(
                shape = CircleShape,
                color = palette.accentSurface,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(18.dp),
                )
            }
        },
    ) {
        items.forEach { item ->
            CompactInfoRow(label = item.label, value = item.value)
        }
    }
}

@Composable
private fun SyncDecisionDetailCard(
    lastDecision: SmartSyncDecision?,
    lastResult: AdvancedSyncResult?,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "同步记录",
        modifier = modifier,
        containerColor = palette.cardColor,
        borderColor = palette.cardBorder,
        headerLeadingContent = {
            Surface(
                shape = CircleShape,
                color = palette.accentSurface,
            ) {
                Icon(
                    imageVector = Icons.Filled.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(18.dp),
                )
            }
        },
    ) {
        if (lastDecision == null) {
            EmptyHint(
                text = "还没有智能同步记录",
                palette = palette,
            )
        } else {
            CompactInfoRow(label = "最近动作", value = lastDecision.label)
            CompactInfoRow(
                label = "状态依据",
                value = "本机 v${lastDecision.local.lastKnownServerVersion} / 云端 v${lastDecision.remote.serverVersion}",
            )
            Text(
                text = lastDecision.reason,
                style = MaterialTheme.typography.bodySmall,
                color = palette.subtleText,
            )
        }

        if (lastResult != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.accentSurface,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "最近高级操作",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    CompactInfoRow(label = "操作类型", value = lastResult.action)
                    CompactInfoRow(label = "执行时间", value = formatTimestamp(lastResult.timestamp))
                    CompactInfoRow(
                        label = "数据量",
                        value = "账单 ${lastResult.billCount} / 分类 ${lastResult.categoryCount} / 账户 ${lastResult.accountCount}",
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(
    text: String,
    palette: SyncPalette,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.accentSurface,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = palette.subtleText,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
}

@Composable
private fun SyncStatusBadge(
    syncState: SyncState,
    large: Boolean = false,
) {
    val icon = when (syncState) {
        is SyncState.Idle -> Icons.Filled.CloudSync
        is SyncState.Syncing -> Icons.Filled.CloudUpload
        is SyncState.Success -> Icons.Filled.CloudDone
        is SyncState.Error -> Icons.Filled.CloudOff
    }
    val tint = when (syncState) {
        is SyncState.Idle -> MaterialTheme.colorScheme.primary
        is SyncState.Syncing -> MaterialTheme.colorScheme.tertiary
        is SyncState.Success -> MaterialTheme.colorScheme.primary
        is SyncState.Error -> MaterialTheme.colorScheme.error
    }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
    ) {
        if (syncState is SyncState.Syncing) {
            Box(
                modifier = Modifier
                    .padding(if (large) 14.dp else 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(if (large) 34.dp else 22.dp),
                    strokeWidth = 2.5.dp,
                    color = tint,
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(if (large) 14.dp else 10.dp)
                    .size(if (large) 34.dp else 22.dp),
            )
        }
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

private fun formatCounts(counts: SyncEntityCounts): String {
    return "${counts.billCount} / ${counts.categoryCount} / ${counts.accountCount}"
}
