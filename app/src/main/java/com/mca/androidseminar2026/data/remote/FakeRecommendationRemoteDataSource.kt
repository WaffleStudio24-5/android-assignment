package com.mca.androidseminar2026.data.remote

import com.mca.androidseminar2026.model.RecommendedCombination
import kotlinx.coroutines.delay
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

/** TODO: 요청 순서에 따라 assignment4.md의 상황을 재현하세요. 실제 실패 시 자동 대체용이 아닙니다. */
@Singleton
class FakeRecommendationRemoteDataSource @Inject constructor() : RecommendationRemoteDataSource {
    private var requestCount = 0

    /** TODO: 1초 대기 후 요청 횟수에 맞는 결과를 반환하세요. */
    override suspend fun getRecommendations(): List<RecommendedCombination> {
        delay(1.seconds)
        requestCount++
        return when (requestCount) {
            1 -> throw IOException("연결 실패 (1차 - 캐시 없음)")
            2 -> listOf(
                RecommendedCombination(
                    id = 101,
                    name = "든든한 한 끼",
                    description = "버거와 감자튀김을 함께 즐겨 보세요.",
                    quantities = mapOf(1 to 1, 3 to 2)
                )
            )
            3 -> throw IOException("연결 실패 (3차 - 갱신 실패, 기존 캐시 유지)")
            4 -> listOf(
                RecommendedCombination(
                    id = 102,
                    name = "가벼운 한 끼",
                    description = "샐러드와 레몬에이드를 즐겨 보세요.",
                    quantities = mapOf(4 to 1, 5 to 1)
                ),
                RecommendedCombination(
                    id = 103,
                    name = "디저트 세트",
                    description = "핫도그와 콜라를 함께 즐겨 보세요.",
                    quantities = mapOf(2 to 1, 6 to 1)
                )
            )
            5 -> emptyList()
            6 -> throw IOException("연결 실패 (6차 - 빈 목록 캐시 유지)")
            else -> listOf(
                RecommendedCombination(
                    id = 101,
                    name = "든든한 한 끼",
                    description = "버거와 감자튀김을 함께 즐겨 보세요.",
                    quantities = mapOf(1 to 1, 3 to 2)
                )
            )
        }
    }
}
