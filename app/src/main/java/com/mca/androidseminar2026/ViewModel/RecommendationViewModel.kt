package com.mca.androidseminar2026.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mca.androidseminar2026.data.RecommendationRepository
import com.mca.androidseminar2026.uistate.RecommendationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** TODO: Room 관찰 결과와 갱신 상태를 UI에 연결하세요. */
@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val repository: RecommendationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecommendationUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Room 캐시 관찰 시작
        viewModelScope.launch {
            repository.observeCache()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "캐시 관찰 중 오류가 발생했습니다.") }
                }
                .collect { snapshot ->
                    if (snapshot == null) {
                        _uiState.update {
                            it.copy(
                                recommendations = emptyList(),
                                hasSucceedAtLeastOnce = false,
                                updatedAtEpochMillis = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                recommendations = snapshot.items,
                                hasSucceedAtLeastOnce = true,
                                updatedAtEpochMillis = snapshot.updatedAtEpochMillis
                            )
                        }
                    }
                }
        }

        // 화면 진입 시 초기 갱신 시도
        refresh()
    }

    /** 중복 요청을 막고 원격 갱신을 수행합니다. */
    fun refresh() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                repository.refresh()
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "최신 정보를 가져오지 못했습니다."
                    )
                }
            }
        }
    }
}
