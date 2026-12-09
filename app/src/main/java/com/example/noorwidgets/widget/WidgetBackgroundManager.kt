package com.example.noorwidgets.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object WidgetBackgroundManager {

    private const val DIR_NAME = "widget_backgrounds"
    private const val MAX_DIMENSION_PX = 800
    private const val WEBP_QUALITY = 85

    suspend fun saveAndDownscaleImage(
        context: Context,
        sourceUri: Uri,
        targetId: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            val boundsStream = context.contentResolver.openInputStream(sourceUri)
                ?: error("Unable to open selected image.")
            boundsStream.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            val srcWidth = boundsOptions.outWidth
            val srcHeight = boundsOptions.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) {
                error("Invalid image dimensions.")
            }

            var sampleSize = 1
            while (srcWidth / sampleSize > MAX_DIMENSION_PX * 2 ||
                srcHeight / sampleSize > MAX_DIMENSION_PX * 2
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: error("Failed to decode image.")

            val scale = minOf(
                1f,
                MAX_DIMENSION_PX.toFloat() / maxOf(decoded.width, decoded.height).toFloat()
            )
            val finalBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also {
                    if (it != decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, "bg_$targetId.webp")
            FileOutputStream(outFile).use { fos ->
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                finalBitmap.compress(format, WEBP_QUALITY, fos)
            }
            finalBitmap.recycle()
            outFile.absolutePath
        }
    }

    fun promotePendingBackground(context: Context, pendingId: Int, realAppWidgetId: Int): String? {
        val dir = File(context.filesDir, DIR_NAME)
        val pendingFile = File(dir, "bg_$pendingId.webp")
        if (!pendingFile.exists()) return null
        val targetFile = File(dir, "bg_$realAppWidgetId.webp")
        if (targetFile.exists()) targetFile.delete()
        return if (pendingFile.renameTo(targetFile)) {
            targetFile.absolutePath
        } else {
            null
        }
    }

    fun loadBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun deleteBackground(context: Context, appWidgetId: Int) {
        val file = File(File(context.filesDir, DIR_NAME), "bg_$appWidgetId.webp")
        if (file.exists()) {
            file.delete()
        }
    }
}
