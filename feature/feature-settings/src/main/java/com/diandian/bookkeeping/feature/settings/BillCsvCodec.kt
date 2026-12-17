package com.diandian.bookkeeping.feature.settings

import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.model.Bill
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.model.MealType
import java.math.BigDecimal

/**
 * 账单 CSV v1 的编解码器。
 *
 * 固定表头（UTF-8 导出带 BOM，方便 Excel/WPS 直接打开）：
 * 日期,类型,分类,账户,目标账户,金额(元),备注,不计入收支,消费场景,餐段,人数,城市,实体ID
 *
 * 前五列和金额是必填列；其余列可省略。列按表头名称识别，不依赖列顺序。
 * 字段含逗号、引号或换行时必须按 RFC 4180 用双引号包裹，内部的双引号写成 ""。
 */
object BillCsvCodec {
    val COLUMNS: List<String> = listOf(
        "日期",
        "类型",
        "分类",
        "账户",
        "目标账户",
        "金额(元)",
        "备注",
        "不计入收支",
        "消费场景",
        "餐段",
        "人数",
        "城市",
        "实体ID",
    )

    val HEADER: String = COLUMNS.joinToString(",")

    private val REQUIRED_COLUMNS = listOf("日期", "类型", "分类", "账户", "金额(元)")

    /**
     * 导出全部账单。可选列也会一并导出，保证导出→导入后账单字段不丢。
     */
    fun exportCsv(
        bills: List<Bill>,
        categories: List<Category>,
        accounts: List<Account>,
    ): String {
        val categoryMap = categories.associateBy { it.id }
        val accountMap = accounts.associateBy { it.id }

        return buildString {
            append('\uFEFF')
            append(HEADER)
            append('\n')
            bills.forEach { bill ->
                val fields = listOf(
                    DateUtils.formatDateTime(bill.date),
                    billTypeLabel(bill.type),
                    categoryMap[bill.categoryId]?.name ?: "",
                    accountMap[bill.accountId]?.name ?: "",
                    accountMap[bill.targetAccountId]?.name ?: "",
                    AmountUtils.toYuanString(bill.amount),
                    bill.note ?: "",
                    if (bill.excludeFromIncomeExpense) "是" else "否",
                    bill.scene ?: "",
                    when (bill.mealType) {
                        MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SUPPER ->
                            MealType.label(bill.mealType)
                        else -> ""
                    },
                    bill.partySize?.toString() ?: "",
                    bill.city ?: "",
                    bill.entityId?.toString() ?: "",
                )
                append(fields.joinToString(",") { escapeCsvField(it) })
                append('\n')
            }
        }
    }

    /**
     * 解析并校验整个 CSV。任何一条数据有错时抛 [BillCsvFormatException]，不会静默丢行。
     */
    fun decode(csvContent: String): List<BillCsvImportRow> {
        if (csvContent.isBlank()) {
            throw BillCsvFormatException(listOf("CSV 文件为空"))
        }

        val records = parseRecords(csvContent.removePrefix("\uFEFF"))
            .filter { record -> record.fields.any { it.isNotBlank() } }
        if (records.isEmpty()) {
            throw BillCsvFormatException(listOf("CSV 文件为空"))
        }

        val header = records.first().fields.map { normalizeHeader(it) }
        val duplicates = header.filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
        if (duplicates.isNotEmpty()) {
            throw BillCsvFormatException(listOf("表头存在重复列：${duplicates.joinToString("、")}"))
        }

        val indexByColumn = header.mapIndexedNotNull { index, name ->
            if (name.isBlank()) null else name to index
        }.toMap()
        val missingColumns = REQUIRED_COLUMNS.filter { it !in indexByColumn }
        if (missingColumns.isNotEmpty()) {
            throw BillCsvFormatException(
                listOf("表头缺少必填列：${missingColumns.joinToString("、")}。标准表头：$HEADER")
            )
        }

        if (records.size == 1) {
            throw BillCsvFormatException(listOf("CSV 文件没有数据行"))
        }

        val rows = mutableListOf<BillCsvImportRow>()
        val errors = mutableListOf<String>()
        records.drop(1).forEach { record ->
            try {
                rows += parseRow(record, indexByColumn, header.size)
            } catch (e: RowFormatException) {
                errors += "第${record.lineNumber}行：${e.message}"
            }
        }
        if (errors.isNotEmpty()) {
            throw BillCsvFormatException(errors)
        }
        return rows
    }

