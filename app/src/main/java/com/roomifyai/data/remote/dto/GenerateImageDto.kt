package com.roomifyai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GenerateImagesResponseDto(
    @SerializedName("generated_prompt") val generatedPrompt: String?,
    @SerializedName("original_objects") val originalObjects: List<String>?,
    @SerializedName("generated_images_base64") val imagesBase64: List<String>?
)
