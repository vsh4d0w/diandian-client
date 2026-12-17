package com.diandian.bookkeeping.feature.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
            viewModel.exportCsv { csvContent -> writeToUri(context, uri, csvContent) }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            val csvContent = readFromUri(context, uri)
            if (csvContent != null) viewModel.importCsv(csvContent)
        }
    }

    SecondaryPageScaffold(
        title = "数据导入/导出",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            ResponsiveSectionCard(
                title = "导出账单",
                subtitle = "导出全部账单为 CSV 文件",
            ) {
                ExportStatusContent(
                    state = exportState,
                    onAction = { exportLauncher.launch("diandian_bills.csv") },
                    onReset = viewModel::resetState,
                )
            }

            ResponsiveSectionCard(
                title = "导入账单",
                subtitle = "缺失的账户会自动创建，重复记录会自动跳过",
            ) {
                ImportStatusContent(
                    state = importState,
                    onAction = { importLauncher.launch("text/*") },
                    onReset = viewModel::resetImportState,
                )
            }

            ResponsiveSectionCard(title = "CSV 格式（13 列）") {
                CsvFormatNote()
            }
        }
    }
}

@Composable
private fun ExportStatusContent(
    state: ExportState,
    onAction: () -> Unit,
    onReset: () -> Unit,
) {
    when (state) {
        ExportState.Idle -> {
            Text("选择保存位置后，会导出当前账本中的全部账单记录。")
            Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) { Text("选择保存位置") }
        }
        ExportState.Exporting -> {
            CircularProgressIndicator()
            Text("正在导出，请稍候…")
        }
        is ExportState.Success -> {
            Text("导出成功，共 ${state.count} 条账单记录。")
            Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("完成") }
        }
        is ExportState.Error -> {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("重试") }
        }
    }
}

@Composable
private fun ImportStatusContent(
    state: ImportState,
    onAction: () -> Unit,
    onReset: () -> Unit,
) {
    when (state) {
        ImportState.Idle -> {
            Text("从 CSV 文件读取账单数据，适合旧设备迁移或离线恢复。")
            Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) { Text("选择 CSV 文件") }
        }
        ImportState.Importing -> {
            CircularProgressIndicator()
            Text("正在导入，请稍候…")
        }
        is ImportState.Success -> {
            Text(
                "共导入 ${state.count} 条账单记录" +
                    (if (state.skipped > 0) "，跳过 ${state.skipped} 条重复记录" else "") +
                    (if (state.createdAccounts > 0) "，自动创建 ${state.createdAccounts} 个账户" else ""),
            )
            Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("完成") }
        }
        is ImportState.Error -> {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("重试") }
        }
    }
}

@Composable
private fun CsvFormatNote() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "列顺序：日期、类型、分类、账户、目标账户、金额(元)、备注、不计入收支、消费场景、餐段、人数、城市、实体ID",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "必填：日期、类型、分类、账户、金额(元)；转账必须填写目标账户。",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "日期 yyyy-MM-dd HH:mm；类型 支出/收入/转账；金额最多两位小数；账户按名称匹配，不存在的账户会自动创建。",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "编码 UTF-8（导出带 BOM）；含逗号、引号或换行的内容请用双引号包裹。",
            style = MaterialTheme.typography.bodyMedium,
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
