package com.diandian.bookkeeping.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SettingsActionRow
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import com.diandian.bookkeeping.core.ui.theme.BrandTitleStyle
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import kotlinx.coroutines.launch

private data class SettingsDestination(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit,
)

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

    val managementItems = listOf(
        SettingsDestination(
            icon = Icons.Filled.Search,
            title = "商家库",
            subtitle = "搜索商家、查看评价",
            onClick = onNavigateToEntity,
        ),
        SettingsDestination(
            icon = Icons.Filled.Tune,
            title = "群体分析",
            subtitle = "城市餐饮偏好与价格带洞察",
            onClick = onNavigateToPopulation,
        ),
        SettingsDestination(
            icon = Icons.Filled.Search,
            title = "搜索账单",
            subtitle = "快速查找历史账单",
            onClick = onNavigateToSearch,
        ),
        SettingsDestination(
            icon = Icons.Filled.Category,
            title = "分类管理",
            subtitle = "管理收支分类",
            onClick = onNavigateToCategory,
        ),
        SettingsDestination(
            icon = Icons.Filled.AccountBalance,
            title = "账户管理",
            subtitle = "管理各类账户",
            onClick = onNavigateToAccount,
        ),
        SettingsDestination(
            icon = Icons.Filled.CloudSync,
            title = "云同步",
            subtitle = "数据云端同步",
            onClick = onNavigateToSync,
        ),
    )

    val preferenceItems = listOf(
        SettingsDestination(
            icon = Icons.Filled.Tune,
            title = "个性化",
            subtitle = "金额显隐等偏好",
            onClick = onNavigateToPersonalization,
        ),
        SettingsDestination(
            icon = Icons.Filled.Palette,
            title = "主题设置",
            subtitle = "明暗模式与配色",
            onClick = onNavigateToTheme,
        ),
        SettingsDestination(
            icon = Icons.Filled.ImportExport,
            title = "数据导入/导出",
            subtitle = "CSV 备份与恢复",
            onClick = onNavigateToExport,
        ),
        SettingsDestination(
            icon = Icons.Filled.Info,
            title = "关于",
            subtitle = "版本与产品信息",
            onClick = onNavigateToAbout,
        ),
    )

    ResponsivePageContainer(
        modifier = modifier.topSafeDrawingPadding(),
        maxContentWidth = 760.dp,
        topPadding = 10.dp,
    ) {
        if (isLoggedIn) {
            SettingsProfileCard(
                username = username,
                avatarUri = avatarUri,
                onClick = onNavigateToUserProfile,
                onLogout = { scope.launch { authRepository.logout() } },
            )
        } else {
            LocalAccountCard(onClick = onNavigateToLogin)
        }

        ResponsiveSectionCard(
            title = "账本工具",
        ) {
            SettingsActionList(items = managementItems)
        }

        ResponsiveSectionCard(
            title = "个性与数据",
        ) {
            SettingsActionList(items = preferenceItems)
        }
    }
}

@Composable
private fun LocalAccountCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ResponsiveSectionCard(
        title = "账号",
        subtitle = "本地记账模式无需注册登录",
        modifier = modifier,
    ) {
        Text(
            text = "如需登录账号或使用云同步，请前往登录 / 注册；服务器地址可在云同步页面填写。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onClick) {
            Text("登录 / 注册")
        }
    }
}

@Composable
private fun SettingsProfileCard(
    username: String?,
    avatarUri: String?,
    onClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val profileCardColor = colorScheme.primaryContainer

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = buildProfileCardDescription(username = username)
            }
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, appOutlineVariant(lightAlpha = 0.86f, darkAlpha = 0.86f)),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(profileCardColor),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "点点记账",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.84f),
                        )
                        Text(
                            text = "个人中心",
                            style = BrandTitleStyle,
                            color = colorScheme.onPrimaryContainer,
                        )
                    }
                    OutlinedButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("退出")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileAvatar(
                        avatarUri = avatarUri,
                        fallbackLabel = username.orEmpty(),
                        modifier = Modifier.size(56.dp),
                        containerColor = colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                        contentColor = colorScheme.onPrimaryContainer,
                        textStyle = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = username?.takeIf { it.isNotBlank() } ?: "未命名用户",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colorScheme.surface,
                        ) {
                            Text(
                                text = "已登录",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsActionList(
    items: List<SettingsDestination>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { item ->
            SettingsActionRow(
                title = item.title,
                subtitle = item.subtitle,
                onClick = item.onClick,
                leadingContent = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

private fun buildProfileCardDescription(
    username: String?,
): String {
    val name = username?.takeIf { it.isNotBlank() } ?: "未命名用户"
    return "$name，打开个人资料"
}
