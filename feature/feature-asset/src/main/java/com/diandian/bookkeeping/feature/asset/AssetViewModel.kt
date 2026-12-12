package com.diandian.bookkeeping.feature.asset

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.model.Account
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountAssetItem(
    val account: Account,
    val computedBalance: Long,
)

data class AssetUiState(
    val totalAsset: Long = 0L,
    val totalLiability: Long = 0L,
    val netAsset: Long = 0L,
    val accounts: List<AccountAssetItem> = emptyList(),
    val isAmountVisible: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AssetViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssetUiState())
    val uiState: StateFlow<AssetUiState> = _uiState

    private val _computedBalances = MutableStateFlow<Map<Long, Long>>(emptyMap())

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isAmountVisible = !userPreferences.assetAmountHiddenByDefault.first()) }
        }

        viewModelScope.launch {
            accountRepository.getAllAccounts().flatMapLatest { accountList ->
                _computedBalances.update { old ->
                    val currentIds = accountList.map { it.id }.toSet()
                    old.filterKeys { it in currentIds }
                }
                if (accountList.isEmpty()) {
                    flowOf(emptyMap<Long, Long>())
                } else {
                    val balanceFlows = accountList.map { account ->
                        accountRepository.getComputedBalance(account.id)
                            .flatMapLatest { balance ->
                                flowOf(account.id to (account.balance + balance))
                            }
                    }
                    combine(balanceFlows) { pairs ->
                        pairs.toMap()
                    }
                }
            }.collect { balances ->
                _computedBalances.value = balances
            }
        }

        viewModelScope.launch {
            combine(
                accountRepository.getAllAccounts(),
                _computedBalances,
            ) { accounts, balances ->
                val accountItems = accounts.map { account ->
                    AccountAssetItem(
                        account = account,
                        computedBalance = balances[account.id] ?: account.balance,
                    )
                }

                val totalAsset = accountItems.filter { it.computedBalance >= 0 }.sumOf { it.computedBalance }
                val totalLiability = accountItems.filter { it.computedBalance < 0 }.sumOf { -it.computedBalance }

                AssetUiState(
                    totalAsset = totalAsset,
                    totalLiability = totalLiability,
                    netAsset = totalAsset - totalLiability,
                    accounts = accountItems,
                    isAmountVisible = _uiState.value.isAmountVisible,
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleAmountVisibility() {
        _uiState.update { it.copy(isAmountVisible = !it.isAmountVisible) }
    }
}
