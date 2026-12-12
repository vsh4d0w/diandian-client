package com.diandian.bookkeeping.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    fun exportCsv(writeContent: suspend (String) -> Boolean) {
        viewModelScope.launch {
            _exportState.value = ExportState.Exporting
            try {
                val bills = billRepository.getAllBills().first()
                val categories = categoryRepository.getAllCategories().first()
                val accounts = accountRepository.getAllAccounts().first()

                val categoryMap = categories.associateBy { it.id }
                val accountMap = accounts.associateBy { it.id }

                val csv = buildString {
                    appendLine("日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支")
                    bills.forEach { bill ->
                        val date = DateUtils.formatDateTime(bill.date)
                        val type = when (bill.type) {
                            BillType.EXPENSE -> "支出"
                            BillType.INCOME -> "收入"
                            BillType.TRANSFER -> "转账"
                        }
                        val category = categoryMap[bill.categoryId]?.name ?: ""
                        val account = accountMap[bill.accountId]?.name ?: ""
                        val targetAccount = accountMap[bill.targetAccountId]?.name ?: ""
                        val amount = AmountUtils.toYuanString(bill.amount)
                        val note = bill.note ?: ""
                        appendLine(
                            toCsvRow(
                                date,
                                type,
                                category,
                                account,
                                targetAccount,
                                amount,
                                note,
                                if (bill.excludeFromIncomeExpense) "是" else "否",
                            )
                        )
                    }
                }

                val success = writeContent(csv)
                _exportState.value = if (success) {
                    ExportState.Success(bills.size)
                } else {
                    ExportState.Error("写入文件失败")
                }
            } catch (e: Exception) {
                _exportState.value = ExportState.Error(e.message ?: "导出失败")
            }
        }
    }

    fun importCsv(csvContent: String) {
        viewModelScope.launch {
            _importState.value = ImportState.Importing
            try {
                val lines = csvContent.lines().filter { it.isNotBlank() }
                if (lines.size < 2) {
                    _importState.value = ImportState.Error("CSV 文件为空或格式不正确")
                    return@launch
                }

                val header = parseCsvLine(lines.first()).map { it.trim() }
                val hasTargetAccountColumn = "目标账户" in header
                val excludeFromIncomeExpenseIndex = header.indexOf("不计入收支").takeIf { it >= 0 }
                val categories = categoryRepository.getAllCategories().first()
                val accounts = accountRepository.getAllAccounts().first()
                val categoryMap = categories.associateBy { it.name }
                val accountMap = accounts.associateBy { it.name }

                val existingBills = billRepository.getAllBills().first()
                val existingKeys = existingBills.map { bill ->
                    buildBillKey(
                        type = bill.type,
                        date = bill.date,
                        amount = bill.amount,
                        categoryId = bill.categoryId,
                        accountId = bill.accountId,
                        targetAccountId = bill.targetAccountId,
                        excludeFromIncomeExpense = bill.excludeFromIncomeExpense,
                    )
                }.toMutableSet()

                var importedCount = 0
                var skippedCount = 0
                for (i in 1 until lines.size) {
                    val line = lines[i]
                    val fields = parseCsvLine(line)
                    val amountIndex = if (hasTargetAccountColumn) 5 else 4
                    if (fields.size <= amountIndex) continue

                    val type = when (fields[1].trim()) {
                        "支出" -> BillType.EXPENSE
                        "收入" -> BillType.INCOME
                        "转账" -> BillType.TRANSFER
                        else -> continue
                    }
                    val categoryName = fields[2].trim()
                    val accountName = fields[3].trim()
                    val targetAccountName = if (hasTargetAccountColumn) {
                        fields.getOrNull(4)?.trim().orEmpty()
                    } else {
                        ""
                    }
                    val amountStr = fields[amountIndex].trim()
                    if (amountStr.toDoubleOrNull() == null) continue
                    val note = fields.getOrNull(amountIndex + 1)?.trim().takeUnless { it.isNullOrEmpty() }
                    val excludeFromIncomeExpense = if (type == BillType.TRANSFER) {
                        false
                    } else {
                        parseExcludeFromIncomeExpense(
                            excludeFromIncomeExpenseIndex?.let(fields::getOrNull).orEmpty()
                        )
                    }

                    val accountId = accountMap[accountName]?.id ?: continue
                    val targetAccountId = if (type == BillType.TRANSFER) {
                        if (targetAccountName.isBlank()) continue
                        val resolvedTargetAccountId = accountMap[targetAccountName]?.id ?: continue
                        if (resolvedTargetAccountId == accountId) continue
                        resolvedTargetAccountId
                    } else {
                        null
                    }
                    val categoryId = if (type == BillType.TRANSFER) {
                        0L
                    } else {
                        categoryMap[categoryName]?.id ?: continue
                    }
                    val amountCents = java.math.BigDecimal(amountStr).multiply(java.math.BigDecimal(100)).toLong()

                    val dateStr = fields[0].trim()
                    val date = DateUtils.parseDateTime(dateStr) ?: continue
                    val now = System.currentTimeMillis()

                    val key = buildBillKey(
                        type = type,
                        date = date,
                        amount = amountCents,
                        categoryId = categoryId,
                        accountId = accountId,
                        targetAccountId = targetAccountId,
                        excludeFromIncomeExpense = excludeFromIncomeExpense,
                    )
                    if (key in existingKeys) {
                        skippedCount++
                        continue
                    }

                    val bill = Bill(
                        type = type,
                        amount = amountCents,
                        categoryId = categoryId,
                        accountId = accountId,
                        targetAccountId = targetAccountId,
                        note = note,
                        excludeFromIncomeExpense = excludeFromIncomeExpense,
                        date = date,
                        createdAt = now,
                        updatedAt = now,
                    )
                    billRepository.insertBill(bill)
                    existingKeys.add(key)
                    importedCount++
                }

                _importState.value = ImportState.Success(importedCount, skippedCount)
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "导入失败")
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        var index = 0
        while (index < line.length) {
            val char = line[index]
            when {
                char == '"' && inQuotes && index + 1 < line.length && line[index + 1] == '"' -> {
                    current.append('"')
                    index++
                }
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
            index++
        }
        result.add(current.toString())
        return result
    }

    private fun toCsvRow(vararg values: String): String =
        values.joinToString(",") { escapeCsvField(it) }

    private fun escapeCsvField(value: String): String {
        if (value.none { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            return value
        }
        return "\"${value.replace("\"", "\"\"")}\""
    }

    private fun buildBillKey(
        type: BillType,
        date: Long,
        amount: Long,
        categoryId: Long,
        accountId: Long,
        targetAccountId: Long?,
        excludeFromIncomeExpense: Boolean,
    ): String = "${type.value}_${date}_${amount}_${categoryId}_${accountId}_${targetAccountId ?: 0L}_$excludeFromIncomeExpense"

    private fun parseExcludeFromIncomeExpense(value: String): Boolean =
        when (value.trim().lowercase()) {
            "1", "true", "yes", "y", "是" -> true
            else -> false
        }

    fun resetState() {
        _exportState.value = ExportState.Idle
    }

    fun resetImportState() {
        _importState.value = ImportState.Idle
    }
}

sealed interface ExportState {
    data object Idle : ExportState
    data object Exporting : ExportState
    data class Success(val count: Int) : ExportState
    data class Error(val message: String) : ExportState
}

sealed interface ImportState {
    data object Idle : ImportState
    data object Importing : ImportState
    data class Success(val count: Int, val skipped: Int = 0) : ImportState
    data class Error(val message: String) : ImportState
}
