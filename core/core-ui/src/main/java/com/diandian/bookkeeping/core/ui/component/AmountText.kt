package com.diandian.bookkeeping.core.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily

/**
 * Displays a monetary amount formatted in yuan with color based on transaction type.
 *
 * @param amount The amount in fen (cents). e.g., 12345 = ¥123.45
 * @param type Transaction type: 0 = expense, 1 = income, 2 = transfer
 * @param modifier Modifier for the Text composable
 * @param style TextStyle for the Text composable
 */
@Composable
fun AmountText(
    amount: Long,
    type: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    val color = when (type) {
        0 -> AppColors.ExpenseNeutral
        1 -> AppColors.IncomeGreen
        2 -> AppColors.TransferBlue
        else -> MaterialTheme.colorScheme.onSurface
    }

    val prefix = when (type) {
        0 -> "-¥"
        1 -> "+¥"
        else -> "¥"
    }

    val formatted = String.format("%.2f", amount / 100.0)

    Text(
        text = "$prefix$formatted",
        color = color,
        style = style.copy(fontFamily = MonoAmountFontFamily),
        modifier = modifier,
    )
}
