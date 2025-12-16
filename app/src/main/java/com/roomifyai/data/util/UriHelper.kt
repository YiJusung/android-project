package com.roomifyai.data.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.buffer
import okio.source
import javax.inject.Inject

class UriHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun toImagePart(uri: Uri, partName: String = "image"): MultipartBody.Part {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/octet-stream"
        val fileName = queryFileName(resolver, uri) ?: "upload_${System.currentTimeMillis()}"
        val requestBody = object : RequestBody() {
            override fun contentType() = mimeType.toMediaType()
            override fun writeTo(sink: okio.BufferedSink) {
                resolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.source().buffer().use { source ->
                        sink.writeAll(source)
                    }
                } ?: throw IllegalStateException("Cannot open input stream for uri: $uri")
            }
        }
        return MultipartBody.Part.createFormData(partName, fileName, requestBody)
    }

    fun toTextPart(value: String): RequestBody =
        value.toRequestBody("text/plain".toMediaType())

    fun toTextParts(values: List<String>): List<RequestBody> =
        values.map { toTextPart(it) }

    private fun queryFileName(resolver: ContentResolver, uri: Uri): String? {
        val cursor = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        return cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) it.getString(index) else null
            } else {
                null
            }
        }
    }
}
