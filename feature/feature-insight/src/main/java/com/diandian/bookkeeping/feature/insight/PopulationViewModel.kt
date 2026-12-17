package com.diandian.bookkeeping.feature.insight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.PopulationRepository
import com.diandian.bookkeeping.core.model.PopulationPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    val categoryNames: Map<Long, String> = emptyMap(),
    val data: PopulationPreferences? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

/** M4-03：群体偏好看板。 */
@HiltViewModel
class PopulationViewModel @Inject constructor(
    private val repository: PopulationRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PopulationUiState())
    val state: StateFlow<PopulationUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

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
        viewModelScope.launch {
            runCatching {
                categoryRepository.getAllCategories().first().associate { it.id to it.name }
            }.onSuccess { names ->
                _state.value = _state.value.copy(categoryNames = names)
            }
        }
    }

    fun onCityChanged(city: String) {
        _state.value = _state.value.copy(city = city, data = null, error = null)
    }

    fun onMonthChanged(month: String) {
        _state.value = _state.value.copy(month = month)
        load()
    }

    fun onMealPeriodChanged(mealPeriod: String?) {
        _state.value = _state.value.copy(mealPeriod = mealPeriod)
        load()
    }

    fun onPriceBandChanged(priceBand: String?) {
        _state.value = _state.value.copy(priceBand = priceBand)
        load()
    }

    fun refresh() = load()

    private fun load() {
        val current = _state.value
        val city = current.city.trim()
        val month = current.month.trim()
        if (city.isBlank() || month.isBlank()) {
            _state.value = current.copy(error = "请填写城市和月份")
            return
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getPreferences(city, month, current.mealPeriod, current.priceBand, limit = 8)
                .onSuccess { data ->
                    if (_state.value.city.trim() == city && _state.value.month == month) {
                        _state.value = _state.value.copy(data = data, isLoading = false)
                    }
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(isLoading = false, error = error.message ?: "加载失败")
                }
        }
    }
}
