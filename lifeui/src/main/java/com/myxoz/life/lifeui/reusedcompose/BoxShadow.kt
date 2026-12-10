package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.boxShadow(
    color: Color = Color.Black,
    alpha: Float = 1f,
    blur: Dp = 0.dp,
    spread: Dp = 0.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    shape: Shape
): Modifier = this
    .graphicsLayer { clip = false } // essential for shadow blur
    .drawBehind {
        val blurPx = blur.toPx()
        val spreadPx = spread.toPx()
        val offsetXPx = offsetX.toPx()
        val offsetYPx = offsetY.toPx()

        // Create outline from shape with spread applied (scale the outline)
        val spreadSize = Size(
            size.width + spreadPx * 2,
            size.height + spreadPx * 2
        )
        val spreadOutline = if (spreadPx != 0f) {
            // Scale the original shape to the spread size
            shape.createOutline(spreadSize, layoutDirection, this)
        } else {
            shape.createOutline(size, layoutDirection, this)
        }

        val paint = Paint().apply {
            asFrameworkPaint().apply {
                // Transparent fill – only the shadow will be visible
                this.color = Color.Transparent.toArgb()
                setShadowLayer(blurPx, offsetXPx, offsetYPx, color.copy(alpha = alpha).toArgb())
            }
        }

        drawIntoCanvas { canvas ->
            canvas.save()
            if (spreadPx != 0f) {
                // Translate to keep the spread shape centered
                canvas.translate(-spreadPx, -spreadPx)
            }
            when (spreadOutline) {
                is Outline.Rectangle -> canvas.drawRect(spreadOutline.rect, paint)
                is Outline.Rounded ->  {
                    val r = spreadOutline.roundRect
                    canvas.drawRoundRect(
                        left = r.left,
                        top = r.top,
                        right = r.right,
                        bottom = r.bottom,
                        radiusX = r.topLeftCornerRadius.x,
                        radiusY = r.topLeftCornerRadius.y,
                        paint = paint
                    )
                }
                is Outline.Generic -> canvas.drawPath(spreadOutline.path, paint)
            }
            canvas.restore()
        }
    }
