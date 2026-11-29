package com.mca.androidseminar2026.data.remote

import com.mca.androidseminar2026.model.RecommendedCombination
import javax.inject.Inject

/** TODO: 실제 요청과 DTO 검증·앱 모델 변환을 담당합니다. */
class RetrofitRecommendationRemoteDataSource @Inject constructor(
    private val api: RecommendationApi,
) : RecommendationRemoteDataSource {
    /** TODO: 응답 전체를 검증하고 메뉴별 수량 맵으로 변환하세요. */
    override suspend fun getRecommendations(): List<RecommendedCombination> {
        val response = api.getRecommendations()
        if (!response.isSuccessful) {
            throw IllegalStateException("HTTP Error Code: ${response.code()}")
        }
        val body = response.body() ?: throw IllegalStateException("Response body is null")

        return body.map { dto ->
            if (dto == null || dto.id == null || dto.name.isNullOrBlank() || dto.description.isNullOrBlank() || dto.items == null) {
                throw IllegalArgumentException("Invalid recommendation DTO structure")
            }
            val quantities = mutableMapOf<Int, Int>()
            dto.items.forEach { itemDto ->
                if (itemDto == null || itemDto.menuId == null || itemDto.quantity == null || itemDto.quantity <= 0) {
                    throw IllegalArgumentException("Invalid recommendation item DTO structure")
                }
                quantities[itemDto.menuId] = itemDto.quantity
            }

            RecommendedCombination(
                id = dto.id,
                name = dto.name,
                description = dto.description,
                quantities = quantities
            )
        }
    }
}
