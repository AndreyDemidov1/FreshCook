package com.example.freshcook.platform.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Regression tests for local photo store instrumented. */
@RunWith(AndroidJUnit4::class)
class LocalPhotoStoreInstrumentedTest {
    /** Test case: copies photo into private storage and applies exif rotation. */
    @Test fun copiesPhotoIntoPrivateStorageAndAppliesExifRotation() =
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val source = File.createTempFile("test_photo_", ".jpg", context.cacheDir)
            var result: File? = null
            try {
                val bitmap = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
                try {
                    source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
                } finally {
                    bitmap.recycle()
                }
                ExifInterface(source).apply {
                    setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                    saveAttributes()
                }
                val uri = LocalPhotoStore(context).importPhoto(Uri.fromFile(source))
                val stored = File(requireNotNull(Uri.parse(uri).path))
                result = stored
                assertEquals(File(context.filesDir, "photos").canonicalFile, stored.canonicalFile.parentFile)
                assertTrue(source.delete())
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(stored.absolutePath, bounds)
                assertEquals(200, bounds.outWidth)
                assertEquals(100, bounds.outHeight)
            } finally {
                source.delete()
                result?.delete()
            }
        }
}
