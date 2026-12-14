package com.diandian.bookkeeping.core.network.model

import com.google.gson.annotations.SerializedName

data class EntityDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("name") val name: String,
    @SerializedName("entity_type") val entityType: Int = 1,
    @SerializedName("category") val category: String? = null,
    @SerializedName("city") val city: String,
    @SerializedName("district") val district: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("price_level") val priceLevel: Int? = null,
    @SerializedName("avg_price_cents") val avgPriceCents: Int? = null,
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("source") val source: String = "user",
    @SerializedName("external_id") val externalId: String? = null,
    @SerializedName("status") val status: Int = 1,
)

data class EntitySearchResponse(
    @SerializedName("items") val items: List<EntityDto> = emptyList(),
    @SerializedName("total") val total: Int = 0,
    @SerializedName("limit") val limit: Int = 20,
    @SerializedName("offset") val offset: Int = 0,
)

data class ReviewDto(
    @SerializedName("id") val id: Long = 0L,
    @SerializedName("entity_id") val entityId: Long,
    @SerializedName("bill_id") val billId: Long? = null,
    @SerializedName("overall_rating") val overallRating: Double,
    @SerializedName("dimension_scores") val dimensionScores: Map<String, Double> = emptyMap(),
    @SerializedName("tags") val tags: List<String> = emptyList(),
    @SerializedName("content") val content: String? = null,
    @SerializedName("images") val images: List<String> = emptyList(),
    @SerializedName("price_per_person_cents") val pricePerPersonCents: Int? = null,
    @SerializedName("meal_type") val mealType: Int? = null,
    @SerializedName("visit_date") val visitDate: String? = null,
    @SerializedName("would_return") val wouldReturn: Boolean? = null,
    @SerializedName("is_anonymous") val isAnonymous: Boolean = false,
    @SerializedName("client_mutation_id") val clientMutationId: String = "",
    @SerializedName("status") val status: Int = 1,
    @SerializedName("created_at") val createdAt: Long = 0L,
)

data class ReviewSummaryDto(
    @SerializedName("entity_id") val entityId: Long,
    @SerializedName("review_count") val reviewCount: Int,
    @SerializedName("avg_rating") val avgRating: Double,
    @SerializedName("avg_price_per_person_cents") val avgPricePerPersonCents: Int? = null,
    @SerializedName("top_tags") val topTags: List<String> = emptyList(),
)
