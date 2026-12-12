package com.diandian.bookkeeping.feature.bill

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.displayName
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BillDetailUiState(
    val bill: Bill? = null,
    val category: Category? = null,
    val categoryDisplayName: String? = null,
    val account: Account? = null,
    val targetAccount: Account? = null,
    val isDeleted: Boolean = false,
)

@HiltViewModel
class BillDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val billRepository: BillRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
) : ViewModel() {

    private val billId: Long = savedStateHandle.get<Long>("billId") ?: -1L

    private val _uiState = MutableStateFlow(BillDetailUiState())
    val uiState: StateFlow<BillDetailUiState> = _uiState.asStateFlow()

    init {
        loadBillDetail()
    }

    private fun loadBillDetail() {
        viewModelScope.launch {
            val bill = billRepository.getBillById(billId) ?: return@launch
            val category = when {
                bill.type == com.diandian.bookkeeping.core.model.BillType.TRANSFER -> null
                bill.categoryId == Category.NO_CATEGORY_ID -> Category.uncategorized(bill.type)
                else -> categoryRepository.getCategoryById(bill.categoryId)
            }
            val parentCategory = category
                ?.takeIf { it.isSecondary }
                ?.let { categoryRepository.getCategoryById(it.parentId) }
            val categoryDisplayName = category?.displayName(
                buildMap<Long, Category> {
                    if (parentCategory != null) put(parentCategory.id, parentCategory)
                }
            )
            val account = accountRepository.getAccountById(bill.accountId)
            val targetAccount = bill.targetAccountId?.let { accountRepository.getAccountById(it) }
            _uiState.value = BillDetailUiState(
                bill = bill,
                category = category,
                categoryDisplayName = categoryDisplayName,
                account = account,
                targetAccount = targetAccount,
            )
        }
    }

    fun deleteBill() {
        viewModelScope.launch {
            val bill = _uiState.value.bill ?: return@launch
            billRepository.deleteBill(bill)
            _uiState.value = _uiState.value.copy(isDeleted = true)
        }
    }
}
