package com.diandian.bookkeeping.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.CategoryStatistic
import com.diandian.bookkeeping.core.model.CategoryStatisticLevel
import com.diandian.bookkeeping.core.model.DailyAmount
import com.diandian.bookkeeping.core.model.LabelStatistic
import com.diandian.bookkeeping.core.model.MonthlyAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import java.time.Instant
import java.time.ZoneId

enum class StatisticsTab { MONTHLY, ANNUAL }

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val labelRepository: LabelRepository,
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(StatisticsTab.MONTHLY)
    val selectedTab: StateFlow<StatisticsTab> = _selectedTab

    private val _selectedMonth = MutableStateFlow(System.currentTimeMillis())
    private val _selectedType = MutableStateFlow(BillType.EXPENSE)
    private val _selectedYear = MutableStateFlow(System.currentTimeMillis())

    val selectedType: StateFlow<BillType> = _selectedType

    val monthLabel: StateFlow<String> = _selectedMonth
        .map { DateUtils.formatYearMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DateUtils.formatYearMonth(System.currentTimeMillis()))

    val yearLabel: StateFlow<String> = _selectedYear
        .map { DateUtils.formatYear(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DateUtils.formatYear(System.currentTimeMillis()))

    val daysInMonth: StateFlow<Int> = _selectedMonth
        .map { DateUtils.getDaysInMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 31)

    val totalExpense: StateFlow<Long> = _selectedMonth
        .flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getTotalByTypeAndDateRange(BillType.EXPENSE, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalIncome: StateFlow<Long> = _selectedMonth
        .flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getTotalByTypeAndDateRange(BillType.INCOME, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val recentThirtyDayAverage: StateFlow<Long> =
        combine(_selectedMonth, _selectedType) { month, type -> month to type }
            .flatMapLatest { (month, type) ->
                val rangeEnd = minOf(DateUtils.getMonthEnd(month), System.currentTimeMillis())
                val rangeStart = trailingThirtyDayStart(rangeEnd)
                billRepository.getTotalByTypeAndDateRange(type, rangeStart, rangeEnd)
            }
            .map { total -> total / 30L }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val categoryStats: StateFlow<List<CategoryStatistic>> =
        combine(_selectedMonth, _selectedType) { month, type ->
            month to type
        }
            .flatMapLatest { (month, type) ->
                val start = DateUtils.getMonthStart(month)
                val end = DateUtils.getMonthEnd(month)
                billRepository.getCategoryTotals(type, start, end, CategoryStatisticLevel.PRIMARY)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val labelStats: StateFlow<List<LabelStatistic>> =
        combine(_selectedMonth, _selectedType) { month, type -> month to type }
            .flatMapLatest { (month, type) ->
                val start = DateUtils.getMonthStart(month)
                val end = DateUtils.getMonthEnd(month)
                labelRepository.getLabelStatistics(type, start, end)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyTotals: StateFlow<List<DailyAmount>> =
        combine(_selectedMonth, _selectedType) { month, type -> month to type }
            .flatMapLatest { (month, type) ->
                val start = DateUtils.getMonthStart(month)
                val end = DateUtils.getMonthEnd(month)
                billRepository.getDailyTotals(type, start, end)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val annualExpense: StateFlow<Long> = _selectedYear
        .flatMapLatest { year ->
            val start = DateUtils.getYearStart(year)
            val end = DateUtils.getYearEnd(year)
            billRepository.getTotalByTypeAndDateRange(BillType.EXPENSE, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val annualIncome: StateFlow<Long> = _selectedYear
        .flatMapLatest { year ->
            val start = DateUtils.getYearStart(year)
            val end = DateUtils.getYearEnd(year)
            billRepository.getTotalByTypeAndDateRange(BillType.INCOME, start, end)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val monthlyTotals: StateFlow<List<MonthlyAmount>> =
        combine(_selectedYear, _selectedType) { year, type -> year to type }
            .flatMapLatest { (year, type) ->
                val start = DateUtils.getYearStart(year)
                val end = DateUtils.getYearEnd(year)
                billRepository.getMonthlyTotals(type, start, end)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onTabChanged(tab: StatisticsTab) {
        _selectedTab.value = tab
    }

    fun onPreviousMonth() {
        _selectedMonth.value = DateUtils.getPreviousMonth(_selectedMonth.value)
    }

    fun onNextMonth() {
        val nextMonth = DateUtils.getNextMonth(_selectedMonth.value)
        val now = System.currentTimeMillis()
        if (nextMonth <= DateUtils.getMonthEnd(now)) {
            _selectedMonth.value = nextMonth
        }
    }

    fun onTypeChanged(type: BillType) {
        _selectedType.value = type
    }

    fun onPreviousYear() {
        _selectedYear.value = DateUtils.getPreviousYear(_selectedYear.value)
    }

    fun onNextYear() {
        val nextYear = DateUtils.getNextYear(_selectedYear.value)
        val now = System.currentTimeMillis()
        if (nextYear <= DateUtils.getYearEnd(now)) {
            _selectedYear.value = nextYear
        }
    }

    private fun trailingThirtyDayStart(endTimestamp: Long): Long {
        val zone = ZoneId.systemDefault()
        val endDate = Instant.ofEpochMilli(endTimestamp).atZone(zone).toLocalDate()
        return endDate
            .minusDays(29)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
    }
}
