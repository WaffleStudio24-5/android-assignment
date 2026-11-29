

# Design Decisions
- 네트워크 요청 성공 시 Room 캐시 대체, 갱신 실패 시 기존 캐시와 마지막 성공 시각 유지.
- 네트워크 로깅 Interceptor: 모든 요청에 OkHttp Interceptor를 통해 요청 메서드·URL, 응답 코드·소요 시간, 연결 실패 원인·소요 시간을 Logcat(`NetworkLog` 태그)에 기록한다.


# User Flow
1. 사용자가 추천 화면에 진입하면, Room에 저장된 이전 캐시 표시.
2. 화면 상단에 `마지막 성공 갱신: yyyy-MM-dd HH:mm:ss` 형식으로 표시.
3. 실패 상황별 화면 표현
   - 캐시가 있는 상태: 최신 정보를 가져오지 못했다는 에러 안내와 [다시 시도] 버튼이 제공, 기존 캐시 유지.
   - 캐시가 없는 상태(null): 목록 대신 에러 안내와 [다시 시도] 버튼이 표시됩니다.
   - 빈 목록(`[]`) 수신 후: 성공적으로 수신 성공한 기록이 있음, 기존 빈 목록 캐시를 유지한 채 에러 안내와 [다시 시도] 버튼 표시.

_________________________________________

# Fake vs 실제 통신 전환 
- `di/RecommendationDataSourceModule.kt` 내의 `@Binds` 바인딩 대상을 변경.
  - Fake: `FakeRecommendationRemoteDataSource` 바인딩
  - 실제 서버: `RetrofitRecommendationRemoteDataSource` 바인딩

# 성공한 빈 목록(`[]`)과 미수신 상태(`null`)의 명확한 분리
- 메타데이터 테이블(`recommendation_metadata`)에 성공 시각(`successTimestamp`)을 별도로 저장하여 관리합니다.

# 통신 로그
- `NetworkLog` 태그
- OkHttp Interceptor의 소요 시간 혹은 에러 메시지 로그 확인

# 추천 목록 요청 경로
RecommendationScreen (UI) -> RecommendationViewModel -> RecommendationRepository 
-> RetrofitRecommendationRemoteDataSource (서버) 
-> 데이터 검증 및 변환 -> RecommendationDao (Room DB) -> Repository → ViewModel → UI
