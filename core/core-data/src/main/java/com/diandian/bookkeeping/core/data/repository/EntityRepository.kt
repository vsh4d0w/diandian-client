package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.model.Review
import com.diandian.bookkeeping.core.model.ReviewSummary
import com.diandian.bookkeeping.core.network.api.EntityApi
import com.diandian.bookkeeping.core.network.model.EntityDto
import com.diandian.bookkeeping.core.network.model.ReviewDto
import com.diandian.bookkeeping.core.network.model.ReviewSummaryDto
import javax.inject.Inject

data class EntitySearchPage(
    val items: List<Entity>,
    val total: Int,
)

/** M2-03：实体/评价数据仓库。 */
interface EntityRepository {
    suspend fun search(query: String, city: String? = null, limit: Int = 20, offset: Int = 0): Result<List<Entity>>
    suspend fun searchPage(query: String, city: String? = null, limit: Int = 20, offset: Int = 0): Result<EntitySearchPage> =
        search(query, city, limit, offset).map { EntitySearchPage(items = it, total = it.size) }
    suspend fun getEntity(id: Long): Result<Entity>
    suspend fun getReviews(entityId: Long, limit: Int = 20, offset: Int = 0): Result<List<Review>>
    suspend fun getSummary(entityId: Long): Result<ReviewSummary>
    suspend fun createEntity(entity: Entity): Result<Entity>
    suspend fun createReview(review: Review, clientMutationId: String): Result<Review>
}

class EntityRepositoryImpl @Inject constructor(
    private val api: EntityApi,
) : EntityRepository {

    override suspend fun search(query: String, city: String?, limit: Int, offset: Int): Result<List<Entity>> =
        runCatching {
            api.searchEntities(query, city, limit, offset).data?.items.orEmpty().map { it.toModel() }
        }

    override suspend fun searchPage(query: String, city: String?, limit: Int, offset: Int): Result<EntitySearchPage> =
        runCatching {
            val response = api.searchEntities(query, city, limit, offset).data
            EntitySearchPage(
                items = response?.items.orEmpty().map { it.toModel() },
                total = response?.total ?: 0,
            )
        }

    override suspend fun getEntity(id: Long): Result<Entity> = runCatching {
        api.getEntity(id).data?.toModel() ?: error("实体不存在")
    }

    override suspend fun getReviews(entityId: Long, limit: Int, offset: Int): Result<List<Review>> =
        runCatching {
            api.getEntityReviews(entityId, limit, offset).data.orEmpty().map { it.toModel() }
        }

    override suspend fun getSummary(entityId: Long): Result<ReviewSummary> = runCatching {
        api.getReviewSummary(entityId).data?.toModel() ?: error("评价摘要不存在")
    }

    override suspend fun createEntity(entity: Entity): Result<Entity> = runCatching {
        api.createEntity(entity.toDto()).data?.toModel() ?: error("创建实体失败")
    }

    override suspend fun createReview(review: Review, clientMutationId: String): Result<Review> =
        runCatching {
            api.createReview(review.toDto(clientMutationId)).data?.toModel() ?: error("提交评价失败")
        }
}

private fun EntityDto.toModel() = Entity(
    id = id,
    name = name,
    entityType = entityType,
    category = category,
    city = city,
    district = district,
    address = address,
    longitude = longitude,
    latitude = latitude,
    priceLevel = priceLevel,
    avgPriceCents = avgPriceCents,
    tags = tags,
    source = source,
    externalId = externalId,
    status = status,
)

private fun Entity.toDto() = EntityDto(
    id = id,
    name = name,
    entityType = entityType,
    category = category,
    city = city,
    district = district,
    address = address,
    longitude = longitude,
    latitude = latitude,
    priceLevel = priceLevel,
    avgPriceCents = avgPriceCents,
    tags = tags,
    source = source,
    externalId = externalId,
    status = status,
)

private fun ReviewDto.toModel() = Review(
    id = id,
    entityId = entityId,
    billId = billId,
    overallRating = overallRating,
    dimensionScores = dimensionScores,
    tags = tags,
    content = content,
    images = images,
    pricePerPersonCents = pricePerPersonCents,
    mealType = mealType,
    visitDate = visitDate,
    wouldReturn = wouldReturn,
    isAnonymous = isAnonymous,
    status = status,
    createdAt = createdAt,
)

private fun Review.toDto(clientMutationId: String) = ReviewDto(
    id = id,
    entityId = entityId,
    billId = billId,
    overallRating = overallRating,
    dimensionScores = dimensionScores,
    tags = tags,
    content = content,
    images = images,
    pricePerPersonCents = pricePerPersonCents,
    mealType = mealType,
    visitDate = visitDate,
    wouldReturn = wouldReturn,
    isAnonymous = isAnonymous,
    clientMutationId = clientMutationId,
    status = status,
    createdAt = createdAt,
)

private fun ReviewSummaryDto.toModel() = ReviewSummary(
    entityId = entityId,
    reviewCount = reviewCount,
    avgRating = avgRating,
    avgPricePerPersonCents = avgPricePerPersonCents,
    topTags = topTags,
)
