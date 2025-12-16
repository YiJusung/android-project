package com.roomifyai.presentation.result.model

sealed interface ResultStatus {
    object Loading : ResultStatus
    object Success : ResultStatus
    object Error : ResultStatus
}

data class ImageResultUiModel(
    val id: String,
    val imageUrl: String
)

data class ResultUiState(
    val status: ResultStatus = ResultStatus.Loading,
    val generatedImages: List<ImageResultUiModel> = emptyList(),
    val errorMessage: String? = null
)





