package com.roomifyai.presentation.result

sealed interface ResultEvent {
    data class NavigateToDetail(val index: Int) : ResultEvent
}
