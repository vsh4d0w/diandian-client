package com.diandian.bookkeeping.feature.asset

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.ui.component.IconAvatar
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily
import com.diandian.bookkeeping.core.ui.theme.accountIconColors
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceEnd
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceStart
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appPageSurface

@Composable
fun AssetScreen(
    onAccountClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AssetViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ResponsivePageContainer(
        modifier = modifier.topSafeDrawingPadding(),
        maxContentWidth = 720.dp,
        topPadding = 10.dp,
    ) { metrics ->
        AssetSummaryCard(
            netAsset = uiState.netAsset,
            totalAsset = uiState.totalAsset,
            totalLiability = uiState.totalLiability,
            isAmountVisible = uiState.isAmountVisible,
            compactWidth = metrics.compactWidth,
            onToggleAmountVisibility = viewModel::toggleAmountVisibility,
        )

        FundsAccountCard(
            accounts = uiState.accounts,
            isAmountVisible = uiState.isAmountVisible,
            compactWidth = metrics.compactWidth,
            onAccountClick = onAccountClick,
        )
    }
}

@Composable
private fun AssetSummaryCard(
    netAsset: Long,
    totalAsset: Long,
    totalLiability: Long,
    isAmountVisible: Boolean,
    compactWidth: Boolean,
    onToggleAmountVisibility: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val heroText = colorScheme.onPrimaryContainer
    val heroMutedText = heroText.copy(alpha = 0.72f)
    val cardShape = RoundedCornerShape(if (compactWidth) 24.dp else 28.dp)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        border = BorderStroke(1.dp, appOutlineVariant(lightAlpha = 0.82f, darkAlpha = 0.72f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(appHeroSurfaceStart(), appHeroSurfaceEnd()),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "资产概览",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = heroText,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = onToggleAmountVisibility,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (isAmountVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (isAmountVisible) "隐藏金额" else "显示金额",
                            tint = heroText,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "净资产",
                        style = MaterialTheme.typography.bodyMedium,
                        color = heroMutedText,
                    )
                    Text(
                        text = if (isAmountVisible) AmountUtils.toDisplayString(netAsset) else "****",
                        style = if (compactWidth) {
                            MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoAmountFontFamily)
                        } else {
                            MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoAmountFontFamily)
                        },
                        fontWeight = FontWeight.Bold,
                        color = if (netAsset >= 0) heroText else AppColors.ExpenseNeutral,
                    )
                }

                HorizontalDivider(color = heroText.copy(alpha = 0.14f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SummaryValue(
                        label = "总资产",
                        value = if (isAmountVisible) AmountUtils.toDisplayString(totalAsset) else "****",
                        emphasized = false,
                        compactWidth = compactWidth,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(heroText.copy(alpha = 0.14f)),
                    )
                    SummaryValue(
                        label = "总负债",
                        value = if (isAmountVisible) AmountUtils.toDisplayString(totalLiability) else "****",
                        emphasized = totalLiability > 0,
                        compactWidth = compactWidth,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryValue(
    label: String,
    value: String,
    emphasized: Boolean,
    compactWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    val heroText = MaterialTheme.colorScheme.onPrimaryContainer

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = heroText.copy(alpha = 0.72f),
        )
        Text(
            text = value,
            style = (if (compactWidth) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge).copy(fontFamily = MonoAmountFontFamily),
            fontWeight = FontWeight.SemiBold,
            color = if (emphasized) AppColors.ExpenseNeutral else heroText,
        )
    }
}

@Composable
private fun FundsAccountCard(
    accounts: List<AccountAssetItem>,
    isAmountVisible: Boolean,
    compactWidth: Boolean,
    onAccountClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(if (compactWidth) 24.dp else 28.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "资金账户",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${accounts.size} 个账户",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = cardShape,
            border = BorderStroke(1.dp, appOutlineVariant(lightAlpha = 0.86f, darkAlpha = 0.68f)),
            colors = CardDefaults.cardColors(
                containerColor = appPageSurface(lightAlpha = 0.96f, darkAlpha = 0.9f),
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                if (accounts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "暂无账户",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    accounts.forEachIndexed { index, item ->
                        AccountAssetRow(
                            item = item,
                            isAmountVisible = isAmountVisible,
                            compactWidth = compactWidth,
                            onClick = { onAccountClick(item.account.id) },
                        )
                        if (index != accounts.lastIndex) {
                            HorizontalDivider(
                                color = colorScheme.outlineVariant.copy(alpha = 0.34f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountAssetRow(
    item: AccountAssetItem,
    isAmountVisible: Boolean,
    compactWidth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isPositive = item.computedBalance >= 0
    val iconColors = accountIconColors(item.account.icon)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = if (compactWidth) 8.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAvatar(
            iconName = item.account.icon,
            contentDescription = item.account.name,
            modifier = Modifier.size(if (compactWidth) 40.dp else 44.dp),
            containerColor = iconColors.containerColor,
            contentColor = iconColors.contentColor,
            iconSize = 20.dp,
            preserveOriginalColorsForDrawable = iconColors.preserveOriginalColorsForDrawable,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = item.account.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
            )
            Text(
                text = if (isPositive) "资产" else "负债",
                style = MaterialTheme.typography.labelSmall,
                color = if (isPositive) colorScheme.primary else colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = if (isAmountVisible) AmountUtils.toDisplayString(item.computedBalance) else "****",
            style = (if (compactWidth) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium).copy(fontFamily = MonoAmountFontFamily),
            fontWeight = FontWeight.SemiBold,
            color = if (isPositive) colorScheme.onSurface else AppColors.ExpenseNeutral,
        )

        Spacer(modifier = Modifier.width(6.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "查看账单",
            modifier = Modifier.size(18.dp),
            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.66f),
        )
    }
}
