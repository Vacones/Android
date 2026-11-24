package com.example.vacones.views.cows.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.vacones.Domain.CowAssessmentDomain
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun BcsTrendChart(records: List<CowAssessmentDomain>) {
    val points = records.take(6).asReversed()
    val minimum = (floor((points.minOfOrNull { it.bcs } ?: 2.5) * 2) / 2 - 0.25)
        .coerceAtLeast(1.0)
    val maximum = (ceil((points.maxOfOrNull { it.bcs } ?: 3.5) * 2) / 2 + 0.25)
        .coerceAtMost(5.0).coerceAtLeast(minimum + 0.5)
    val green = Color(0xFF007A57)
    Canvas(Modifier.fillMaxWidth().height(175.dp)) {
        val left = 32.dp.toPx()
        val right = size.width - 14.dp.toPx()
        val top = 17.dp.toPx()
        val bottom = size.height - 29.dp.toPx()
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(101, 115, 105)
            textSize = 10.dp.toPx()
        }
        repeat(3) { line ->
            val y = top + (bottom - top) * line / 2f
            drawLine(Color(0xFFD5E5DD), Offset(left, y), Offset(right, y),
                strokeWidth = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
            val score = maximum - (maximum - minimum) * line / 2.0
            drawIntoCanvas { it.nativeCanvas.drawText("%.1f".format(Locale.US, score), 2.dp.toPx(),
                y + 3.dp.toPx(), label) }
        }
        val locations = points.mapIndexed { index, record ->
            val x = left + (right - left) * index / (points.size - 1).coerceAtLeast(1).toFloat()
            val y = bottom - (bottom - top) * ((record.bcs - minimum) / (maximum - minimum)).toFloat()
            Offset(x, y)
        }
        locations.zipWithNext().forEach { (first, second) ->
            drawLine(green, first, second, strokeWidth = 2.dp.toPx())
        }
        locations.forEachIndexed { index, position ->
            drawCircle(Color.White, 5.dp.toPx(), position)
            drawCircle(green, 3.dp.toPx(), position)
            val date = runCatching {
                OffsetDateTime.parse(points[index].assessedAt)
                    .format(DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("es-MX")))
            }.getOrElse { points[index].assessedAt.take(7) }
            val centered = Paint(label).apply { textAlign = Paint.Align.CENTER }
            drawIntoCanvas {
                it.nativeCanvas.drawText(date, position.x, bottom + 18.dp.toPx(), centered)
            }
        }
    }
}
