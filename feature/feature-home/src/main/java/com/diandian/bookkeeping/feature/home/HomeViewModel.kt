package com.diandian.bookkeeping.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.displayName
import com.diandian.bookkeeping.core.model.resolveCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    billRepository: BillRepository,
    categoryRepository: CategoryRepository,
    accountRepository: AccountRepository,
    labelRepository: LabelRepository,
    userPreferences: UserPreferences,
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(System.currentTimeMillis())
    private val _isAmountVisible = MutableStateFlow(true)

    val isAmountVisible: StateFlow<Boolean> = _isAmountVisible

    val monthlyExpense: StateFlow<Long> =
        selectedMonth.flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getTotalByTypeAndDateRange(BillType.EXPENSE, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthlyIncome: StateFlow<Long> =
        selectedMonth.flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getTotalByTypeAndDateRange(BillType.INCOME, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val monthLabel: StateFlow<String> =
        selectedMonth.map { month ->
            DateUtils.formatYearMonth(month)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            DateUtils.formatYearMonth(System.currentTimeMillis()),
        )

    val canNavigateNext: StateFlow<Boolean> =
        selectedMonth.map { month ->
            DateUtils.getMonthStart(month) < DateUtils.getMonthStart(System.currentTimeMillis())
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            false,
        )

    val billItems: StateFlow<List<BillItemUiModel>> =
        combine(
            selectedMonth.flatMapLatest { month ->
                val start = DateUtils.getMonthStart(month)
                val end = DateUtils.getMonthEnd(month)
                billRepository.getBillsByDateRange(start, end)
            },
            categoryRepository.getAllCategories(),
            accountRepository.getAllAccounts(),
            labelRepository.getBillLabelNames(),
        ) { bills, categories, accounts, labelMap ->
            val categoryMap = categories.associateBy { it.id }
            val accountMap = accounts.associateBy { it.id }
            bills.map { bill ->
                val category = if (bill.type == BillType.TRANSFER) {
                    null
                } else {
                    resolveCategory(bill.categoryId, bill.type, categoryMap)
                }
                BillItemUiModel(
                    bill = bill,
                    categoryName = when (bill.type) {
                        BillType.TRANSFER -> "转账"
                        else -> category?.displayName(categoryMap) ?: "无类别"
                    },
                    categoryIcon = when (bill.type) {
                        BillType.TRANSFER -> "currency_exchange"
                        else -> category?.icon ?: "block"
                    },
                    accountName = accountMap[bill.accountId]?.name ?: "",
                    labels = labelMap[bill.id] ?: emptyList(),
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            _isAmountVisible.value = !userPreferences.homeAmountHiddenByDefault.first()
        }
    }

    fun onPreviousMonth() {
        selectedMonth.value = DateUtils.getPreviousMonth(selectedMonth.value)
    }

    fun onNextMonth() {
        val nextMonth = DateUtils.getNextMonth(selectedMonth.value)
        if (nextMonth <= DateUtils.getMonthEnd(System.currentTimeMillis())) {
            selectedMonth.value = nextMonth
        }
    }

    fun toggleAmountVisibility() {
        _isAmountVisible.value = !_isAmountVisible.value
    }
}
