package com.diandian.bookkeeping.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.settings.ThemePreferences
import com.diandian.bookkeeping.core.model.ColorScheme
import com.diandian.bookkeeping.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeSettingsViewModel @Inject constructor(
    private val themePreferences: ThemePreferences,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> =
        themePreferences.themeMode
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    val colorScheme: StateFlow<ColorScheme> =
        themePreferences.colorScheme
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ColorScheme.OLIVE_GREEN)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(mode)
        }
    }

    fun setColorScheme(scheme: ColorScheme) {
        viewModelScope.launch {
            themePreferences.setColorScheme(scheme)
        }
    }
}
