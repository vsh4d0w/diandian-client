package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class PopulationCategoryStatDto(
    @SerializedName("month") val month: String,
    @SerializedName("city") val city: String,
    @SerializedName("mealPeriod") val mealPeriod: String,
    @SerializedName("priceBand") val priceBand: String,
    @SerializedName("categoryId") val categoryId: Long,
    @SerializedName("userCount") val userCount: Int,
    @SerializedName("billCount") val billCount: Int,
    @SerializedName("totalAmount") val totalAmount: Long,
    @SerializedName("avgPrice") val avgPrice: Double,
    @SerializedName("preferenceScore") val preferenceScore: Double,
    @SerializedName("sampleSufficient") val sampleSufficient: Boolean,
)

data class PopulationEntityStatDto(
    @SerializedName("month") val month: String,
    @SerializedName("city") val city: String,
    @SerializedName("mealPeriod") val mealPeriod: String,
    @SerializedName("priceBand") val priceBand: String,
    @SerializedName("entityId") val entityId: Long,
    @SerializedName("entityName") val entityName: String,
    @SerializedName("userCount") val userCount: Int,
    @SerializedName("billCount") val billCount: Int,
    @SerializedName("totalAmount") val totalAmount: Long,
    @SerializedName("avgPrice") val avgPrice: Double,
    @SerializedName("billShare") val billShare: Double,
    @SerializedName("sampleSufficient") val sampleSufficient: Boolean,
)

data class PopulationPreferencesDto(
    @SerializedName("city") val city: String,
    @SerializedName("month") val month: String,
    @SerializedName("mealPeriod") val mealPeriod: String? = null,
    @SerializedName("priceBand") val priceBand: String? = null,
    @SerializedName("categoryStats") val categoryStats: List<PopulationCategoryStatDto> = emptyList(),
    @SerializedName("entityStats") val entityStats: List<PopulationEntityStatDto> = emptyList(),
    @SerializedName("sampleInsufficient") val sampleInsufficient: Boolean = false,
)
