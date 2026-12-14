package com.diandian.bookkeeping.core.model

/** M4-03：群体分析（只含聚合值）。 */
data class PopulationCategoryStat(
    val month: String,
    val city: String,
    val mealPeriod: String,
    val priceBand: String,
    val categoryId: Long,
    val userCount: Int,
    val billCount: Int,
    val totalAmount: Long,
    val avgPrice: Double,
    val preferenceScore: Double,
    val sampleSufficient: Boolean,
)

data class PopulationEntityStat(
    val month: String,
    val city: String,
    val mealPeriod: String,
    val priceBand: String,
    val entityId: Long,
    val entityName: String,
    val userCount: Int,
    val billCount: Int,
    val totalAmount: Long,
    val avgPrice: Double,
    val billShare: Double,
    val sampleSufficient: Boolean,
)

data class PopulationPreferences(
    val city: String,
    val month: String,
    val mealPeriod: String? = null,
    val priceBand: String? = null,
    val categoryStats: List<PopulationCategoryStat> = emptyList(),
    val entityStats: List<PopulationEntityStat> = emptyList(),
    val sampleInsufficient: Boolean = false,
)

object MealPeriod {
    const val BREAKFAST = "breakfast"
    const val LUNCH = "lunch"
    const val DINNER = "dinner"
    const val SUPPER = "supper"

    fun label(value: String?): String = when (value) {
        BREAKFAST -> "早餐"
        LUNCH -> "午餐"
        DINNER -> "晚餐"
        SUPPER -> "夜宵"
        else -> "全部餐段"
    }
}

object PriceBand {
    const val UNDER_30 = "under30"
    const val FROM_30_TO_60 = "30to60"
    const val FROM_60_TO_100 = "60to100"
    const val OVER_100 = "over100"

    fun label(value: String?): String = when (value) {
        UNDER_30 -> "30元以下"
        FROM_30_TO_60 -> "30–60元"
        FROM_60_TO_100 -> "60–100元"
        OVER_100 -> "100元以上"
        else -> "全部价格"
    }
}
