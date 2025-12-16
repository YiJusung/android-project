package com.roomifyai.data.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream

object Base64ImageHelper {
    private const val TAG = "Base64ImageHelper"

    /**
     * Base64 data URI를 Bitmap으로 디코딩합니다.
     * @param dataUri "data:image/png;base64,..." 형식의 문자열
     * @return 디코딩된 Bitmap 또는 null (실패 시)
     */
    fun decodeBase64ToBitmap(dataUri: String): Bitmap? {
        return try {
            // data URI에서 Base64 부분만 추출
            val base64Data = extractBase64Data(dataUri)
                ?: return null.also { Log.e(TAG, "Base64 데이터 추출 실패") }

            // Base64 디코딩
            val imageBytes = Base64.decode(base64Data, Base64.DEFAULT)
            Log.d(TAG, "Base64 디코딩 성공: ${imageBytes.size} bytes")

            // 먼저 이미지 크기 확인
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, boundsOptions)
            
            val width = boundsOptions.outWidth
            val height = boundsOptions.outHeight
            Log.d(TAG, "이미지 크기: ${width}x${height}")
            
            if (width <= 0 || height <= 0) {
                Log.e(TAG, "유효하지 않은 이미지 크기: ${width}x${height}")
                return null
            }

            // 메모리 최적화를 위한 다운샘플링 계산
            val sampleSize = calculateInSampleSize(boundsOptions, 2048, 2048)
            Log.d(TAG, "다운샘플링 크기: $sampleSize")

            // 실제 Bitmap 디코딩
            val decodeOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = false
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565 // 메모리 절약
                inScaled = false
            }

            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, decodeOptions)
            if (bitmap != null) {
                Log.d(TAG, "Bitmap 디코딩 성공: ${bitmap.width}x${bitmap.height}")
            } else {
                Log.e(TAG, "Bitmap 디코딩 실패")
            }
            bitmap
        } catch (e: Exception) {
            Log.e(TAG, "Base64 디코딩 중 오류 발생", e)
            null
        }
    }

    /**
     * 메모리 최적화를 위한 다운샘플링 크기를 계산합니다.
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    /**
     * data URI에서 Base64 데이터 부분만 추출합니다.
     */
    private fun extractBase64Data(dataUri: String): String? {
        return when {
            dataUri.startsWith("data:image/") -> {
                val commaIndex = dataUri.indexOf(',')
                if (commaIndex != -1 && commaIndex < dataUri.length - 1) {
                    dataUri.substring(commaIndex + 1)
                } else {
                    null
                }
            }
            else -> dataUri // 이미 Base64만 있는 경우
        }
    }

    /**
     * Bitmap을 Base64 문자열로 인코딩합니다 (필요시 사용).
     */
    fun encodeBitmapToBase64(bitmap: Bitmap, format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(format, 100, outputStream)
        val imageBytes = outputStream.toByteArray()
        return Base64.encodeToString(imageBytes, Base64.DEFAULT)
    }
}


