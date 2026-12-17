package com.diandian.bookkeeping.feature.settings

import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BillCsvCodecTest {

    private val categories = listOf(
        Category(id = 1, name = "餐饮", icon = "restaurant", type = BillType.EXPENSE, sortOrder = 0, isDefault = true),
        Category(id = 2, name = "工资", icon = "payments", type = BillType.INCOME, sortOrder = 1, isDefault = true),
    )
    private val accounts = listOf(
        Account(id = 1, name = "现金", icon = "cash_account", balance = 0, sortOrder = 0),
        Account(id = 2, name = "银行卡", icon = "account_balance", balance = 0, sortOrder = 1),
    )

    @Test
    fun export_roundTripsAllFieldsAndSpecialCharacters() {
        val bills = listOf(
            Bill(
                id = 1,
                type = BillType.EXPENSE,
                amount = 1850,
                categoryId = 1,
                accountId = 1,
                note = "午饭, \"加辣\"\n第二行",
                excludeFromIncomeExpense = true,
                date = DateUtils.parseDateTime("2026-05-01 12:30")!!,
                createdAt = 0,
                updatedAt = 0,
                entityId = 88,
                mealType = 2,
                partySize = 2,
                city = "成都",
                scene = "堂食",
            ),
            Bill(
                id = 2,
                type = BillType.TRANSFER,
                amount = 50000,
                categoryId = 0,
                accountId = 2,
                targetAccountId = 1,
                date = DateUtils.parseDateTime("2026-05-02 09:00")!!,
                createdAt = 0,
                updatedAt = 0,
            ),
        )

        val csv = BillCsvCodec.exportCsv(bills, categories, accounts)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.startsWith("\uFEFF日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支,消费场景,餐段,人数,城市,实体ID"))

        val rows = BillCsvCodec.decode(csv)
        assertEquals(2, rows.size)

        val first = rows[0]
        assertEquals(DateUtils.parseDateTime("2026-05-01 12:30"), first.date)
        assertEquals(BillType.EXPENSE, first.type)
        assertEquals("餐饮", first.categoryName)
        assertEquals("现金", first.accountName)
        assertNull(first.targetAccountName)
        assertEquals(1850, first.amountCents)
        assertEquals("午饭, \"加辣\"\n第二行", first.note)
        assertEquals(true, first.excludeFromIncomeExpense)
        assertEquals("堂食", first.scene)
        assertEquals(2, first.mealType)
        assertEquals(2, first.partySize)
        assertEquals("成都", first.city)
        assertEquals(88L, first.entityId)

        val second = rows[1]
        assertEquals(BillType.TRANSFER, second.type)
        assertEquals("", second.categoryName)
        assertEquals("银行卡", second.accountName)
        assertEquals("现金", second.targetAccountName)
        assertEquals(50000, second.amountCents)
    }

    @Test
    fun decode_acceptsPreviousEightColumnFormatAndMissingOptionalColumns() {
        val csv = "日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支\n" +
            "2026-05-01 08:00,支出,餐饮,现金,,12.50,\"早餐, 豆浆\",否\n" +
            "2026-05-01 09:00,收入,工资,银行卡,,5000,,是\n" +
            "2026-05-02 10:00,转账,,银行卡,现金,100.00,,否\n"

        val rows = BillCsvCodec.decode(csv)
        assertEquals(3, rows.size)
        assertEquals("早餐, 豆浆", rows[0].note)
        assertNull(rows[0].mealType)
        assertNull(rows[0].entityId)
        assertEquals(true, rows[1].excludeFromIncomeExpense)
        assertEquals(BillType.TRANSFER, rows[2].type)
        assertEquals("现金", rows[2].targetAccountName)
    }

    @Test
    fun decode_matchesColumnsByNameInsteadOfPosition() {
        val csv = "类型,日期,账户,金额(元),分类\n" +
            "支出,2026-05-01 08:00,现金,12.5,餐饮\n"

        val rows = BillCsvCodec.decode(csv)
        assertEquals(1, rows.size)
        assertEquals(1250, rows[0].amountCents)
        assertEquals("餐饮", rows[0].categoryName)
    }

    @Test
    fun decode_handlesQuotedNewlineAndKeepsFollowingLineNumber() {
        val csv = "日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支\n" +
            "2026-05-01 08:00,支出,餐饮,现金,,12.50,\"第一行\n,第二行\",否\n" +
            "2026-05-01 09:00,收入,工资,银行卡,,5000,,否\n"

        val rows = BillCsvCodec.decode(csv)
        assertEquals(2, rows.size)
        assertEquals("第一行\n,第二行", rows[0].note)
        assertEquals(2, rows[0].lineNumber)
        assertEquals(4, rows[1].lineNumber)
    }

    @Test
    fun decode_reportsEveryInvalidDataRowInsteadOfSilentlyDroppingIt() {
        val csv = "日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支\n" +
            "2026-05-01 08:00,支出,餐饮,现金,,12.50,,否\n" +
            "not-a-date,支出,餐饮,现金,,12.50,,否\n" +
            "2026-05-01 09:00,支出,餐饮,现金,,0,,否\n" +
            "2026-05-01 09:00,未知,餐饮,现金,,12.50,,否\n"

        try {
            BillCsvCodec.decode(csv)
            fail("expected BillCsvFormatException")
        } catch (e: BillCsvFormatException) {
            assertEquals(3, e.errors.size)
            assertTrue(e.errors[0].startsWith("第3行："))
            assertTrue(e.errors[1].startsWith("第4行："))
            assertTrue(e.errors[2].startsWith("第5行："))
            assertTrue(e.message!!.contains("3 处错误"))
        }
    }

    @Test
    fun decode_rejectsMissingRequiredHeader() {
        try {
            BillCsvCodec.decode("日期,类型,账户,金额(元)\n2026-05-01 08:00,支出,现金,12.50\n")
            fail("expected BillCsvFormatException")
        } catch (e: BillCsvFormatException) {
            assertTrue(e.message!!.contains("分类"))
        }
    }

    @Test
    fun decode_validatesTransferTargetAccount() {
        val csv = "日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支\n" +
            "2026-05-01 08:00,转账,,现金,现金,12.50,,否\n"

        try {
            BillCsvCodec.decode(csv)
            fail("expected BillCsvFormatException")
        } catch (e: BillCsvFormatException) {
            assertTrue(e.errors.single().contains("不能相同"))
        }
    }
}
