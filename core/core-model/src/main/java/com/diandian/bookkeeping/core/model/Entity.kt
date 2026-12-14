package com.diandian.bookkeeping.core.model

/** M2-03：商家/实体。 */
data class Entity(
    val id: Long = 0L,
    val name: String,
    val entityType: Int = 1,
    val category: String? = null,
    val city: String,
    val district: String? = null,
    val address: String? = null,
    val longitude: Double? = null,
    val latitude: Double? = null,
    val priceLevel: Int? = null,
    val avgPriceCents: Int? = null,
    val tags: List<String> = emptyList(),
    val source: String = "user",
    val externalId: String? = null,
    val status: Int = 1,
)

data class Review(
    val id: Long = 0L,
    val entityId: Long,
    val billId: Long? = null,
    val overallRating: Double,
    val dimensionScores: Map<String, Double> = emptyMap(),
    val tags: List<String> = emptyList(),
    val content: String? = null,
    val images: List<String> = emptyList(),
    val pricePerPersonCents: Int? = null,
    val mealType: Int? = null,
    val visitDate: String? = null,
    val wouldReturn: Boolean? = null,
    val isAnonymous: Boolean = false,
    val status: Int = 1,
    val createdAt: Long = 0L,
)

data class ReviewSummary(
    val entityId: Long,
    val reviewCount: Int,
    val avgRating: Double,
    val avgPricePerPersonCents: Int? = null,
    val topTags: List<String> = emptyList(),
)

/** M2-03：餐段。 */
object MealType {
    const val BREAKFAST = 1
    const val LUNCH = 2
    const val DINNER = 3
    const val SUPPER = 4

    fun label(value: Int?): String = when (value) {
        BREAKFAST -> "早餐"
        LUNCH -> "午餐"
        DINNER -> "晚餐"
        SUPPER -> "夜宵"
        else -> "未选餐段"
    }
}
