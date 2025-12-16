package com.roomifyai.presentation.result

import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomifyai.domain.usecase.GenerateImagesUseCase
import com.roomifyai.presentation.result.model.ImageResultUiModel
import com.roomifyai.presentation.result.model.ResultStatus
import com.roomifyai.presentation.result.model.ResultUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val generateImagesUseCase: GenerateImagesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<ResultEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var baseImageUri: String = ""
    private var selectedStyleNames: List<String> = emptyList()

    init {
        val encodedImageUri = savedStateHandle.get<String>("imageUri")
        val encodedStyleNames = savedStateHandle.get<String>("styleIds")
        if (!encodedImageUri.isNullOrBlank()) {
            baseImageUri = URLDecoder.decode(encodedImageUri, Charsets.UTF_8.name())
        }
        if (!encodedStyleNames.isNullOrBlank()) {
            val decodedStyleNames = URLDecoder.decode(encodedStyleNames, Charsets.UTF_8.name())
            selectedStyleNames = decodedStyleNames.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }

        startGeneration()
    }

    fun startGeneration() {
        val imageUri = baseImageUri.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(status = ResultStatus.Loading, errorMessage = null) }
            generateImagesUseCase(Uri.parse(imageUri), selectedStyleNames)
                .collectLatest { result ->
                    result.onSuccess { generated ->
                        Log.d("ResultViewModel", "이미지 생성 성공: ${generated.size}개")
                        val uiModels = generated.map { item ->
                            Log.d("ResultViewModel", "이미지 변환: id=${item.id}, url 길이=${item.url.length}")
                            ImageResultUiModel(
                                id = item.id,
                                imageUrl = item.url
                            )
                        }
                        _uiState.update {
                            it.copy(
                                status = ResultStatus.Success,
                                errorMessage = null,
                                generatedImages = uiModels
                            )
                        }
                        Log.d("ResultViewModel", "UI 상태 업데이트 완료: ${uiModels.size}개 이미지")
                    }.onFailure { throwable ->
                        val errorMessage = throwable.message ?: "이미지를 생성하지 못했습니다."
                        _uiState.update {
                            it.copy(
                                status = ResultStatus.Error,
                                errorMessage = errorMessage,
                                generatedImages = emptyList()
                            )
                        }
                    }
                }
        }
    }

    fun onRetry() {
        startGeneration()
    }

    fun onErrorConsumed() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onImageClicked(index: Int) {
        viewModelScope.launch {
            _eventFlow.emit(ResultEvent.NavigateToDetail(index))
        }
    }
}