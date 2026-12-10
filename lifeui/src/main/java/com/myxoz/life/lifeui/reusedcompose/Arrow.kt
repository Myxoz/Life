package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

enum class ArrowDirection {
    Up, Right, Down, Left
}
fun Modifier.drawArrowBehind(direction: ArrowDirection, arrowWidth: Float, color: Color) = this.drawWithCache{
    val width = this.size.width
    val height = this.size.height
    val pointerSize = arrowWidth/1.5f
    val strokeWidth = arrowWidth/3f
    val components = when(direction){
        ArrowDirection.Up -> arrayOf(width/2 to height-strokeWidth, width/2 to strokeWidth, -pointerSize to pointerSize)
        ArrowDirection.Right -> arrayOf(strokeWidth to height/2, width-strokeWidth to height/2, -pointerSize to -pointerSize)
        ArrowDirection.Down -> arrayOf(width/2 to strokeWidth, width/2 to height-strokeWidth, pointerSize to -pointerSize)
        ArrowDirection.Left -> arrayOf(strokeWidth-width to height/2, strokeWidth to height/2, pointerSize to pointerSize)
    }
    onDrawBehind {
        drawLine(
            color,
            Offset(components[0].first, components[0].second),
            Offset(components[1].first, components[1].second),
            strokeWidth,
            StrokeCap.Round
        )
        drawLine(
            color,
            Offset(components[1].first+components[2].first, components[1].second+components[2].second),
            Offset(components[1].first, components[1].second),
            strokeWidth,
            StrokeCap.Round
        )
        drawLine(
            color,
            Offset(
                components[1].first+(if(components[2].first == components[2].second) components[2].first else -components[2].first),
                components[1].second+(if(components[2].first == components[2].second) -components[2].second else components[2].second)
            ),
            Offset(components[1].first, components[1].second),
            strokeWidth,
            StrokeCap.Round
        )
    }
}
