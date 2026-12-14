package com.diandian.bookkeeping.core.data.repository

import com.diandian.bookkeeping.core.model.PopulationCategoryStat
import com.diandian.bookkeeping.core.model.PopulationEntityStat
import com.diandian.bookkeeping.core.model.PopulationPreferences
import com.diandian.bookkeeping.core.network.api.PopulationApi
import com.diandian.bookkeeping.core.network.model.PopulationCategoryStatDto
import com.diandian.bookkeeping.core.network.model.PopulationEntityStatDto
import com.diandian.bookkeeping.core.network.model.PopulationPreferencesDto
import javax.inject.Inject

/** M4-03：群体分析仓库（只读聚合数据）。 */
interface PopulationRepository {
    suspend fun getPreferences(city: String, month: String, mealPeriod: String?, priceBand: String?, limit: Int = 30): Result<PopulationPreferences>
    suspend fun getMonths(): Result<List<String>>
}

class PopulationRepositoryImpl @Inject constructor(
    private val api: PopulationApi,
) : PopulationRepository {

    override suspend fun getPreferences(city: String, month: String, mealPeriod: String?, priceBand: String?, limit: Int): Result<PopulationPreferences> =
        runCatching {
            api.preferences(city, month, mealPeriod, priceBand, limit).data?.toModel()
                ?: error("暂无群体数据")
        }

    override suspend fun getMonths(): Result<List<String>> = runCatching {
        api.months().data.orEmpty()
    }
}

private fun PopulationPreferencesDto.toModel() = PopulationPreferences(
    city = city,
    month = month,
    mealPeriod = mealPeriod,
    priceBand = priceBand,
    categoryStats = categoryStats.map { it.toModel() },
    entityStats = entityStats.map { it.toModel() },
    sampleInsufficient = sampleInsufficient,
)

private fun PopulationCategoryStatDto.toModel() = PopulationCategoryStat(
    month = month, city = city, mealPeriod = mealPeriod, priceBand = priceBand,
    categoryId = categoryId, userCount = userCount, billCount = billCount,
    totalAmount = totalAmount, avgPrice = avgPrice, preferenceScore = preferenceScore,
    sampleSufficient = sampleSufficient,
)

private fun PopulationEntityStatDto.toModel() = PopulationEntityStat(
    month = month, city = city, mealPeriod = mealPeriod, priceBand = priceBand,
    entityId = entityId, entityName = entityName, userCount = userCount,
    billCount = billCount, totalAmount = totalAmount, avgPrice = avgPrice,
    billShare = billShare, sampleSufficient = sampleSufficient,
)