    private fun parseRow(
        record: RawRecord,
        indexByColumn: Map<String, Int>,
        headerSize: Int,
    ): BillCsvImportRow {
        if (record.fields.size > headerSize && record.fields.drop(headerSize).any { it.isNotBlank() }) {
            throw RowFormatException("列数不符：表头 $headerSize 列，本行 ${record.fields.size} 列")
        }

        fun value(column: String): String {
            val index = indexByColumn[column] ?: return ""
            return record.fields.getOrNull(index)?.trim().orEmpty()
        }

        val dateText = value("日期")
        if (dateText.isBlank()) throw RowFormatException("日期不能为空")
        val date = DateUtils.parseDateTime(dateText)
            ?: throw RowFormatException("日期格式无效：$dateText（应为 yyyy-MM-dd HH:mm）")

        val typeText = value("类型")
        val type = when (typeText) {
            "支出" -> BillType.EXPENSE
            "收入" -> BillType.INCOME
            "转账" -> BillType.TRANSFER
            else -> throw RowFormatException("类型无效：$typeText（应为 支出/收入/转账）")
        }
        val isTransfer = type == BillType.TRANSFER

        val categoryName = value("分类")
        if (!isTransfer && categoryName.isBlank()) throw RowFormatException("分类不能为空")

        val accountName = value("账户")
        if (accountName.isBlank()) throw RowFormatException("账户不能为空")
        val targetAccountName = value("目标账户")
        if (isTransfer) {
            if (targetAccountName.isBlank()) throw RowFormatException("转账必须填写目标账户")
            if (targetAccountName == accountName) throw RowFormatException("账户与目标账户不能相同")
        }

        val amountText = value("金额(元)")
        if (!Regex("^\\d+(?:\\.\\d{1,2})?$").matches(amountText)) {
            throw RowFormatException("金额(元)必须是最多两位小数的正数：$amountText")
        }
        val amountCents = try {
            BigDecimal(amountText).movePointRight(2).longValueExact()
        } catch (_: Exception) {
            throw RowFormatException("金额(元)超出范围：$amountText")
        }
        if (amountCents <= 0L) throw RowFormatException("金额(元)必须大于 0：$amountText")

        val excludeText = value("不计入收支").lowercase()
        val excludeFromIncomeExpense = if (isTransfer) {
            false
        } else {
            when (excludeText) {
                "", "否", "0", "false", "no", "n" -> false
                "是", "1", "true", "yes", "y" -> true
                else -> throw RowFormatException("不计入收支无效：$excludeText（应为 是/否）")
            }
        }

        val mealText = value("餐段")
        val mealType = when (mealText) {
            "" -> null
            "早餐", "1" -> MealType.BREAKFAST
            "午餐", "2" -> MealType.LUNCH
            "晚餐", "3" -> MealType.DINNER
            "夜宵", "4" -> MealType.SUPPER
            else -> throw RowFormatException("餐段无效：$mealText（应为 早餐/午餐/晚餐/夜宵 或 1-4）")
        }

        val partyText = value("人数")
        val partySize = if (partyText.isEmpty()) {
            null
        } else {
            partyText.toIntOrNull()?.takeIf { it in 1..999 }
                ?: throw RowFormatException("人数无效：$partyText（应为 1-999 的整数）")
        }

        val entityText = value("实体ID")
        val entityId = if (entityText.isEmpty()) {
            null
        } else {
            entityText.toLongOrNull()?.takeIf { it > 0L }
                ?: throw RowFormatException("实体ID无效：$entityText（应为正整数）")
        }

        val note = record.fields.getOrNull(indexByColumn["备注"] ?: -1)?.takeIf { it.isNotEmpty() }
        val scene = value("消费场景").ifEmpty { null }
        val city = value("城市").ifEmpty { null }

        return BillCsvImportRow(
            lineNumber = record.lineNumber,
            date = date,
            type = type,
            categoryName = if (isTransfer) "" else categoryName,
            accountName = accountName,
            targetAccountName = if (isTransfer) targetAccountName else null,
            amountCents = amountCents,
            note = note,
            excludeFromIncomeExpense = excludeFromIncomeExpense,
            scene = scene,
            mealType = mealType,
            partySize = partySize,
            city = city,
            entityId = entityId,
        )
    }

