package com.roomifyai.data.remote.dto

import com.roomifyai.domain.model.GeneratedImage

data class GeneratedImageResponse(
    val generated_images: List<ImageDto>
) {
    fun toDomain(): List<GeneratedImage> = generated_images.map { it.toDomain() }
}

data class ImageDto(
    val id: String,
    val url: String,
    val desc: String
) {
    fun toDomain(): GeneratedImage = GeneratedImage(
        id = id,
        url = url,
        description = desc
    )
}






