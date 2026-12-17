package com.diandian.bookkeeping.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val IMPORTED_ACCOUNT_ICON = "account_balance_wallet"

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
                val csv = BillCsvCodec.exportCsv(bills, categories, accounts)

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
                // 先完整解析并校验；任何一条有错就整体拒绝，绝不静默丢行或留下半截数据。
                val rows = BillCsvCodec.decode(csvContent)
                val categories = categoryRepository.getAllCategories().first()
                val accounts = accountRepository.getAllAccounts().first()
                val accountMap = accounts.associateBy { it.name.trim() }.toMutableMap()

                val categoryIds = LongArray(rows.size) { -1L }
                val issues = mutableListOf<String>()
                rows.forEachIndexed { index, row ->
                    if (row.type != BillType.TRANSFER) {
                        val category = categories.firstOrNull {
                            it.name == row.categoryName && it.type == row.type
                        }
                        if (category == null) {
                            issues += "第${row.lineNumber}行：找不到${billTypeName(row.type)}分类「${row.categoryName}」"
                        } else {
                            categoryIds[index] = category.id
                        }
                    }
                }
                if (issues.isNotEmpty()) {
                    _importState.value = ImportState.Error(issues.joinToString("\n"))
                    return@launch
                }

                var nextSortOrder = accountRepository.getMaxSortOrder() + 1
                var createdAccounts = 0
                suspend fun resolveAccountId(name: String): Long {
                    accountMap[name]?.let { return it.id }
                    val account = Account(
                        name = name,
                        icon = IMPORTED_ACCOUNT_ICON,
                        balance = 0L,
                        sortOrder = nextSortOrder,
                    )
                    val id = accountRepository.insertAccount(account)
                    accountMap[name] = account.copy(id = id)
                    nextSortOrder++
                    createdAccounts++
                    return id
                }

                val existingBills = billRepository.getAllBills().first()
                val existingKeys = existingBills.map { bill ->
                    BillDedupeKey(
                        type = bill.type,
                        date = bill.date,
                        amount = bill.amount,
                        categoryId = bill.categoryId,
                        accountId = bill.accountId,
                        targetAccountId = bill.targetAccountId,
                        note = bill.note,
                        excludeFromIncomeExpense = bill.excludeFromIncomeExpense,
                        scene = bill.scene,
                        mealType = bill.mealType,
                        partySize = bill.partySize,
                        city = bill.city,
                        entityId = bill.entityId,
                    )
                }.toMutableSet()

                var importedCount = 0
                var skippedCount = 0
                rows.forEachIndexed { index, row ->
                    val accountId = resolveAccountId(row.accountName)
                    val targetAccountId = row.targetAccountName?.let { resolveAccountId(it) }
                    val categoryId = categoryIds[index]
                    val key = BillDedupeKey(
                        type = row.type,
                        date = row.date,
                        amount = row.amountCents,
                        categoryId = categoryId,
                        accountId = accountId,
                        targetAccountId = targetAccountId,
                        note = row.note,
                        excludeFromIncomeExpense = row.excludeFromIncomeExpense,
                        scene = row.scene,
                        mealType = row.mealType,
                        partySize = row.partySize,
                        city = row.city,
                        entityId = row.entityId,
                    )
                    if (key in existingKeys) {
                        skippedCount++
                    } else {
                        val now = System.currentTimeMillis()
                        billRepository.insertBill(
                            Bill(
                                type = row.type,
                                amount = row.amountCents,
                                categoryId = categoryId,
                                accountId = accountId,
                                targetAccountId = targetAccountId,
                                note = row.note,
                                excludeFromIncomeExpense = row.excludeFromIncomeExpense,
                                date = row.date,
                                createdAt = now,
                                updatedAt = now,
                                entityId = row.entityId,
                                mealType = row.mealType,
                                partySize = row.partySize,
                                city = row.city,
                                scene = row.scene,
                            )
                        )
                        existingKeys.add(key)
                        importedCount++
                    }
                }

                _importState.value = ImportState.Success(importedCount, skippedCount, createdAccounts)
            } catch (e: Exception) {
                _importState.value = ImportState.Error(e.message ?: "导入失败")
            }
        }
    }

    private fun billTypeName(type: BillType): String = when (type) {
        BillType.EXPENSE -> "支出"
        BillType.INCOME -> "收入"
        BillType.TRANSFER -> "转账"
    }

    private data class BillDedupeKey(
        val type: BillType,
        val date: Long,
        val amount: Long,
        val categoryId: Long,
        val accountId: Long,
        val targetAccountId: Long?,
        val note: String?,
        val excludeFromIncomeExpense: Boolean,
        val scene: String?,
        val mealType: Int?,
        val partySize: Int?,
        val city: String?,
        val entityId: Long?,
    )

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
    data class Success(val count: Int, val skipped: Int = 0, val createdAccounts: Int = 0) : ImportState
    data class Error(val message: String) : ImportState
}
