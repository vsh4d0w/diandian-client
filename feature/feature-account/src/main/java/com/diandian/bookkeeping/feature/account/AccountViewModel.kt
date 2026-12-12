package com.diandian.bookkeeping.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.model.Account
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountWithBalance(
    val account: Account,
    val computedBalance: Long,
)

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val billRepository: BillRepository,
) : ViewModel() {

    val accounts: StateFlow<List<Account>> = accountRepository.getAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accountsWithBalance: StateFlow<List<AccountWithBalance>> =
        accountRepository.getAllAccounts()
            .combine(MutableStateFlow(Unit)) { accs, _ -> accs }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
            .let { accountsFlow ->
                combine(accountsFlow, MutableStateFlow(0)) { accs, _ ->
                    accs.map { account ->
                        AccountWithBalance(
                            account = account,
                            computedBalance = account.balance,
                        )
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
            }

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog

    private val _showEditDialog = MutableStateFlow(false)
    val showEditDialog: StateFlow<Boolean> = _showEditDialog

    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog

    private val _editingAccount = MutableStateFlow<Account?>(null)
    val editingAccount: StateFlow<Account?> = _editingAccount

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError

    private val _computedBalances = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val computedBalances: StateFlow<Map<Long, Long>> = _computedBalances

    init {
        viewModelScope.launch {
            accountRepository.getAllAccounts().collect { accountList ->
                accountList.forEach { account ->
                    launch {
                        accountRepository.getComputedBalance(account.id).collect { balance ->
                            _computedBalances.value = _computedBalances.value + (account.id to (account.balance + balance))
                        }
                    }
                }
            }
        }
    }

    fun onShowAddDialog() {
        _showAddDialog.value = true
    }

    fun onDismissAddDialog() {
        _showAddDialog.value = false
    }

    fun onShowEditDialog(account: Account) {
        _editingAccount.value = account
        _showEditDialog.value = true
    }

    fun onDismissEditDialog() {
        _showEditDialog.value = false
        _editingAccount.value = null
    }

    fun onShowDeleteDialog(account: Account) {
        _editingAccount.value = account
        _deleteError.value = null
        _showDeleteDialog.value = true
    }

    fun onDismissDeleteDialog() {
        _showDeleteDialog.value = false
        _editingAccount.value = null
        _deleteError.value = null
    }

    fun addAccount(name: String, icon: String, balance: Long) {
        viewModelScope.launch {
            val maxSort = accountRepository.getMaxSortOrder()
            val account = Account(
                name = name,
                icon = icon,
                balance = balance,
                sortOrder = maxSort + 1,
            )
            accountRepository.insertAccount(account)
            _showAddDialog.value = false
        }
    }

    fun updateAccount(name: String, icon: String, balance: Long) {
        viewModelScope.launch {
            val account = _editingAccount.value ?: return@launch
            accountRepository.updateAccount(account.copy(name = name, icon = icon, balance = balance))
            _showEditDialog.value = false
            _editingAccount.value = null
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val account = _editingAccount.value ?: return@launch
            val count = billRepository.countBillsByAccountId(account.id)
            if (count > 0) {
                _deleteError.value = "该账户下有 $count 条账单，无法删除"
            } else {
                accountRepository.deleteAccount(account)
                _showDeleteDialog.value = false
                _editingAccount.value = null
            }
        }
    }
}
