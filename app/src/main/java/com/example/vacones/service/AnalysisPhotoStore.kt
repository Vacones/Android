package com.example.vacones.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import java.io.File
import java.util.UUID

/** Converts gallery images, including supported HEIC files, to backend-compatible JPEGs. */
class AnalysisPhotoStore(private val context: Context) {
    private val directory = File(context.cacheDir, "vacones_analysis_photos").apply { mkdirs() }

    fun newCameraFile(): File = File(directory, "${UUID.randomUUID()}.jpg")

    fun fromGallery(uri: Uri): File {
        val bitmap = decode(uri)
        val rotation = if (Build.VERSION.SDK_INT >= 28) 0f else context.contentResolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        val upright = if (rotation == 0f) bitmap else Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(rotation) }, true
        )
        val file = File(directory, "${UUID.randomUUID()}.jpg")
        try {
            file.outputStream().use { output ->
                check(upright.compress(Bitmap.CompressFormat.JPEG, 88, output)) { "No se pudo convertir la foto" }
            }
            check(file.length() in 1..MAX_PHOTO_BYTES) { "La foto supera el límite de 15 MB" }
            return file
        } catch (error: Exception) {
            file.delete()
            throw error
        } finally {
            if (upright !== bitmap) upright.recycle()
            bitmap.recycle()
        }
    }

    private fun decode(uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                decoder.setTargetSampleSize(maxOf(1, maxOf(info.size.width, info.size.height) / 2400))
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val sample = maxOf(1, maxOf(bounds.outWidth, bounds.outHeight) / 2400)
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IllegalArgumentException("No se pudo abrir la imagen")
    }

    companion object { const val MAX_PHOTO_BYTES = 15L * 1024 * 1024 }
}
