package com.example.vacones.views.shared.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.vacones.data.repository.CowPhotoRepository
import kotlinx.coroutines.CancellationException

@Composable
fun CowPhoto(
    ranchId: String?,
    cowId: String,
    revision: Int,
    modifier: Modifier = Modifier,
    fallback: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { CowPhotoRepository(context) }
    key(ranchId, cowId, revision) {
        val bitmap by produceState<Bitmap?>(initialValue = null, ranchId, cowId, revision) {
            value = if (ranchId == null) null else try {
                repository.load(ranchId, cowId, revision)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
        Box(modifier) {
            if (bitmap == null) fallback()
            else Image(bitmap!!.asImageBitmap(), contentDescription = "Foto de la vaca",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}
