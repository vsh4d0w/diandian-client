package com.diandian.bookkeeping.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.diandian.bookkeeping.core.model.BillType

@Immutable
data class IconColorScheme(
    val containerColor: Color,
    val contentColor: Color,
    val preserveOriginalColorsForDrawable: Boolean = false,
)

enum class AccountNature {
    NORMAL,
    CREDIT,
    PAYMENT_PLATFORM,
    INVESTMENT,
    PREPAID,
    DEBT,
}

@Composable
fun billTypeIconColors(type: BillType): IconColorScheme {
    val accentColor = categoryAccentColor(type)
    val surface = androidx.compose.material3.MaterialTheme.colorScheme.surface
    return IconColorScheme(
        containerColor = accentColor.copy(alpha = 0.14f).compositeOver(surface),
        contentColor = accentColor,
    )
}

@Composable
fun categoryAccentColor(type: BillType): Color = when (type) {
    BillType.EXPENSE -> androidx.compose.material3.MaterialTheme.colorScheme.primary
    BillType.INCOME -> AppColors.IncomeGreen
    BillType.TRANSFER -> AppColors.TransferBlue
}

@Composable
fun accountIconColors(iconName: String): IconColorScheme {
    val baseColors = accountIconColors(accountNatureForIcon(iconName))
    return when (iconName) {
        "alipay" -> baseColors.copy(contentColor = Color(0xFF1677FF))
        "wechat" -> baseColors.copy(contentColor = Color(0xFF07C160))
        else -> baseColors
    }
}

@Composable
fun accountIconColors(accountNature: AccountNature): IconColorScheme {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme
    val containerColor = if (colorScheme.background.luminance() < 0.5f) Color.Black else Color.White
    return when (accountNature) {
        AccountNature.NORMAL -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onPrimaryContainer,
        )

        AccountNature.CREDIT -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onTertiaryContainer,
        )

        AccountNature.PAYMENT_PLATFORM -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onSurface,
        )

        AccountNature.INVESTMENT -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onSecondaryContainer,
        )

        AccountNature.PREPAID -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onSurfaceVariant,
        )

        AccountNature.DEBT -> IconColorScheme(
            containerColor = containerColor,
            contentColor = colorScheme.onErrorContainer,
        )
    }
}

fun accountNatureForIcon(iconName: String): AccountNature = when (iconName) {
    "alipay", "wechat", "taobao", "jd" -> AccountNature.PAYMENT_PLATFORM
    "credit_account", "credit_card_alt", "huabei", "text:花", "text:JD" -> AccountNature.CREDIT
    "stock_investment", "fund_investment", "stock", "fund", "invest" -> AccountNature.INVESTMENT
    "bus_card", "campus_card", "shopping_card", "text:V" -> AccountNature.PREPAID
    "text:借", "personal_finance" -> AccountNature.DEBT
    else -> AccountNature.NORMAL
}
