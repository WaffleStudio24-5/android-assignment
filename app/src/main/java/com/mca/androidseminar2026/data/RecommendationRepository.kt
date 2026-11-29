package com.mca.androidseminar2026.data

import com.mca.androidseminar2026.data.local.RecommendationCombinationEntity
import com.mca.androidseminar2026.data.local.RecommendationDao
import com.mca.androidseminar2026.data.local.RecommendationItemEntity
import com.mca.androidseminar2026.data.remote.RecommendationRemoteDataSource
import com.mca.androidseminar2026.model.RecommendationSnapshot
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** TODO: 로컬 조회와 원격 갱신 규칙을 구현하고 로컬 DataSource를 주입받으세요. */
class RecommendationRepository @Inject constructor(
    private val remote: RecommendationRemoteDataSource,
    private val localDao: RecommendationDao,
) {
    /** TODO: Room을 관찰하세요. null은 성공한 캐시가 아직 없다는 뜻입니다. */
    fun observeCache(): Flow<RecommendationSnapshot?> {
        return combine(
            localDao.observeCombinations(),
            localDao.observeTimestamp()
        ) { combinationsWithItems, timestamp ->
            if (timestamp == null) {
                null
            } else {
                val combinations = combinationsWithItems.map { it.toDomainModel() }
                RecommendationSnapshot(
                    items = combinations,
                    updatedAtEpochMillis = timestamp
                )
            }
        }
    }

    /** TODO: 원격 목록을 받아 검증이 끝난 결과와 성공 시각을 함께 저장하세요. */
    suspend fun refresh() {
        val remoteList = remote.getRecommendations()
        val timestamp = System.currentTimeMillis()

        val combinationEntities = remoteList.map { combo ->
            RecommendationCombinationEntity(
                id = combo.id,
                name = combo.name,
                description = combo.description
            )
        }

        val itemEntities = mutableListOf<RecommendationItemEntity>()
        remoteList.forEach { combo ->
            combo.quantities.forEach { (menuId, qty) ->
                itemEntities.add(
                    RecommendationItemEntity(
                        recommendationId = combo.id,
                        menuId = menuId,
                        quantity = qty
                    )
                )
            }
        }

        localDao.saveRecommendations(combinationEntities, itemEntities, timestamp)
    }
}
