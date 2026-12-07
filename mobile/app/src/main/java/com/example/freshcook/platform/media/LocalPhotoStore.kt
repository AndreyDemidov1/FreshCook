package com.example.freshcook.platform.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.example.freshcook.domain.repository.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** Copies user-selected images into app-private storage; no expiring external URI or EXIF metadata. */
class LocalPhotoStore(
    private val context: Context,
) : PhotoStore {
    override suspend fun importPhoto(source: String): String = importPhoto(Uri.parse(source))

    suspend fun importPhoto(uri: Uri): String =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Неподдерживаемое изображение" }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_EDGE * 2) sample *= 2
            val bitmap =
                requireNotNull(
                    resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                    },
                )
            val orientation =
                runCatching {
                    resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }
                }.getOrNull() ?: 1
            val matrix =
                Matrix().apply {
                    when (orientation) {
                        2 -> {
                            setScale(-1f, 1f)
                        }

                        3 -> {
                            setRotate(180f)
                        }

                        4 -> {
                            setScale(1f, -1f)
                        }

                        5 -> {
                            setRotate(90f)
                            postScale(-1f, 1f)
                        }

                        6 -> {
                            setRotate(90f)
                        }

                        7 -> {
                            setRotate(-90f)
                            postScale(-1f, 1f)
                        }

                        8 -> {
                            setRotate(-90f)
                        }
                    }
                    val ratio = minOf(1f, MAX_EDGE.toFloat() / maxOf(bitmap.width, bitmap.height))
                    postScale(ratio, ratio)
                }
            val normalized = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            val directory = File(context.filesDir, "photos").apply { mkdirs() }
            val destination = File(directory, "${UUID.randomUUID()}.jpg")
            try {
                destination.outputStream().use { check(normalized.compress(Bitmap.CompressFormat.JPEG, 85, it)) }
                Uri.fromFile(destination).toString()
            } catch (error: Exception) {
                destination.delete()
                throw error
            } finally {
                if (normalized !== bitmap) normalized.recycle()
                bitmap.recycle()
            }
        }

    companion object {
        private const val MAX_EDGE = 1600
    }
}
