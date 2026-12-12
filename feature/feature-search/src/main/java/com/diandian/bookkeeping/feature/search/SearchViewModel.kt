package com.diandian.bookkeeping.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.displayName
import com.diandian.bookkeeping.core.model.resolveCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val billRepository: BillRepository,
    categoryRepository: CategoryRepository,
    accountRepository: AccountRepository,
    labelRepository: LabelRepository,
) : ViewModel() {

    private val _keyword = MutableStateFlow("")
    val keyword: StateFlow<String> = _keyword.asStateFlow()

    val searchResults: StateFlow<List<BillItemUiModel>> =
        combine(
            billRepository.getAllBills(),
            categoryRepository.getAllCategories(),
            accountRepository.getAllAccounts(),
            labelRepository.getBillLabelNames(),
            _keyword,
        ) { bills, allCategories, allAccounts, labelMap, kw ->
            val categoryMap = allCategories.associateBy { it.id }
            val accountMap = allAccounts.associateBy { it.id }
            val keyword = kw.trim()

            bills.map { bill ->
                val category = if (bill.type == BillType.TRANSFER) {
                    null
                } else {
                    resolveCategory(bill.categoryId, bill.type, categoryMap)
                }
                val catName = when (bill.type) {
                    BillType.TRANSFER -> "转账"
                    else -> category?.displayName(categoryMap) ?: "无类别"
                }
                val accName = accountMap[bill.accountId]?.name ?: ""
                BillItemUiModel(
                    bill = bill,
                    categoryName = catName,
                    categoryIcon = when (bill.type) {
                        BillType.TRANSFER -> "currency_exchange"
                        else -> category?.icon ?: "block"
                    },
                    accountName = accName,
                    labels = labelMap[bill.id] ?: emptyList(),
                )
            }.let { items ->
                if (keyword.isBlank()) items
                else items.filter { item ->
                    item.bill.note?.contains(keyword, ignoreCase = true) == true ||
                        item.categoryName.contains(keyword, ignoreCase = true) ||
                        item.accountName.contains(keyword, ignoreCase = true)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onKeywordChange(keyword: String) {
        _keyword.value = keyword
    }

    fun clearKeyword() {
        _keyword.value = ""
    }
}
