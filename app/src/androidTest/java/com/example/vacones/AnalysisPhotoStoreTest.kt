package com.example.vacones

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.vacones.service.AnalysisPhotoStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AnalysisPhotoStoreTest {
    @Test
    fun cameraJpegIsRotatedIntoPixelsBeforeUpload() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = AnalysisPhotoStore(context)
        val captured = store.newCameraFile()
        val bitmap = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        try {
            captured.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            ExifInterface(captured.absolutePath).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }

            val normalized = store.normalizeCameraPhoto(captured)
            try {
                val result = BitmapFactory.decodeFile(normalized.absolutePath)
                assertEquals(80, result.width)
                assertEquals(120, result.height)
                val outputOrientation = ExifInterface(normalized.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
                assertTrue(outputOrientation == ExifInterface.ORIENTATION_NORMAL ||
                    outputOrientation == ExifInterface.ORIENTATION_UNDEFINED)
                assertFalse(captured.exists())
                assertTrue(normalized.length() > 0)
                result.recycle()
            } finally {
                normalized.delete()
            }
        } finally {
            bitmap.recycle()
            captured.delete()
        }
    }
}
