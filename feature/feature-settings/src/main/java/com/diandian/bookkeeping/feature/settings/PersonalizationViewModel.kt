package com.diandian.bookkeeping.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PersonalizationViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
) : ViewModel() {

    val homeAmountHiddenByDefault: StateFlow<Boolean> =
        userPreferences.homeAmountHiddenByDefault
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val assetAmountHiddenByDefault: StateFlow<Boolean> =
        userPreferences.assetAmountHiddenByDefault
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setHomeAmountHiddenByDefault(hidden: Boolean) {
        viewModelScope.launch {
            userPreferences.setHomeAmountHiddenByDefault(hidden)
        }
    }

    fun setAssetAmountHiddenByDefault(hidden: Boolean) {
        viewModelScope.launch {
            userPreferences.setAssetAmountHiddenByDefault(hidden)
        }
    }
}
