package com.example.vacones.views.analysis.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacones.ui.theme.Forest
import com.example.vacones.ui.theme.Ink
import com.example.vacones.ui.theme.Muted
import java.io.File

@Composable
fun PhotoReviewStrip(photos: List<File>, enabled: Boolean, onRemovePhoto: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
        .border(1.dp, Color(0xFFDDE6DF), RoundedCornerShape(12.dp)).padding(11.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Fotos del análisis", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("${photos.size} / 3 listas", color = if (photos.size == 3) Forest else Muted,
                fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                val photo = photos.getOrNull(index)
                val thumbnail = remember(photo) {
                    photo?.let { BitmapFactory.decodeFile(it.absolutePath,
                        BitmapFactory.Options().apply { inSampleSize = 16 }) }
                }
                Box(Modifier.weight(1f).height(93.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (photo == null) Color(0xFFF0F4F0) else Color(0xFF244D2D))
                    .border(1.dp, if (photo == null) Color(0xFFCED9CE) else Forest,
                        RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                    if (thumbnail != null) {
                        Image(thumbnail.asImageBitmap(), "Foto ${index + 1}",
                            Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.AddPhotoAlternate, null, tint = Muted)
                            Text("Foto ${index + 1}", color = Muted, fontSize = 10.sp)
                        }
                    }
                    if (photo != null) {
                        Text("${index + 1}", color = Color.White, fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(5.dp)
                                .background(Forest, CircleShape).padding(horizontal = 7.dp, vertical = 3.dp))
                        Icon(Icons.Outlined.Close, "Quitar foto ${index + 1}", tint = Color.White,
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                .background(Color(0xB9000000), CircleShape)
                                .clickable(enabled = enabled) { onRemovePhoto(index) }
                                .padding(3.dp))
                    }
                }
            }
        }
    }
}
