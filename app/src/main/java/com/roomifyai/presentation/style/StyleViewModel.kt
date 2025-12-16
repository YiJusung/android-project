package com.roomifyai.presentation.style

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roomifyai.domain.usecase.GetStylesUseCase
import com.roomifyai.presentation.style.model.StyleUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

data class StyleSelectionState(
    val isLoading: Boolean = true,
    val styles: List<StyleUiModel> = emptyList(),
    val selectedStyleIds: Set<String> = emptySet(),
    val baseImageUri: String = "",
    val errorMessage: String? = null
)

sealed interface StyleSelectionEvent {
    data class NavigateToResultFlow(
        val encodedImageUri: String,
        val encodedStyleNames: String
    ) : StyleSelectionEvent
}

@HiltViewModel
class StyleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getStylesUseCase: GetStylesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StyleSelectionState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<StyleSelectionEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        val encodedUri = savedStateHandle.get<String>("imageUri")
        if (!encodedUri.isNullOrBlank()) {
            val decoded = URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.name())
            _uiState.update { it.copy(baseImageUri = decoded) }
        }

        viewModelScope.launch {
            getStylesUseCase().collectLatest { result ->
                result.onSuccess { tags ->
                    val models = tags.map { tag ->
                        StyleUiModel(
                            id = tag.id,
                            name = tag.name,
                            imageUrl = tag.thumbnailUrl
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            styles = models
                        )
                    }
                }.onFailure { throwable ->
                    val errorMsg = when {
                        throwable.message?.contains("thumbnail", ignoreCase = true) == true -> 
                            "서버 응답 형식 오류가 발생했습니다. 서버를 확인해주세요."
                        throwable.message?.contains("network", ignoreCase = true) == true -> 
                            "네트워크 연결을 확인해주세요."
                        else -> throwable.message ?: "세계관 정보를 불러오지 못했습니다."
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = errorMsg,
                            styles = emptyList()
                        )
                    }
                }
            }
        }
    }

    fun onStyleToggled(id: String) {
        _uiState.update { current ->
            val updated = current.selectedStyleIds.toMutableSet().also { set ->
                if (set.contains(id)) set.remove(id) else set.add(id)
            }
            current.copy(selectedStyleIds = updated)
        }
    }

    fun onGenerateClicked() {
        val imageUri = _uiState.value.baseImageUri
        val selectedIds = _uiState.value.selectedStyleIds
        if (imageUri.isBlank() || selectedIds.isEmpty()) return

        val selectedNames = _uiState.value.styles
            .filter { selectedIds.contains(it.id) }
            .map { it.name }
        if (selectedNames.isEmpty()) return

        val encodedUri = URLEncoder.encode(imageUri, StandardCharsets.UTF_8.name())
        val names = selectedNames.joinToString(", ")
        val encodedNames = URLEncoder.encode(names, StandardCharsets.UTF_8.name())

        viewModelScope.launch {
            _eventFlow.emit(
                StyleSelectionEvent.NavigateToResultFlow(
                    encodedImageUri = encodedUri,
                    encodedStyleNames = encodedNames
                )
            )
        }
    }

    fun retryLoadStyles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getStylesUseCase().collectLatest { result ->
                result.onSuccess { tags ->
                    val models = tags.map { tag ->
                        StyleUiModel(
                            id = tag.id,
                            name = tag.name,
                            imageUrl = tag.thumbnailUrl
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            styles = models
                        )
                    }
                }.onFailure { throwable ->
                    val errorMsg = when {
                        throwable.message?.contains("thumbnail", ignoreCase = true) == true -> 
                            "서버 응답 형식 오류가 발생했습니다. 서버를 확인해주세요."
                        throwable.message?.contains("network", ignoreCase = true) == true -> 
                            "네트워크 연결을 확인해주세요."
                        else -> throwable.message ?: "세계관 정보를 불러오지 못했습니다."
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = errorMsg,
                            styles = emptyList()
                        )
                    }
                }
            }
        }
    }
}
