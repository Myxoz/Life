package com.myxoz.life.streak

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import kotlin.math.max

// Fully Vibe-Coded... Famous last words. Man, can ChatGPT not just do its job?
@Composable
fun LayeredCircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color,
    trackColor: Color,
    strokeWidth: Dp,
    trackStrokeWidth: Dp,
) {
    val coercedProgress = progress.coerceIn(0f, 1f)

    val density = LocalDensity.current
    val stroke = with(density) {
        Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
    }
    val trackStroke = with(density) {
        Stroke(width = trackStrokeWidth.toPx(), cap = StrokeCap.Round)
    }

    Canvas(modifier) {
        val startAngle = 270f
        val sweep = coercedProgress * 360f
        val maxRadius = max(stroke.width, trackStroke.width)

        drawCircularArc(
            maxRadius - trackStroke.width,
            0f,
            360f,
            trackColor,
            trackStroke
        )

        drawCircularArc(
            maxRadius - stroke.width,
            startAngle,
            sweep,
            color,
            stroke
        )
    }
}

private fun DrawScope.drawCircularArc(
    paddingToBounds: Float,
    startAngle: Float,
    sweep: Float,
    color: Color,
    stroke: Stroke,
) {
    val diameterOffset = stroke.width / 2
    val arcSize = size.minDimension - 2 * diameterOffset

    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(diameterOffset + paddingToBounds / 2, diameterOffset + paddingToBounds / 2),
        size = Size(arcSize - paddingToBounds, arcSize - paddingToBounds),
        style = stroke
    )
}
