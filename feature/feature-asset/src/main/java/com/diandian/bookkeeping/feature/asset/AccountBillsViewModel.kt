package com.diandian.bookkeeping.feature.asset

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.displayName
import com.diandian.bookkeeping.core.model.resolveCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AccountBillsUiState(
    val account: Account? = null,
    val bills: List<AccountBillListItemUiModel> = emptyList(),
    val totalCount: Int = 0,
    val keyword: String = "",
)

data class AccountBillListItemUiModel(
    val bill: Bill,
    val displayType: BillType,
    val categoryIcon: String,
    val primaryText: String,
    val secondaryText: String,
    val accountBadgeText: String = "",
    val labels: List<String> = emptyList(),
    val semanticsDescription: String,
)

@HiltViewModel
class AccountBillsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    billRepository: BillRepository,
    categoryRepository: CategoryRepository,
    accountRepository: AccountRepository,
    labelRepository: LabelRepository,
) : ViewModel() {

    private val accountId: Long = savedStateHandle.get<Long>("accountId") ?: -1L
    private val _searchKeyword = MutableStateFlow("")

    val uiState: StateFlow<AccountBillsUiState> =
        combine(
            accountRepository.getAllAccounts(),
            billRepository.getAllBills(),
            categoryRepository.getAllCategories(),
            labelRepository.getBillLabelNames(),
            _searchKeyword,
        ) { accounts, bills, categories, labelMap, keyword ->
            val account = accounts.find { it.id == accountId }
            val accountMap = accounts.associateBy { it.id }
            val categoryMap = categories.associateBy { it.id }
            val relatedBills = bills
                .filter { bill -> bill.accountId == accountId || bill.targetAccountId == accountId }
                .map { bill ->
                    bill.toAccountBillListItem(
                        viewingAccountId = accountId,
                        accountMap = accountMap,
                        categoryMap = categoryMap,
                        labels = labelMap[bill.id] ?: emptyList(),
                    )
                }

            val filteredBills = filterAccountBillsByKeyword(relatedBills, keyword)

            AccountBillsUiState(
                account = account,
                bills = filteredBills,
                totalCount = relatedBills.size,
                keyword = keyword,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountBillsUiState())

    fun onSearchKeywordChange(value: String) {
        _searchKeyword.value = value
    }

    fun clearSearchKeyword() {
        _searchKeyword.value = ""
    }
}

internal fun filterAccountBillsByKeyword(
    items: List<AccountBillListItemUiModel>,
    keyword: String,
): List<AccountBillListItemUiModel> {
    val query = keyword.trim()
    if (query.isEmpty()) return items

    return items.filter { item ->
        item.primaryText.contains(query, ignoreCase = true) ||
            item.secondaryText.contains(query, ignoreCase = true) ||
            item.accountBadgeText.contains(query, ignoreCase = true) ||
            item.labels.any { it.contains(query, ignoreCase = true) } ||
            item.bill.note?.contains(query, ignoreCase = true) == true
    }
}

private fun Bill.toAccountBillListItem(
    viewingAccountId: Long,
    accountMap: Map<Long, Account>,
    categoryMap: Map<Long, Category>,
    labels: List<String>,
): AccountBillListItemUiModel {
    val isTransferOut = type == BillType.TRANSFER && accountId == viewingAccountId
    val isTransferIn = type == BillType.TRANSFER && targetAccountId == viewingAccountId
    val counterpartName = when {
        isTransferOut -> targetAccountId?.let(accountMap::get)?.name
        isTransferIn -> accountMap[accountId]?.name
        else -> null
    }
    val transferHint = when {
        isTransferOut -> counterpartName?.let { "转出到 $it" } ?: "转出"
        isTransferIn -> counterpartName?.let { "从 $it 转入" } ?: "转入"
        else -> null
    }
    val category = when (type) {
        BillType.TRANSFER -> null
        else -> resolveCategory(categoryId, type, categoryMap)
    }
    val primaryText = when {
        isTransferOut -> "转出"
        isTransferIn -> "转入"
        type == BillType.TRANSFER -> "转账"
        else -> category?.displayName(categoryMap) ?: "无类别"
    }
    val displayType = when {
        isTransferOut -> BillType.EXPENSE
        isTransferIn -> BillType.INCOME
        else -> type
    }
    val timeText = DateUtils.formatDateTime(date)
    val secondaryText = buildList {
        note?.takeIf { it.isNotBlank() }?.let(::add)
        transferHint?.let(::add)
        add(timeText)
    }.joinToString(separator = " · ")
    val descriptionPrefix = transferHint ?: primaryText
    val notePart = note?.takeIf { it.isNotBlank() }?.let { "，备注 $it" }.orEmpty()
    val excludePart = if (excludeFromIncomeExpense) "，不计入收支" else ""

    return AccountBillListItemUiModel(
        bill = this,
        displayType = displayType,
        categoryIcon = if (type == BillType.TRANSFER) "currency_exchange" else category?.icon ?: "block",
        primaryText = primaryText,
        secondaryText = secondaryText,
        accountBadgeText = counterpartName.orEmpty(),
        labels = labels,
        semanticsDescription = "$descriptionPrefix，${AmountUtils.toDisplayString(amount)}，$timeText$notePart$excludePart",
    )
}
