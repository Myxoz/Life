package com.myxoz.life.lifeui.modifiers

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Appies a gradient to the container with the specified height of innerPadding. Always apply *before* the [androidx.compose.foundation.verticalScroll] */
fun Modifier.edgeToEdgeGradient(color: Color, innerPadding: PaddingValues): Modifier {
    val topPadding = innerPadding.calculateTopPadding()
    val bottomPadding = innerPadding.calculateBottomPadding()

    return this.drawWithContent {
        // Draw the content first
        drawContent()
        // Top gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(color, Color.Transparent),
                startY = 0f,
                endY = topPadding.toPx()
            ),
            size = Size(size.width, topPadding.toPx())
        )

        // Bottom gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, color),
                startY = size.height - bottomPadding.toPx(),
                endY = size.height
            ),
            topLeft = Offset(0f, size.height - bottomPadding.toPx()),
            size = Size(size.width, bottomPadding.toPx())
        )
    }
}
