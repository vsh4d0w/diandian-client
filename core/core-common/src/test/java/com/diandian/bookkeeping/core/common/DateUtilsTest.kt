package com.diandian.bookkeeping.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DateUtilsTest {

    @Test
    fun parseDateTime_parsesExportedDateTimeFormat() {
        val timestamp = DateUtils.parseDateTime("2026-03-25 09:07")

        requireNotNull(timestamp)
        assertEquals("2026-03-25 09:07", DateUtils.formatDateTime(timestamp))
    }

    @Test
    fun parseDateTime_parsesSlashSeparatedImportDateTimeFormat() {
        val timestamp = DateUtils.parseDateTime("2026/3/25 0:00")

        requireNotNull(timestamp)
        assertEquals("2026-03-25 00:00", DateUtils.formatDateTime(timestamp))
    }

    @Test
    fun parseDateTime_parsesSlashSeparatedDateOnlyFormat() {
        val timestamp = DateUtils.parseDateTime("2026/3/25")

        requireNotNull(timestamp)
        assertEquals("2026-03-25 00:00", DateUtils.formatDateTime(timestamp))
    }

    @Test
    fun parseDateTime_returnsNullForUnsupportedFormat() {
        assertNull(DateUtils.parseDateTime("25-03-2026 09:07"))
    }
}
