package com.diandian.bookkeeping.feature.asset

import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountBillsSearchTest {

    private fun item(
        id: Long,
        primary: String = "餐饮/早餐",
        note: String? = null,
        labels: List<String> = emptyList(),
    ) = AccountBillListItemUiModel(
        bill = Bill(
            id = id,
            type = BillType.EXPENSE,
            amount = 1000L,
            categoryId = 1L,
            accountId = 1L,
            note = note,
            date = 0L,
            createdAt = 0L,
            updatedAt = 0L,
        ),
        displayType = BillType.EXPENSE,
        categoryIcon = "restaurant",
        primaryText = primary,
        secondaryText = listOfNotNull(note, "2026-12-17 08:00").joinToString(" · "),
        labels = labels,
        semanticsDescription = "$primary，¥10.00",
    )

    private val items = listOf(
        item(id = 1L, note = "小米粥"),
        item(id = 2L, primary = "交通/地铁", note = "上班通勤"),
        item(id = 3L, labels = listOf("出差")),
    )

    @Test
    fun blankKeywordReturnsAllBills() {
        assertEquals(items, filterAccountBillsByKeyword(items, "   "))
    }

    @Test
    fun matchesPrimaryText() {
        assertEquals(listOf(items[1]), filterAccountBillsByKeyword(items, "交通"))
    }

    @Test
    fun matchesNoteWithTrimAndIgnoreCase() {
        assertEquals(listOf(items[0]), filterAccountBillsByKeyword(items, " 小米 "))
        assertEquals(listOf(items[2]), filterAccountBillsByKeyword(items, "出差"))
    }

    @Test
    fun unmatchedKeywordReturnsEmpty() {
        assertEquals(emptyList<AccountBillListItemUiModel>(), filterAccountBillsByKeyword(items, "不存在"))
    }
}
