package com.diandian.bookkeeping.feature.home.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.data.repository.AccountRepository
import com.diandian.bookkeeping.core.data.repository.BillRepository
import com.diandian.bookkeeping.core.data.repository.CategoryRepository
import com.diandian.bookkeeping.core.data.repository.LabelRepository
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.DailyAmount
import com.diandian.bookkeeping.core.model.displayName
import com.diandian.bookkeeping.core.model.resolveCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val billRepository: BillRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val labelRepository: LabelRepository,
) : ViewModel() {

    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.now(zone)

    val selectedMonth = MutableStateFlow(System.currentTimeMillis())
    val selectedDay = MutableStateFlow(today.dayOfMonth)

    val monthLabel: StateFlow<String> = selectedMonth
        .map { DateUtils.formatYearMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DateUtils.formatYearMonth(System.currentTimeMillis()))

    val daysInMonth: StateFlow<Int> = selectedMonth
        .map { DateUtils.getDaysInMonth(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), today.lengthOfMonth())

    val firstDayOfWeekOffset: StateFlow<Int> = selectedMonth
        .map { timestamp ->
            val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
            val firstDay = localDate.withDayOfMonth(1)
            (firstDay.dayOfWeek.value - 1) // Monday=0 .. Sunday=6
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val todayDay: StateFlow<Int> = selectedMonth
        .map { timestamp ->
            val monthDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
            if (monthDate.year == today.year && monthDate.monthValue == today.monthValue) today.dayOfMonth else -1
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), today.dayOfMonth)

    val dailyExpenseTotals: StateFlow<Map<Int, Long>> = selectedMonth
        .flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getDailyTotals(BillType.EXPENSE, start, end)
        }
        .map { list -> list.associate { it.dayOfMonth to it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val dailyIncomeTotals: StateFlow<Map<Int, Long>> = selectedMonth
        .flatMapLatest { month ->
            val start = DateUtils.getMonthStart(month)
            val end = DateUtils.getMonthEnd(month)
            billRepository.getDailyTotals(BillType.INCOME, start, end)
        }
        .map { list -> list.associate { it.dayOfMonth to it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val selectedDayBills: StateFlow<List<BillItemUiModel>> =
        combine(selectedMonth, selectedDay) { month, day -> month to day }
            .flatMapLatest { (month, day) ->
                val monthDate = Instant.ofEpochMilli(month).atZone(zone).toLocalDate()
                val clampedDay = day.coerceIn(1, monthDate.lengthOfMonth())
                val targetDate = monthDate.withDayOfMonth(clampedDay)
                val dayStart = targetDate.atStartOfDay(zone).toInstant().toEpochMilli()
                val dayEnd = targetDate.atTime(23, 59, 59, 999_999_999).atZone(zone).toInstant().toEpochMilli()
                combine(
                    billRepository.getBillsByDateRange(dayStart, dayEnd),
                    categoryRepository.getAllCategories(),
                    accountRepository.getAllAccounts(),
                    labelRepository.getBillLabelNames(),
                ) { bills, categories, accounts, labelMap ->
                    val categoryMap = categories.associateBy { it.id }
                    val accountMap = accounts.associateBy { it.id }
                    bills.map { bill ->
                        val category = if (bill.type == BillType.TRANSFER) null
                        else resolveCategory(bill.categoryId, bill.type, categoryMap)
                        BillItemUiModel(
                            bill = bill,
                            categoryName = when (bill.type) {
                                BillType.TRANSFER -> "转账"
                                else -> category?.displayName(categoryMap) ?: "无类别"
                            },
                            categoryIcon = when (bill.type) {
                                BillType.TRANSFER -> "currency_exchange"
                                else -> category?.icon ?: "block"
                            },
                            accountName = accountMap[bill.accountId]?.name ?: "",
                            labels = labelMap[bill.id] ?: emptyList(),
                        )
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onPreviousMonth() {
        selectedMonth.value = DateUtils.getPreviousMonth(selectedMonth.value)
        selectedDay.value = 1
    }

    fun onNextMonth() {
        val nextMonth = DateUtils.getNextMonth(selectedMonth.value)
        if (nextMonth <= DateUtils.getMonthEnd(System.currentTimeMillis())) {
            selectedMonth.value = nextMonth
            selectedDay.value = 1
        }
    }

    fun onDaySelected(day: Int) {
        selectedDay.value = day
    }

    fun goToToday() {
        val now = System.currentTimeMillis()
        selectedMonth.value = now
        selectedDay.value = LocalDate.now(zone).dayOfMonth
    }
}
