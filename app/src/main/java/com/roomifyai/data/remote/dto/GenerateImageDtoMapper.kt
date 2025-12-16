package com.roomifyai.data.remote.dto

import com.roomifyai.domain.model.GeneratedImage

private const val DATA_IMAGE_PREFIX = "data:image/png;base64,"

fun GenerateImagesResponseDto.toDomain(): List<GeneratedImage> {
    val images = imagesBase64.orEmpty()
    return images
        .filterNotNull()
        .filter { it.isNotBlank() }
        .mapIndexed { index, base64 ->
            // Base64 데이터가 이미 data URI 형식인지 확인
            val imageUrl = if (base64.startsWith("data:")) {
                base64
            } else {
                DATA_IMAGE_PREFIX + base64.trim()
            }
            GeneratedImage(
                id = "generated-$index",
                url = imageUrl,
                description = generatedPrompt ?: ""
            )
        }
}
