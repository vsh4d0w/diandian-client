package com.diandian.bookkeeping.feature.insight

import org.junit.Assert.assertEquals
import org.junit.Test

class PopulationScreenTextTest {
    @Test
    fun `month label uses chinese year and month`() {
        assertEquals("2026年12月", populationMonthLabel("2026-12"))
        assertEquals("2026年6月", populationMonthLabel("2026-06"))
        assertEquals("2026", populationMonthLabel("2026"))
    }

    @Test
    fun `category name falls back to id label`() {
        assertEquals("餐饮", populationCategoryName(1, mapOf(1L to "餐饮")))
        assertEquals("分类 #99", populationCategoryName(99, mapOf(1L to "餐饮")))
    }
}
