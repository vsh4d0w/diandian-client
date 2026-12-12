package com.diandian.bookkeeping.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily
import com.diandian.bookkeeping.core.ui.theme.billTypeIconColors

@Composable
fun AppBillListRow(
    billType: BillType,
    iconName: String,
    primaryText: String,
    secondaryText: String,
    amount: Long,
    isAmountVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accountName: String = "",
    showExcludeFromIncomeExpenseBadge: Boolean = false,
    labels: List<String> = emptyList(),
    semanticsDescription: String? = null,
) {
    val iconColors = billTypeIconColors(billType)
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (semanticsDescription != null) {
                    Modifier.semantics(mergeDescendants = true) {
                        contentDescription = semanticsDescription
                    }
                } else {
                    Modifier
                },
            )
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconAvatar(
            iconName = iconName,
            contentDescription = null,
            modifier = Modifier.size(46.dp),
            containerColor = iconColors.containerColor,
            contentColor = iconColors.contentColor,
            iconSize = 24.dp,
            textStyle = MaterialTheme.typography.titleMedium,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = primaryText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
            if (showExcludeFromIncomeExpenseBadge || labels.isNotEmpty()) {
                Spacer(modifier = Modifier.height(5.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (showExcludeFromIncomeExpenseBadge) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colorScheme.tertiaryContainer.copy(alpha = 0.7f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "不计收支",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                    labels.forEach { label ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colorScheme.secondaryContainer.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(horizontalAlignment = Alignment.End) {
            if (isAmountVisible) {
                AmountText(
                    amount = amount,
                    type = billType.value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            } else {
                Text(
                    text = "****",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = MonoAmountFontFamily,
                    ),
                    color = iconColors.contentColor,
                )
            }
            if (accountName.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colorScheme.secondaryContainer.copy(alpha = 0.78f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}
