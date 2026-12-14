package com.diandian.bookkeeping.feature.insight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.PopulationRepository
import com.diandian.bookkeeping.core.model.PopulationPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class PopulationUiState(
    val city: String = "成都",
    val month: String = SimpleDateFormat("yyyy-MM", Locale.CHINA).format(Date()),
    val mealPeriod: String? = null,
    val priceBand: String? = null,
    val months: List<String> = emptyList(),
    val data: PopulationPreferences? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

/** M4-03：群体偏好看板。 */
@HiltViewModel
class PopulationViewModel @Inject constructor(
    private val repository: PopulationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PopulationUiState())
    val state: StateFlow<PopulationUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getMonths().onSuccess { months ->
                _state.value = _state.value.copy(months = months)
                if (months.isNotEmpty() && _state.value.month !in months) {
                    _state.value = _state.value.copy(month = months.first())
                }
            }
            load()
        }
    }

    fun onCityChanged(city: String) { _state.value = _state.value.copy(city = city) }
    fun onMonthChanged(month: String) { _state.value = _state.value.copy(month = month) }
    fun onMealPeriodChanged(mealPeriod: String?) {
        _state.value = _state.value.copy(mealPeriod = mealPeriod); load()
    }
    fun onPriceBandChanged(priceBand: String?) {
        _state.value = _state.value.copy(priceBand = priceBand); load()
    }
    fun refresh() = load()

    private fun load() {
        val current = _state.value
        if (current.city.isBlank() || current.month.isBlank()) return
        viewModelScope.launch {
            _state.value = current.copy(isLoading = true, error = null)
            repository.getPreferences(current.city.trim(), current.month.trim(), current.mealPeriod, current.priceBand)
                .onSuccess { data -> _state.value = _state.value.copy(data = data, isLoading = false) }
                .onFailure { e -> _state.value = _state.value.copy(isLoading = false, error = e.message ?: "加载失败") }
        }
    }
}
