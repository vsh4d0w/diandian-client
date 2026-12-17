package com.diandian.bookkeeping.feature.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.component.SettingsSwitchRow

@Composable
fun PersonalizationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PersonalizationViewModel = hiltViewModel(),
) {
    val homeAmountHiddenByDefault by viewModel.homeAmountHiddenByDefault.collectAsStateWithLifecycle()
    val assetAmountHiddenByDefault by viewModel.assetAmountHiddenByDefault.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "个性化",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) {
            ResponsiveSectionCard(title = "默认隐藏金额") {
                SettingsSwitchRow(
                    title = "首页默认隐藏金额",
                    subtitle = "进入首页时默认隐藏，可点眼睛图标临时显示。",
                    checked = homeAmountHiddenByDefault,
                    onCheckedChange = viewModel::setHomeAmountHiddenByDefault,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                        )
                    },
                )
                SettingsSwitchRow(
                    title = "资产页默认隐藏金额",
                    subtitle = "进入资产页时默认隐藏。",
                    checked = assetAmountHiddenByDefault,
                    onCheckedChange = viewModel::setAssetAmountHiddenByDefault,
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }
}
