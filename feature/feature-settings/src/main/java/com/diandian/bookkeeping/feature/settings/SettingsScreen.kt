package com.diandian.bookkeeping.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import kotlinx.coroutines.launch

private data class SettingsDestination(
    val icon: ImageVector,
    val title: String,
    val onClick: () -> Unit,
)

/**
 * 设置首页：保留高频入口，使用纯文字分组和紧凑行，不再为每项重复说明卡片。
 */
@Composable
fun SettingsScreen(
    onNavigateToCategory: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToPersonalization: () -> Unit,
    onNavigateToExport: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToEntity: () -> Unit,
    onNavigateToPopulation: () -> Unit,
    onNavigateToUserProfile: () -> Unit,
    onNavigateToLogin: () -> Unit,
    authRepository: AuthRepository,
    modifier: Modifier = Modifier,
) {
    val username by authRepository.currentUsername.collectAsStateWithLifecycle(initialValue = null)
    val avatarUri by authRepository.currentAvatarUri.collectAsStateWithLifecycle(initialValue = null)
    val isLoggedIn by authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()

    val ledgerItems = listOf(
        SettingsDestination(Icons.Filled.Category, "分类管理", onNavigateToCategory),
        SettingsDestination(Icons.Filled.AccountBalance, "账户管理", onNavigateToAccount),
        SettingsDestination(Icons.Filled.ImportExport, "数据导入/导出", onNavigateToExport),
        SettingsDestination(Icons.Filled.CloudSync, "云同步", onNavigateToSync),
    )
    val toolItems = listOf(
        SettingsDestination(Icons.Filled.Search, "搜索账单", onNavigateToSearch),
        SettingsDestination(Icons.Filled.Search, "商家库", onNavigateToEntity),
        SettingsDestination(Icons.Filled.Tune, "群体分析", onNavigateToPopulation),
    )
    val otherItems = listOf(
        SettingsDestination(Icons.Filled.Tune, "个性化", onNavigateToPersonalization),
        SettingsDestination(Icons.Filled.Palette, "主题设置", onNavigateToTheme),
        SettingsDestination(Icons.Filled.Info, "关于", onNavigateToAbout),
    )

    ResponsivePageContainer(
        modifier = modifier.topSafeDrawingPadding(),
        maxContentWidth = 760.dp,
        topPadding = 10.dp,
    ) {
        if (isLoggedIn) {
            AccountSummaryCard(
                username = username,
                avatarUri = avatarUri,
                onClick = onNavigateToUserProfile,
                onLogout = { scope.launch { authRepository.logout() } },
            )
        } else {
            LoginEntryCard(onClick = onNavigateToLogin)
        }

        ResponsiveSectionCard {
            SettingsLinkGroup(title = "账本", items = ledgerItems)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            SettingsLinkGroup(title = "工具", items = toolItems)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            SettingsLinkGroup(title = "外观与其他", items = otherItems)
        }
    }
}

@Composable
private fun SettingsLinkGroup(
    title: String,
    items: List<SettingsDestination>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = item.onClick)
                    .padding(vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (index != items.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(start = 36.dp),
                )
            }
        }
    }
}

@Composable
private fun AccountSummaryCard(
    username: String?,
    avatarUri: String?,
    onClick: () -> Unit,
    onLogout: () -> Unit,
) {
    ResponsiveSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProfileAvatar(
                avatarUri = avatarUri,
                fallbackLabel = username.orEmpty(),
                modifier = Modifier.size(44.dp),
                textStyle = MaterialTheme.typography.titleMedium,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = username ?: "已登录",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "已登录 · 点击查看个人资料",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onLogout) {
                Text("退出")
            }
        }
    }
}

@Composable
private fun LoginEntryCard(
    onClick: () -> Unit,
) {
    ResponsiveSectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "登录 / 注册",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "本地记账可直接使用；登录后开启云同步",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
