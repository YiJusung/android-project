package com.roomifyai.data.remote.dto

import com.roomifyai.domain.model.StyleTag

fun StyleTagDto.toDomain(): StyleTag {
    // imageUrl 또는 thumbnailUrl 중 하나를 사용 (서버 응답 형식에 따라)
    val thumbnail = thumbnailUrl ?: imageUrl ?: ""
    return StyleTag(
        id = id,
        name = name,
        thumbnailUrl = thumbnail
    )
}

fun List<StyleTagDto>.toDomain(): List<StyleTag> = map { it.toDomain() }
