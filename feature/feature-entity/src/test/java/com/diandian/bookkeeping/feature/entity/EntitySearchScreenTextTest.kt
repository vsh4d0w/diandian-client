package com.diandian.bookkeeping.feature.entity

import com.diandian.bookkeeping.core.model.Entity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EntitySearchScreenTextTest {
    @Test
    fun `meta line skips blank fields`() {
        val entity = Entity(name = "火锅店", city = "成都", district = "武侯区", category = "火锅")
        assertEquals("成都 · 武侯区 · 火锅", entityMetaLine(entity))
        assertEquals("成都 · 火锅", entityMetaLine(entity.copy(district = "")))
    }

    @Test
    fun `price text formats yuan per person`() {
        assertEquals("人均 ¥128", entityPriceText(12800))
        assertNull(entityPriceText(null))
    }

    @Test
    fun `initial falls back to default character`() {
        assertEquals("火", entityInitial(" 火锅店"))
        assertEquals("店", entityInitial(" "))
    }
}
