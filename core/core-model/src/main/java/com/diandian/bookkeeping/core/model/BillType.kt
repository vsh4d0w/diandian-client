package com.diandian.bookkeeping.core.model

enum class BillType(val value: Int) {
    EXPENSE(0),
    INCOME(1),
    TRANSFER(2);

    companion object {
        fun fromValue(value: Int): BillType =
            entries.first { it.value == value }
    }
}
