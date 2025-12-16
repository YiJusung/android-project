package com.roomifyai.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StyleTagDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("thumbnailUrl") val thumbnailUrl: String?,
    @SerializedName("description") val description: String?
)

data class StylesResponseDto(
    @SerializedName("styles") val styles: List<StyleTagDto>
)
