package com.roomifyai.presentation.photo

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

data class PhotoConfirmationState(
    val originalUri: String = "",
    val editedUri: String? = null,
    val isLoading: Boolean = false
) {
    val displayUri: String = editedUri ?: originalUri
}

sealed interface PhotoConfirmationEvent {
    data class NavigateToStyleSelection(val encodedUri: String) : PhotoConfirmationEvent
}

@HiltViewModel
class PhotoConfirmationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoConfirmationState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<PhotoConfirmationEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        val encodedUri = savedStateHandle.get<String>("imageUri")
        if (!encodedUri.isNullOrBlank()) {
            val decoded = URLDecoder.decode(encodedUri, StandardCharsets.UTF_8.name())
            _uiState.update { it.copy(originalUri = decoded) }
        }
    }

    fun onCropRequested() {
        // TODO: 연결 예정 – 현재는 편집 상태를 초기화합니다.
        _uiState.update { it.copy(editedUri = it.originalUri) }
    }

    fun onRotateRequested() {
        // TODO: 연결 예정 – 현재는 편집 상태를 초기화합니다.
        _uiState.update { it.copy(editedUri = it.originalUri) }
    }

    fun onImageEdited(uri: Uri) {
        _uiState.update { it.copy(editedUri = uri.toString()) }
    }

    fun onConfirmClicked() {
        val finalUri = uiState.value.displayUri
        if (finalUri.isNotBlank()) {
            val encoded = URLEncoder.encode(finalUri, StandardCharsets.UTF_8.name())
            viewModelScope.launch {
                _eventFlow.emit(PhotoConfirmationEvent.NavigateToStyleSelection(encoded))
            }
        }
    }
}





