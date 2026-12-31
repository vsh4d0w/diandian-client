package com.diandian.bookkeeping.feature.bill

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.EntityRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.model.Label
import com.diandian.bookkeeping.core.ui.component.IconMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BillViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val billRepository: BillRepository,
    private val categoryRepository: CategoryRepository,
    private val labelRepository: LabelRepository,
    accountRepository: AccountRepository,
    private val entityRepository: EntityRepository,
) : ViewModel() {

    private val billId: Long = savedStateHandle.get<Long>("billId") ?: -1L
    val isEditMode: Boolean = billId > 0L

    private val presetAccountId: Long = savedStateHandle.get<Long>("presetAccountId") ?: -1L

    private val _billType = MutableStateFlow(BillType.EXPENSE)
    val billType: StateFlow<BillType> = _billType.asStateFlow()

    private val _amountInput = MutableStateFlow("")
    val amountInput: StateFlow<String> = _amountInput.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow(Category.NO_CATEGORY_ID)
    val selectedCategoryId: StateFlow<Long> = _selectedCategoryId.asStateFlow()

    private val _selectedAccountId = MutableStateFlow(-1L)
    val selectedAccountId: StateFlow<Long> = _selectedAccountId.asStateFlow()

    private val _targetAccountId = MutableStateFlow(-1L)
    val targetAccountId: StateFlow<Long> = _targetAccountId.asStateFlow()

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note.asStateFlow()

    private val _excludeFromIncomeExpense = MutableStateFlow(false)
    val excludeFromIncomeExpense: StateFlow<Boolean> = _excludeFromIncomeExpense.asStateFlow()

    private val _selectedEntityId = MutableStateFlow<Long?>(null)
    val selectedEntityId: StateFlow<Long?> = _selectedEntityId.asStateFlow()

    private val _selectedEntityName = MutableStateFlow<String?>(null)
    val selectedEntityName: StateFlow<String?> = _selectedEntityName.asStateFlow()

    private val _mealType = MutableStateFlow<Int?>(null)
    val mealType: StateFlow<Int?> = _mealType.asStateFlow()

    private val _partySize = MutableStateFlow<Int?>(null)
    val partySize: StateFlow<Int?> = _partySize.asStateFlow()

    private val _entitySearchResults = MutableStateFlow<List<Entity>>(emptyList())
    val entitySearchResults: StateFlow<List<Entity>> = _entitySearchResults.asStateFlow()

    private val _isSearchingEntity = MutableStateFlow(false)
    val isSearchingEntity: StateFlow<Boolean> = _isSearchingEntity.asStateFlow()

    private val _saveComplete = MutableStateFlow(false)
    val saveComplete: StateFlow<Boolean> = _saveComplete.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _showAddCategoryDialog = MutableStateFlow(false)
    val showAddCategoryDialog: StateFlow<Boolean> = _showAddCategoryDialog.asStateFlow()

    private val _addCategoryParentId = MutableStateFlow(Category.ROOT_PARENT_ID)
    val addCategoryParentId: StateFlow<Long> = _addCategoryParentId.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>()
    val errorMessage = _errorMessage.asSharedFlow()

    private val _selectedLabelIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedLabelIds: StateFlow<Set<Long>> = _selectedLabelIds.asStateFlow()

    val allLabels: StateFlow<List<Label>> = labelRepository.getAllLabels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<Category>> = _billType
        .flatMapLatest { type -> categoryRepository.getCategoriesByType(type) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val accounts: StateFlow<List<Account>> = accountRepository.getAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        observeAccountSelection()
        if (isEditMode) {
            loadBill()
        }
    }

    private fun observeAccountSelection() {
        viewModelScope.launch {
            combine(accounts, _billType) { accountList, type ->
                accountList to type
            }.collect { (accountList, type) ->
                syncAccountSelection(accountList, type)
            }
        }
    }

    private fun syncAccountSelection(
        accountList: List<Account>,
        type: BillType,
    ) {
        if (accountList.isEmpty()) {
            _selectedAccountId.value = -1L
            _targetAccountId.value = -1L
            return
        }

        val currentSelectedAccountId = _selectedAccountId.value
        val hasSelectedAccount = accountList.any { it.id == currentSelectedAccountId }
        val defaultAccountId = accountList.firstOrNull { it.id == presetAccountId }?.id
            ?: accountList.first().id

        when (type) {
            BillType.EXPENSE, BillType.INCOME -> {
                if (currentSelectedAccountId <= 0L || !hasSelectedAccount) {
                    _selectedAccountId.value = defaultAccountId
                }
            }
            BillType.TRANSFER -> {
                if (currentSelectedAccountId <= 0L || !hasSelectedAccount) {
                    _selectedAccountId.value = defaultAccountId
                }
                val currentTargetId = _targetAccountId.value
                val hasValidTarget = accountList.any { it.id == currentTargetId && it.id != _selectedAccountId.value }
                if (!hasValidTarget && accountList.size >= 2) {
                    _targetAccountId.value = accountList.first { it.id != _selectedAccountId.value }.id
                }
            }
        }

    }

    private fun loadBill() {
        viewModelScope.launch {
            val bill = billRepository.getBillById(billId) ?: return@launch
            _billType.value = bill.type
            _amountInput.value = AmountUtils.toYuanString(bill.amount)
            _selectedCategoryId.value = bill.categoryId
            _selectedAccountId.value = bill.accountId
            _targetAccountId.value = bill.targetAccountId ?: -1L
            _selectedDate.value = bill.date
            _note.value = bill.note ?: ""
            _selectedEntityId.value = bill.entityId
            _mealType.value = bill.mealType
            _partySize.value = bill.partySize
            bill.entityId?.let { entityId ->
                entityRepository.getEntity(entityId).onSuccess { entity ->
                    _selectedEntityName.value = entity.name
                }
            }
            _excludeFromIncomeExpense.value = bill.excludeFromIncomeExpense
            _selectedLabelIds.value = labelRepository.getLabelsForBillOnce(billId)
                .map { it.id }.toSet()
        }
    }

    fun onBillTypeChanged(type: BillType) {
        _billType.value = type
        _selectedCategoryId.value = Category.NO_CATEGORY_ID
        _showAddCategoryDialog.value = false
        _addCategoryParentId.value = Category.ROOT_PARENT_ID
        if (type == BillType.TRANSFER) {
            _excludeFromIncomeExpense.value = false
        }
    }

    fun showAddCategoryDialog(parentId: Long = Category.ROOT_PARENT_ID) {
        _addCategoryParentId.value = parentId
        _showAddCategoryDialog.value = true
    }

    fun dismissAddCategoryDialog() {
        _showAddCategoryDialog.value = false
        _addCategoryParentId.value = Category.ROOT_PARENT_ID
    }

    fun onAmountInput(input: String) {
        input.forEach { appendAmountChar(it.toString()) }
    }

    private fun appendAmountChar(char: String) {
        val current = _amountInput.value
        when (char) {
            "." -> {
                if (!current.contains(".")) {
                    _amountInput.value = if (current.isEmpty()) "0." else "$current."
                }
            }
            else -> {
                if (current.contains(".")) {
                    val decimalPart = current.substringAfter(".")
                    if (decimalPart.length >= 2) return
                } else {
                    val integerPart = current.replace(".", "")
                    if (integerPart.length >= 10) return
                }
                if (current == "0" && char != ".") {
                    _amountInput.value = char
                } else {
                    _amountInput.value = current + char
                }
            }
        }
    }

    fun onAmountBackspace() {
        val current = _amountInput.value
        if (current.isNotEmpty()) {
            _amountInput.value = current.dropLast(1)
        }
    }

    fun onCategorySelected(id: Long) {
        _selectedCategoryId.value = id
    }

    fun addCategory(name: String, icon: String, parentId: Long) {
        viewModelScope.launch {
            val maxSort = categoryRepository.getMaxSortOrder(_billType.value, parentId)
            val category = Category(
                name = resolveCategoryName(name, icon),
                icon = icon,
                type = _billType.value,
                sortOrder = maxSort + 1,
                isDefault = false,
                parentId = parentId,
            )
            val insertedId = categoryRepository.insertCategory(category)
            _selectedCategoryId.value = insertedId
            _showAddCategoryDialog.value = false
            _addCategoryParentId.value = Category.ROOT_PARENT_ID
        }
    }

    fun onAccountSelected(id: Long) {
        _selectedAccountId.value = id
    }

    fun onTargetAccountSelected(id: Long) {
        _targetAccountId.value = id
    }

    fun onDateSelected(date: Long) {
        _selectedDate.value = DateUtils.mergeDate(
            currentTimestamp = _selectedDate.value,
            selectedDateMillis = date,
        )
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        _selectedDate.value = DateUtils.mergeTime(
            currentTimestamp = _selectedDate.value,
            hour = hour,
            minute = minute,
        )
    }

    fun onNoteChanged(note: String) {
        _note.value = note
    }

    fun searchEntities(query: String) {
        if (query.isBlank()) {
            _entitySearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearchingEntity.value = true
            entityRepository.search(query, limit = 20)
                .onSuccess { _entitySearchResults.value = it }
                .onFailure { _entitySearchResults.value = emptyList() }
            _isSearchingEntity.value = false
        }
    }

    fun selectEntity(entity: Entity) {
        _selectedEntityId.value = entity.id
        _selectedEntityName.value = entity.name
        _entitySearchResults.value = emptyList()
    }

    fun clearEntity() {
        _selectedEntityId.value = null
        _selectedEntityName.value = null
        _mealType.value = null
        _partySize.value = null
    }

    fun onMealTypeChanged(value: Int?) {
        _mealType.value = value
    }

    fun onPartySizeChanged(value: Int?) {
        _partySize.value = value
    }

    fun onExcludeFromIncomeExpenseChanged(exclude: Boolean) {
        if (_billType.value != BillType.TRANSFER) {
            _excludeFromIncomeExpense.value = exclude
        }
    }

    fun saveBill() {
        if (_isSaving.value || _saveComplete.value) {
            return
        }

        val amount = AmountUtils.toLong(_amountInput.value)
        if (amount <= 0L) {
            viewModelScope.launch { _errorMessage.emit("请输入有效金额") }
            return
        }
        if (accounts.value.isEmpty()) {
            viewModelScope.launch { _errorMessage.emit("无账户，请新建账户") }
            return
        }
        if (_selectedAccountId.value <= 0L) {
            viewModelScope.launch { _errorMessage.emit("请选择账户") }
            return
        }

        val isTransfer = _billType.value == BillType.TRANSFER
        if (isTransfer && _targetAccountId.value <= 0L) {
            viewModelScope.launch { _errorMessage.emit("请选择转入账户") }
            return
        }
        if (isTransfer && _targetAccountId.value == _selectedAccountId.value) {
            viewModelScope.launch { _errorMessage.emit("转出和转入账户不能相同") }
            return
        }

        _isSaving.value = true
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val targetAccId = if (isTransfer) _targetAccountId.value else null
                val catId = if (isTransfer) 0L else _selectedCategoryId.value
                val excludeFromIncomeExpense = !isTransfer && _excludeFromIncomeExpense.value

                val savedBillId: Long
                if (isEditMode) {
                    val existingBill = billRepository.getBillById(billId) ?: return@launch
                    billRepository.updateBill(
                        existingBill.copy(
                            type = _billType.value,
                            amount = amount,
                            categoryId = catId,
                            accountId = _selectedAccountId.value,
                            targetAccountId = targetAccId,
                            date = _selectedDate.value,
                            note = _note.value.ifBlank { null },
                            excludeFromIncomeExpense = excludeFromIncomeExpense,
                            entityId = _selectedEntityId.value,
                            mealType = _mealType.value,
                            partySize = _partySize.value,
                            updatedAt = now,
                        )
                    )
                    savedBillId = billId
                } else {
                    savedBillId = billRepository.insertBill(
                        Bill(
                            type = _billType.value,
                            amount = amount,
                            categoryId = catId,
                            accountId = _selectedAccountId.value,
                            targetAccountId = targetAccId,
                            date = _selectedDate.value,
                            note = _note.value.ifBlank { null },
                            excludeFromIncomeExpense = excludeFromIncomeExpense,
                            entityId = _selectedEntityId.value,
                            mealType = _mealType.value,
                            partySize = _partySize.value,
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
                labelRepository.setLabelsForBill(savedBillId, _selectedLabelIds.value.toList())
                _saveComplete.value = true
            } catch (e: Exception) {
                _errorMessage.emit("保存失败: ${e.message}")
            } finally {
                if (!_saveComplete.value) {
                    _isSaving.value = false
                }
            }
        }
    }

    private fun resolveCategoryName(name: String, icon: String): String {
        val trimmedName = name.trim()
        return if (trimmedName.isNotBlank()) trimmedName else IconMapper.getIconLabel(icon)
    }

    fun onLabelToggled(id: Long) {
        _selectedLabelIds.value = _selectedLabelIds.value.let { current ->
            if (id in current) current - id else current + id
        }
    }

    fun onNewLabelCreated(name: String) {
        viewModelScope.launch {
            val id = labelRepository.createLabel(name)
            _selectedLabelIds.value = _selectedLabelIds.value + id
        }
    }
}