    private fun normalizeHeader(value: String): String =
        value.trim()
            .replace('（', '(')
            .replace('）', ')')
            .let { if (it == "金额") "金额(元)" else it }

    private fun billTypeLabel(type: BillType): String = when (type) {
        BillType.EXPENSE -> "支出"
        BillType.INCOME -> "收入"
        BillType.TRANSFER -> "转账"
    }

    private fun escapeCsvField(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' } ||
            value.firstOrNull()?.isWhitespace() == true ||
            value.lastOrNull()?.isWhitespace() == true
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }

    private data class RawRecord(
        val lineNumber: Int,
        val fields: List<String>,
    )

    private class RowFormatException(message: String) : Exception(message)

    private fun parseRecords(input: String): List<RawRecord> {
        val records = mutableListOf<RawRecord>()
        var index = 0
        var line = 1

        while (index < input.length) {
            val recordLine = line
            val fields = mutableListOf<String>()
            val field = StringBuilder()
            var inQuotes = false
            var recordEnded = false

            while (index < input.length && !recordEnded) {
                val char = input[index]
                if (inQuotes) {
                    when {
                        char == '"' && index + 1 < input.length && input[index + 1] == '"' -> {
                            field.append('"')
                            index += 2
                        }
                        char == '"' -> {
                            inQuotes = false
                            index++
                        }
                        else -> {
                            if (char == '\n') line++
                            field.append(char)
                            index++
                        }
                    }
                } else {
                    when (char) {
                        '"' -> {
                            if (field.isNotEmpty()) {
                                throw BillCsvFormatException(listOf("第${line}行：引号位置不合法"))
                            }
                            inQuotes = true
                            index++
                        }
                        ',' -> {
                            fields.add(field.toString())
                            field.clear()
                            index++
                        }
                        '\r', '\n' -> {
                            if (char == '\r' && index + 1 < input.length && input[index + 1] == '\n') {
                                index++
                            }
                            index++
                            fields.add(field.toString())
                            records.add(RawRecord(recordLine, fields))
                            line++
                            recordEnded = true
                        }
                        else -> {
                            field.append(char)
                            index++
                        }
                    }
                }
            }

            if (!recordEnded) {
                if (inQuotes) {
                    throw BillCsvFormatException(listOf("第${recordLine}行：引号未闭合"))
                }
                fields.add(field.toString())
                records.add(RawRecord(recordLine, fields))
            }
        }
        return records
    }
}

data class BillCsvImportRow(
    val lineNumber: Int,
    val date: Long,
    val type: BillType,
    val categoryName: String,
    val accountName: String,
    val targetAccountName: String?,
    val amountCents: Long,
    val note: String?,
    val excludeFromIncomeExpense: Boolean,
    val scene: String?,
    val mealType: Int?,
    val partySize: Int?,
    val city: String?,
    val entityId: Long?,
)

class BillCsvFormatException(val errors: List<String>) : Exception(
    if (errors.size == 1) {
        errors.first()
    } else {
        "CSV 有 ${errors.size} 处错误：" + errors.take(20).joinToString("；") +
            if (errors.size > 20) "……" else ""
    }
)
