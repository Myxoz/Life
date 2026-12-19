package com.myxoz.life.lifeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.combinedRippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape
import com.myxoz.life.lifeui.theme.FontSize

val BOTTOMSEARCHBARHEIGHT = 56.dp + 5.dp * 2 + 15.dp
@Composable
fun BottomSearchBar(bg: Color, bottomPadding: Dp, onChange: (String)->Unit, icon: Painter? = null, onHold: (() -> Unit)? = null, defaltValue: String? = null, onClick: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(15.dp)
                .background(Brush.verticalGradient(
                    listOf(Color.Transparent, bg.copy(alpha = .5f)),
                ))
        )
        Box(
            Modifier
                .fillMaxWidth()
                .background(bg.copy(alpha = .5f))
                .padding(vertical = 5.dp)
            ,
            Alignment.BottomCenter
        ) {
            Row(
                Modifier
                    .fillMaxWidth(.95f)
                    .padding(bottom = bottomPadding)
                ,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .border(1.dp, Theme.primary, CircleShape)
                        .background(Theme.surfaceContainerHighest, CircleShape)
                ) {
                    InputField(
                        defaltValue,
                        "Suchen",
                        background = Color.Transparent,
                        onChange = onChange
                    )
                }
                icon?.let { icon ->
                    val lineHeight = FontSize.LARGE.size.toDp() + 16.dp  * 2 /* TextFieldPadding * 2 */
                    val shape = MaterialShapes.Cookie12Sided.toShape()
                    Box(
                        Modifier
                            .size(lineHeight)
                            .clip(shape)
                            .background(Theme.primary)
                            .combinedRippleClick(
                                onHold,
                                onClick != null && onHold != null
                            ) {
                                onClick?.invoke()
                            }
                    ) {
                        Icon(icon, "New", Modifier.fillMaxSize(), Theme.onPrimary)
                    }
                }
            }
        }
    }
}