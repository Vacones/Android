package com.example.vacones.views.analysis.components

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

/** Live CameraX feed rendered inside the analysis card, without opening a camera app. */
@Composable
fun EmbeddedCameraPreview(
    frontCamera: Boolean,
    onCaptureReady: (ImageCapture?) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

    DisposableEffect(owner, frontCamera, previewView) {
        var disposed = false
        var provider: ProcessCameraProvider? = null
        var preview: Preview? = null
        var capture: ImageCapture? = null
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (!disposed) {
                try {
                    val selected = CameraSelector.Builder().requireLensFacing(
                        if (frontCamera) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
                    ).build()
                    val activeProvider = future.get()
                    val activePreview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val activeCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setJpegQuality(90)
                        .build()
                    activeProvider.unbindAll()
                    activeProvider.bindToLifecycle(owner, selected, activePreview, activeCapture)
                    provider = activeProvider
                    preview = activePreview
                    capture = activeCapture
                    onCaptureReady(activeCapture)
                } catch (_: Exception) {
                    onCaptureReady(null)
                    onError("No se pudo iniciar la cámara de este dispositivo.")
                }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            disposed = true
            onCaptureReady(null)
            val p = provider
            val viewUseCase = preview
            val photoUseCase = capture
            if (p != null && viewUseCase != null && photoUseCase != null) {
                p.unbind(viewUseCase, photoUseCase)
            }
        }
    }
}
