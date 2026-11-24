package com.example.vacones.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.LruCache
import com.example.vacones.data.remote.api.CowsApiService
import com.example.vacones.data.remote.api.VaconesApiClient
import com.example.vacones.security.SecureSessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Downloads a private cow photo through the backend; the mobile app never receives S3 credentials. */
class CowPhotoRepository(context: Context) {
    private val appContext = context.applicationContext
    private val session = SecureSessionStore(appContext)
    private val api = VaconesApiClient.create(CowsApiService::class.java)

    companion object {
        private const val MAX_BYTES = 15 * 1024 * 1024
        private val cache = object : LruCache<String, Bitmap>(16 * 1024) {
            override fun sizeOf(key: String, value: Bitmap): Int =
                (value.byteCount / 1024).coerceAtLeast(1)
        }
        private var cachedToken: String? = null

        fun invalidateCow(ranchId: String, cowId: String) {
            synchronized(cache) {
                cache.snapshot().keys.filter { it.startsWith("$ranchId/$cowId/") }
                    .forEach(cache::remove)
            }
        }
    }

    suspend fun load(ranchId: String, cowId: String, revision: Int): Bitmap? = withContext(Dispatchers.IO) {
        val token = session.load() ?: return@withContext null
        val key = "$ranchId/$cowId/$revision"
        synchronized(cache) {
            if (cachedToken != token) {
                cache.evictAll()
                cachedToken = token
            }
            cache.get(key)
        }?.let { return@withContext it }

        val response = api.photo("Bearer $token", ranchId, cowId)
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            return@withContext null
        }
        val body = response.body() ?: return@withContext null
        val temporary = File.createTempFile("vacones-cow-", ".jpg", appContext.cacheDir)
        try {
            body.use { content ->
                content.byteStream().use { input ->
                    FileOutputStream(temporary).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var total = 0
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > MAX_BYTES) return@withContext null
                            output.write(buffer, 0, count)
                        }
                    }
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(temporary.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            var sample = 1
            while (bounds.outWidth / sample > 1000 || bounds.outHeight / sample > 1000) sample *= 2
            val decoded = BitmapFactory.decodeFile(temporary.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sample }) ?: return@withContext null
            val rotation = when (ExifInterface(temporary.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val bitmap = if (rotation == 0f) decoded else Bitmap.createBitmap(decoded,
                0, 0, decoded.width, decoded.height,
                Matrix().apply { postRotate(rotation) }, true).also { decoded.recycle() }
            synchronized(cache) { if (cachedToken == token) cache.put(key, bitmap) }
            bitmap
        } finally {
            body.close()
            temporary.delete()
        }
    }
}
