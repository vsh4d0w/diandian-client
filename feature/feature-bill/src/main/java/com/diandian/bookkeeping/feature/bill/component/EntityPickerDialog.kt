package com.diandian.bookkeeping.feature.bill.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.model.MealType

/** M2-03：记账页的实体选择弹窗。 */
@Composable
fun EntityPickerDialog(
    entities: List<Entity>,
    isSearching: Boolean,
    selectedName: String?,
    mealType: Int?,
    partySize: Int?,
    onSearch: (String) -> Unit,
    onSelect: (Entity) -> Unit,
    onMealTypeChanged: (Int?) -> Unit,
    onPartySizeChanged: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("关联商家") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearch(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("搜索商家名称或别名") },
                )
                if (selectedName != null) {
                    Text(
                        text = "已选：$selectedName",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SUPPER).forEach { value ->
                            FilterChip(
                                selected = mealType == value,
                                onClick = { onMealTypeChanged(if (mealType == value) null else value) },
                                label = { Text(MealType.label(value)) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = partySize?.toString() ?: "",
                        onValueChange = { onPartySizeChanged(it.toIntOrNull()) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("用餐人数") },
                    )
                }
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                    items(entities) { entity ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(entity) }
                                .padding(vertical = 10.dp),
                        ) {
                            Text(text = entity.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = listOfNotNull(entity.city, entity.district, entity.category).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (entities.isEmpty() && !isSearching && query.isNotBlank()) {
                        item { Text("未找到匹配商家", modifier = Modifier.padding(vertical = 12.dp)) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("完成") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}
