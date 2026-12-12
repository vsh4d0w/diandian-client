package com.diandian.bookkeeping.core.model

enum class SyncAction(val value: Int) {
    INSERT(0),
    UPDATE(1),
    DELETE(2);

    companion object {
        fun fromValue(value: Int): SyncAction =
            entries.first { it.value == value }
    }
}
