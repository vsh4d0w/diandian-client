package com.diandian.bookkeeping.feature.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

@Composable
fun ExportScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExportViewModel = hiltViewModel(),
) {
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv { csvContent ->
                writeToUri(context, uri, csvContent)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            val csvContent = readFromUri(context, uri)
            if (csvContent != null) {
                viewModel.importCsv(csvContent)
            }
        }
    }

    SecondaryPageScaffold(
        title = "数据导入/导出",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            ExportHeroCard()

            ResponsiveSectionCard(
                title = "导出账单",
                subtitle = "生成一份可在 Excel、WPS 或 Numbers 中查看的 CSV 备份文件",
            ) {
                OperationStateCard(
                    state = exportState,
                    idleIcon = Icons.Filled.FileDownload,
                    idleTitle = "导出账单数据",
                    idleDescription = "选择保存位置后，会导出当前账本中的全部账单记录。",
                    actionLabel = "选择保存位置",
                    onAction = { exportLauncher.launch("diandian_bills.csv") },
                    onReset = { viewModel.resetState() },
                )
            }

            ResponsiveSectionCard(
                title = "导入账单",
                subtitle = "从外部 CSV 文件恢复或迁移账单数据，缺失的账户会自动创建，重复记录会自动跳过",
            ) {
                OperationStateCard(
                    state = importState,
                    idleIcon = Icons.Filled.FileUpload,
                    idleTitle = "导入账单数据",
                    idleDescription = "从 CSV 文件读取账单数据，适合旧设备迁移或离线恢复。",
                    actionLabel = "选择 CSV 文件",
                    onAction = { importLauncher.launch("text/*") },
                    onReset = { viewModel.resetImportState() },
                )
            }

            ResponsiveSectionCard(
                title = "文件要求",
                subtitle = "导入前请确认文件编码和列顺序符合当前账本格式",
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CsvRequirementItem(
                        title = "列顺序（共 13 列）",
                        description = "日期、类型、分类、账户、目标账户、金额(元)、备注、不计入收支、消费场景、餐段、人数、城市、实体ID",
                    )
                    CsvRequirementItem(
                        title = "必填列",
                        description = "日期、类型、分类、账户、金额(元)；转账必须填写目标账户。",
                    )
                    CsvRequirementItem(
                        title = "填写规则",
                        description = "日期：yyyy-MM-dd HH:mm；类型：支出/收入/转账；金额(元)最多两位小数；账户按名称匹配，不存在的账户会自动创建。",
                    )
                    CsvRequirementItem(
                        title = "编码与引号",
                        description = "UTF-8（导出带 BOM）；含逗号、引号或换行的内容请用双引号包裹。",
                    )
                }
            }
        }
    }
}

@Composable
private fun CsvRequirementItem(
    title: String,
    description: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ExportHeroCard(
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
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer,
                        ),
                    ),
                )
                .padding(horizontal = 24.dp, vertical = 22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.32f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileDownload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "CSV 数据工具",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.74f),
                    )
                    Text(
                        text = "备份、迁移和恢复账单数据",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "导出用于留档，导入用于恢复或多设备迁移。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OperationStateCard(
    state: ExportState,
    idleIcon: androidx.compose.ui.graphics.vector.ImageVector,
    idleTitle: String,
    idleDescription: String,
    actionLabel: String,
    onAction: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (state) {
            is ExportState.Idle -> {
                OperationStatusIcon(
                    icon = idleIcon,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                )
                Text(
                    text = idleTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = idleDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(actionLabel)
                }
            }

            is ExportState.Exporting -> {
                CircularProgressIndicator()
                Text(
                    text = "正在处理，请稍候…",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }

            is ExportState.Success -> {
                OperationStatusIcon(
                    icon = Icons.Filled.CheckCircle,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                )
                Text(
                    text = "操作成功",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "共处理 ${state.count} 条账单记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("返回")
                }
            }

            is ExportState.Error -> {
                OperationStatusIcon(
                    icon = Icons.Filled.Error,
                    tint = MaterialTheme.colorScheme.error,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                )
                Text(
                    text = "操作失败",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("重试")
                }
            }
        }
    }
}

@Composable
private fun OperationStateCard(
    state: ImportState,
    idleIcon: androidx.compose.ui.graphics.vector.ImageVector,
    idleTitle: String,
    idleDescription: String,
    actionLabel: String,
    onAction: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (state) {
            is ImportState.Idle -> {
                OperationStatusIcon(
                    icon = idleIcon,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                )
                Text(
                    text = idleTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = idleDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(actionLabel)
                }
            }

            is ImportState.Importing -> {
                CircularProgressIndicator()
                Text(
                    text = "正在处理，请稍候…",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }

            is ImportState.Success -> {
                OperationStatusIcon(
                    icon = Icons.Filled.CheckCircle,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                )
                Text(
                    text = "操作成功",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "共导入 ${state.count} 条账单记录" +
                        (if (state.skipped > 0) "，跳过 ${state.skipped} 条重复记录" else "") +
                        (if (state.createdAccounts > 0) "，自动创建 ${state.createdAccounts} 个账户" else ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("完成")
                }
            }

            is ImportState.Error -> {
                OperationStatusIcon(
                    icon = Icons.Filled.Error,
                    tint = MaterialTheme.colorScheme.error,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                )
                Text(
                    text = "操作失败",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("重试")
                }
            }
        }
    }
}

@Composable
private fun OperationStatusIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = tint,
        )
    }
}

private fun writeToUri(context: Context, uri: Uri, content: String): Boolean {
    return try {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(content.toByteArray(Charsets.UTF_8))
        }
        true
    } catch (_: Exception) {
        false
    }
}

private fun readFromUri(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.bufferedReader(Charsets.UTF_8).readText()
        }
    } catch (_: Exception) {
        null
    }
}
