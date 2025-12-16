package com.roomifyai.presentation.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import javax.inject.Inject

data class HomeState(
    val isLoading: Boolean = false
)

sealed interface HomeEvent {
    data class NavigateToConfirmation(val encodedUri: String) : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HomeState())
    val uiState = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<HomeEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    fun onImageSelected(uri: Uri) {
        viewModelScope.launch {
            val encoded = URLEncoder.encode(uri.toString(), StandardCharsets.UTF_8.name())
            _eventFlow.emit(HomeEvent.NavigateToConfirmation(encoded))
        }
    }
}





