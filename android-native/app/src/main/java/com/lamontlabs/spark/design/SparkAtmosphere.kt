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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.sparkBackdrop() = background(
    Brush.verticalGradient(listOf(SparkPalette.Midnight, SparkPalette.Void, SparkPalette.Void))
)

@Composable
fun SparkHeading(kicker: String, title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SparkLabel(kicker)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge,
            color = SparkPalette.Ice)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = SparkPalette.MutedBlue)
    }
}

@Composable
fun SparkLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = SparkPalette.Cyan,
        style = MaterialTheme.typography.labelMedium, letterSpacing = 2.sp)
}

/** Original, statically drawn brand mark. No images, network, flashing or forced motion. */
@Composable
fun SparkBurst(modifier: Modifier = Modifier, intensity: Float = 1f) {
    Canvas(modifier) {
        val radius = size.minDimension * 0.5f
        if (radius > 0f) lightBurst(center, radius, intensity)
    }
}

private fun DrawScope.lightBurst(origin: Offset, radius: Float, intensity: Float) {
    drawCircle(
        Brush.radialGradient(
            0f to SparkPalette.Cyan.copy(alpha = 0.48f * intensity),
            0.37f to SparkPalette.Electric.copy(alpha = 0.19f * intensity),
            1f to Color.Transparent,
            center = origin, radius = radius
        ), radius, origin
    )
    for (i in 0 until 36) {
        val angle = i * 0.1745329f
        val long = i % 9 == 0
        val d = Offset(cos(angle), sin(angle))
        val inner = if (long) 0.03f else (0.16f + (i % 4) * 0.09f)
        val reach = if (long) 0.93f else (0.34f + ((i * 17) % 10) * 0.061f)
        val start = origin + d * (radius * inner)
        val tip = origin + d * (radius * reach)
        drawLine(
            Brush.linearGradient(
                listOf(SparkPalette.Ice.copy(alpha = (if(long) 0.92f else 0.47f) * intensity),
                    SparkPalette.Electric.copy(alpha = 0.08f * intensity)), start, tip
            ), start, tip, strokeWidth = (if(long) 1.6.dp else 0.65.dp).toPx(), cap = StrokeCap.Round
        )
        if (i % 3 == 1) {
            drawCircle(SparkPalette.Cyan.copy(alpha = 0.54f * intensity),
                (if(i % 2 == 0) 1.5.dp else 0.85.dp).toPx(), origin + d * (radius * (reach + 0.065f)))
        }
    }
    drawCircle(SparkPalette.Ice.copy(alpha = intensity), 3.dp.toPx(), origin)
}
