package com.diandian.bookkeeping.feature.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.network.config.ServerConfig
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard

@Composable
internal fun ServerConfigCard(
    config: ServerConfig?,
    isLoggedIn: Boolean,
    onSave: (String, String) -> String?,
    onClear: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var host by remember(config?.host) { mutableStateOf(config?.host.orEmpty()) }
    var port by remember(config?.port) { mutableStateOf(config?.port?.toString().orEmpty()) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    ResponsiveSectionCard(
        title = "服务器设置",
        subtitle = "在云同步页面手动填写服务器 IP 和端口",
        modifier = modifier,
    ) {
        Text(
            text = if (isLoggedIn) {
                "当前已登录，云同步将连接下面填写的服务器。"
            } else {
                "当前为本地记账模式，无需注册登录即可记账。如需登录账号或云同步，请填写服务器地址。"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text("服务器 IP / 主机名") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = port,
                onValueChange = { port = it },
                label = { Text("端口") },
                singleLine = true,
                modifier = Modifier.width(110.dp),
            )
        }

        Text(
            text = "当前服务器：${config?.address ?: "未配置"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    val error = onSave(host, port)
                    message = error ?: "服务器配置已保存"
                    isError = error != null
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("保存服务器配置")
            }
            if (config != null) {
                OutlinedButton(
                    onClick = {
                        onClear()
                        message = "服务器配置已清除"
                        isError = false
                    },
                ) {
                    Text("清除")
                }
            }
        }

        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }

        if (!isLoggedIn) {
            TextButton(onClick = onNavigateToLogin) {
                Text("已有账号？前往登录 / 注册")
            }
        }
    }
}

@Composable
internal fun LocalModeNotice(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "本地记账模式",
        subtitle = "不用注册登录，数据只保存在本机",
        modifier = modifier,
    ) {
        Text(
            text = "登录账号并配置服务器后，才可以使用云同步等服务器功能。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onNavigateToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("登录 / 注册")
        }
    }
}
