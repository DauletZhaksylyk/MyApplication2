package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SectionHeader(title: String, value: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (value != null) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun Sparkline(
    points: List<Double>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(64.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surface)
        .padding(12.dp)
) {
    if (points.size < 2) return

    // ✅ Достаём цвета СНАРУЖИ Canvas (в composable-контексте)
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.secondary

    val mn = points.minOrNull() ?: 0.0
    val mx = points.maxOrNull() ?: 1.0
    val span = kotlin.math.max(1e-9, mx - mn)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun x(i: Int) = (i.toFloat() / (points.size - 1)) * w
        fun y(v: Double) = h - (((v - mn) / span).toFloat() * h)

        val path = Path().apply {
            moveTo(x(0), y(points[0]))
            for (i in 1 until points.size) lineTo(x(i), y(points[i]))
        }

        drawPath(
            path = path,
            color = lineColor, // ✅ теперь не вызываем MaterialTheme тут
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        drawCircle(dotColor, radius = 8f, center = Offset(x(0), y(points[0])))
        drawCircle(dotColor, radius = 8f, center = Offset(x(points.size - 1), y(points.last())))
    }
}