package com.diandian.bookkeeping.feature.settings

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.component.SettingsInfoRow
import com.diandian.bookkeeping.core.ui.theme.BrandTitleStyle

@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.launchIntent.collect { intent ->
            runCatching { context.startActivity(intent) }
                .onFailure {
                    snackbarHostState.showSnackbar("无法打开系统安装页面")
                }
        }
    }

    SecondaryPageScaffold(
        title = "关于",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) {
            AboutHeroCard(
                versionName = uiState.currentVersionName,
            )

            ResponsiveSectionCard(
                title = "应用更新",
            ) {
                UpdateSection(
                    uiState = uiState,
                    onCheckUpdate = viewModel::checkForUpdate,
                    onDownloadUpdate = viewModel::downloadUpdate,
                    onInstallUpdate = viewModel::installUpdate,
                )
            }

            ResponsiveSectionCard(
                title = "功能介绍",
            ) {
                AboutFeatureRow(
                    icon = Icons.Filled.AccountBalanceWallet,
                    title = "记账",
                    description = "支持支出、收入、转账三种账单类型，自定义分类和标签",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.CalendarMonth,
                    title = "日历",
                    description = "按日期查看每日收支净值和账单详情",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.BarChart,
                    title = "统计",
                    description = "月度/年度收支统计，分类排行和趋势分析",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.Category,
                    title = "分类与账户",
                    description = "自定义收支分类和多账户管理，支持资产负债概览",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.Search,
                    title = "搜索",
                    description = "按关键词快速检索账单，并支持进入账户相关账单页",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.CloudSync,
                    title = "云同步",
                    description = "支持智能同步，本机数据与云端安全同步",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.ImportExport,
                    title = "数据导入/导出",
                    description = "支持 CSV 格式备份与恢复",
                )
                AboutFeatureRow(
                    icon = Icons.Filled.Palette,
                    title = "主题设置",
                    description = "多种配色主题，支持明暗模式切换",
                )
            }
        }
    }
}

@Composable
private fun UpdateSection(
    uiState: AboutUiState,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = uiState.updateStatus
    val context = LocalContext.current
    val currentUpdate = when (status) {
        is AboutUpdateStatus.Available -> status.updateInfo
        is AboutUpdateStatus.Downloading -> status.updateInfo
        is AboutUpdateStatus.ReadyToInstall -> status.updateInfo
        is AboutUpdateStatus.Error -> status.updateInfo
        AboutUpdateStatus.Idle,
        AboutUpdateStatus.Checking,
        AboutUpdateStatus.UpToDate,
        -> null
    }
    val isChecking = status is AboutUpdateStatus.Checking
    val isDownloading = status is AboutUpdateStatus.Downloading

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsInfoRow(
            title = "当前版本",
            value = "v${uiState.currentVersionName}",
            subtitle = "versionCode ${uiState.currentVersionCode}",
            leadingContent = {
                Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = null,
                )
            },
        )

        currentUpdate?.let { updateInfo ->
            SettingsInfoRow(
                title = "可更新版本",
                value = "v${updateInfo.versionName}",
                subtitle = buildString {
                    append("versionCode ${updateInfo.versionCode}")
                    if (updateInfo.forceUpdate || uiState.currentVersionCode < updateInfo.minSupportedVersionCode) {
                        append(" · 建议尽快更新")
                    }
                },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                    )
                },
            )
        }

        when (status) {
            AboutUpdateStatus.Idle -> {
                Text(
                    text = "可在应用内检查新版本并直接下载安装包。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AboutUpdateStatus.Checking -> {
                UpdateStatusBlock(
                    title = "正在检查更新",
                    message = "正在从服务器获取最新版本信息，请稍候。",
                    trailing = {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    },
                )
            }

            AboutUpdateStatus.UpToDate -> {
                UpdateStatusBlock(
                    title = "当前已是最新版",
                    message = "服务器上的可发布版本与本机版本一致。",
                )
            }

            is AboutUpdateStatus.Available -> {
                UpdateStatusBlock(
                    title = "发现新版本 v${status.updateInfo.versionName}",
                    message = status.updateInfo.changelog.ifBlank { "当前版本可直接下载安装包并完成覆盖更新。" },
                )
            }

            is AboutUpdateStatus.Downloading -> {
                val progress = status.progress()
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    UpdateStatusBlock(
                        title = "正在下载更新",
                        message = buildString {
                            if (status.totalBytes > 0L) {
                                append("${(progress * 100).toInt()}%")
                                append(" · ")
                                append(Formatter.formatShortFileSize(context, status.downloadedBytes))
                                append(" / ")
                                append(Formatter.formatShortFileSize(context, status.totalBytes))
                            } else {
                                append("已下载 ")
                                append(Formatter.formatShortFileSize(context, status.downloadedBytes))
                            }
                        },
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            is AboutUpdateStatus.ReadyToInstall -> {
                UpdateStatusBlock(
                    title = "下载完成",
                    message = "安装包已校验通过，点击下方按钮即可进入系统安装流程。",
                )
            }

            is AboutUpdateStatus.Error -> {
                UpdateStatusBlock(
                    title = "更新失败",
                    message = status.message,
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = {
                    when (status) {
                        is AboutUpdateStatus.Available,
                        is AboutUpdateStatus.Error,
                        -> {
                            if (currentUpdate != null) {
                                onDownloadUpdate()
                            } else {
                                onCheckUpdate()
                            }
                        }

                        is AboutUpdateStatus.ReadyToInstall -> onInstallUpdate()
                        AboutUpdateStatus.Idle,
                        AboutUpdateStatus.UpToDate,
                        AboutUpdateStatus.Checking,
                        is AboutUpdateStatus.Downloading,
                        -> onCheckUpdate()
                    }
                },
                enabled = !isChecking && !isDownloading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when (status) {
                        AboutUpdateStatus.Idle -> "检查更新"
                        AboutUpdateStatus.Checking -> "检查中"
                        AboutUpdateStatus.UpToDate -> "重新检查"
                        is AboutUpdateStatus.Available -> "下载并安装"
                        is AboutUpdateStatus.Downloading -> "下载中"
                        is AboutUpdateStatus.ReadyToInstall -> "安装更新"
                        is AboutUpdateStatus.Error -> {
                            if (currentUpdate != null) "重新下载" else "重新检查"
                        }
                    }
                )
            }

            if (status is AboutUpdateStatus.Available || status is AboutUpdateStatus.ReadyToInstall) {
                OutlinedButton(
                    onClick = onCheckUpdate,
                    enabled = !isChecking && !isDownloading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("刷新版本信息")
                }
            }
        }
    }
}

@Composable
private fun UpdateStatusBlock(
    title: String,
    message: String,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                trailing?.let {
                    Box(
                        modifier = Modifier.align(Alignment.CenterEnd),
                    ) {
                        it()
                    }
                }
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun AboutUpdateStatus.Downloading.progress(): Float {
    return if (totalBytes > 0L) {
        (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
}

@Composable
private fun AboutHeroCard(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary,
                        ),
                    )
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.White.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color.White,
                    )
                }
                Text(
                    text = "点点记账",
                    style = BrandTitleStyle,
                    color = Color.White,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "版本 $versionName",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
                Text(
                    text = "记录每一笔收支，掌控财务生活",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    SettingsInfoRow(
        title = title,
        value = "",
        subtitle = description,
        modifier = modifier,
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
        },
    )
}
