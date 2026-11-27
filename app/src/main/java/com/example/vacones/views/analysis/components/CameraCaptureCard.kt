package com.example.vacones.views.analysis.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import android.view.Surface
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.vacones.presentation.viewmodel.AnalysisSource
import com.example.vacones.ui.theme.Forest
import java.io.File

@Composable
fun CameraCaptureCard(
    source: AnalysisSource,
    photoCount: Int,
    previewPhoto: File?,
    enabled: Boolean,
    onSourceChange: (AnalysisSource) -> Unit,
    newCameraFile: () -> File,
    onCaptured: (File) -> Unit,
    onGallerySelected: (List<Uri>) -> Unit,
    onCaptureError: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val galleryPreview = remember(previewPhoto) {
        previewPhoto?.let { BitmapFactory.decodeFile(it.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = 4 }) }
    }
    var permissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var frontCamera by remember { mutableStateOf(false) }
    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var takingPhoto by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
        if (!it) onCaptureError("Permite el acceso a la cámara para tomar fotos dentro de Vacones.")
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(3)) {
        if (it.isNotEmpty()) onGallerySelected(it)
    }
    val openGallery = {
        onSourceChange(AnalysisSource.GALLERY)
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().background(Color(0xFFE7ECF4), RoundedCornerShape(40.dp)).padding(3.dp)) {
            SourceTab("▣ Cámara en vivo", source == AnalysisSource.CAMERA, Modifier.weight(1f)) {
                onSourceChange(AnalysisSource.CAMERA)
            }
            SourceTab("▧ Subir de galería", source == AnalysisSource.GALLERY, Modifier.weight(1f), openGallery)
        }
        Spacer(Modifier.height(11.dp))
        Box(
            Modifier.fillMaxWidth().height(430.dp).clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14241C)).border(2.dp, Color(0xFF244D2D), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                source == AnalysisSource.GALLERY -> {
                    if (galleryPreview != null) {
                        Image(galleryPreview.asImageBitmap(), "Última foto seleccionada",
                            Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        CameraGuidesOverlay()
                        Text("Vista previa · ${photoCount} de 3", color = Color.White, fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                                .background(Color(0xAA133E22), RoundedCornerShape(40.dp))
                                .padding(horizontal = 11.dp, vertical = 5.dp))
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.PhotoLibrary, null, tint = Color(0xFF9AF4B9),
                                modifier = Modifier.size(38.dp))
                            Text("Elige tres fotos de la misma vaca", color = Color.White,
                                fontSize = 14.sp, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
                !permissionGranted -> {
                    Text("Permitir cámara", color = Color.White, fontSize = 14.sp,
                        modifier = Modifier.background(Forest, RoundedCornerShape(8.dp))
                            .clickable { permissionLauncher.launch(Manifest.permission.CAMERA) }
                            .padding(horizontal = 16.dp, vertical = 12.dp))
                }
                else -> {
                    EmbeddedCameraPreview(frontCamera, onCaptureReady = { capture = it }, onError = onCaptureError)
                    CameraGuidesOverlay()
                    Text("Cámara en vivo", color = Color.White, fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                            .background(Color(0xAA133E22), RoundedCornerShape(40.dp))
                            .padding(horizontal = 11.dp, vertical = 4.dp))
                    Text("Grupa visible", color = Color.White, fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                            .background(Color(0xAA133E22), RoundedCornerShape(40.dp))
                            .padding(horizontal = 11.dp, vertical = 4.dp))
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(
            Modifier.fillMaxWidth().height(78.dp).background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFFDDE6DF), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).clickable(enabled = enabled, onClick = openGallery),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Elegir fotos de galería", tint = Forest,
                    modifier = Modifier.size(22.dp))
                Text("Galería", fontSize = 10.sp)
            }
            Box(
                Modifier.size(62.dp).background(Forest, CircleShape)
                    .border(4.dp, Color(0xFF8DF4B7), CircleShape)
                    .clickable(enabled = enabled && !takingPhoto && photoCount < 3) {
                        if (source == AnalysisSource.GALLERY) {
                            openGallery()
                        } else if (!permissionGranted) {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        } else {
                            val imageCapture = capture
                            if (imageCapture == null) {
                                onCaptureError("La cámara todavía se está iniciando.")
                            } else {
                                val file = newCameraFile()
                                takingPhoto = true
                                imageCapture.targetRotation = view.display?.rotation ?: Surface.ROTATION_0
                                imageCapture.takePicture(
                                    ImageCapture.OutputFileOptions.Builder(file).build(),
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            takingPhoto = false
                                            onCaptured(file)
                                        }
                                        override fun onError(error: ImageCaptureException) {
                                            takingPhoto = false
                                            file.delete()
                                            onCaptureError("No se pudo capturar la foto. Intenta de nuevo.")
                                        }
                                    }
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (source == AnalysisSource.GALLERY) Icons.Outlined.PhotoLibrary else Icons.Filled.PhotoCamera,
                    contentDescription = if (source == AnalysisSource.GALLERY) "Elegir fotos" else "Capturar foto",
                    tint = Color.White,
                    modifier = Modifier.size(29.dp))
            }
            Column(Modifier.weight(1f).clickable(enabled = enabled && source == AnalysisSource.CAMERA) {
                frontCamera = !frontCamera
            }, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.Cameraswitch, contentDescription = "Cambiar lente", tint = Forest,
                    modifier = Modifier.size(23.dp))
                Text("Lente", fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun SourceTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.height(30.dp).background(if (selected) Forest else Color.Transparent, RoundedCornerShape(40.dp))
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = if (selected) Color.White else Color(0xFF48524A), fontSize = 11.sp)
    }
}
