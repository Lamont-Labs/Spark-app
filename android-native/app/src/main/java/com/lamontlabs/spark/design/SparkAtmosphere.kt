package com.lamontlabs.spark.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.sparkBackdrop() = background(
    Brush.verticalGradient(
        0f to SparkPalette.Midnight,
        0.42f to SparkPalette.Void,
        1f to SparkPalette.Void
    )
)

@Composable
fun SparkHeading(kicker: String, title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SparkLabel(kicker)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge,
            color = SparkPalette.Ice)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = SparkPalette.MutedBlue)
    }
}

@Composable
fun SparkLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = SparkPalette.Coral,
        style = MaterialTheme.typography.labelMedium, letterSpacing = 1.45.sp)
}

/** A rising sun and its reflection, drawn in the same proportions at every size. */
@Composable
fun SparkBurst(modifier: Modifier = Modifier, intensity: Float = 1f) {
    Canvas(modifier) {
        val span = size.minDimension
        if (span <= 0f) return@Canvas
        val strength = intensity.coerceIn(0f, 1f)
        val horizon = Offset(center.x, center.y + span * 0.04f)
        val radius = span * 0.25f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(SparkPalette.Coral.copy(alpha = 0.19f * strength), Color.Transparent),
                center = horizon, radius = span * 0.5f
            ), radius = span * 0.5f, center = horizon
        )
        drawArc(
            brush = Brush.verticalGradient(
                listOf(SparkPalette.Apricot, SparkPalette.Coral),
                startY = horizon.y - radius, endY = horizon.y
            ),
            startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(horizon.x - radius, horizon.y - radius),
            size = Size(2 * radius, 2 * radius), alpha = strength
        )
        val gold = SparkPalette.Apricot.copy(alpha = strength)
        for (ray in 1..7) {
            val angle = Math.PI * ray / 8
            val direction = Offset(cos(angle).toFloat(), -sin(angle).toFloat())
            val reach = if (ray == 4) 1.62f else 1.42f
            drawLine(gold, horizon + direction * (radius * 1.19f),
                horizon + direction * (radius * reach), span * 0.009f, cap = StrokeCap.Round)
        }
        for (line in 0..2) {
            val halfWidth = radius * (1f - line * 0.24f)
            val y = horizon.y + span * (0.05f + line * 0.049f)
            drawLine(gold, Offset(center.x - halfWidth, y), Offset(center.x + halfWidth, y),
                span * 0.016f, cap = StrokeCap.Round)
        }
    }
}
