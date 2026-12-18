package com.myxoz.life.lifeui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape
import com.myxoz.life.lifeui.shapes.transformed
import com.myxoz.life.presentation.R

@Composable
fun EditToTickAndDiscard(
    isEditing: Boolean,
    iconSize: Dp,
    padding: Dp = 10.dp,
    save: () -> Unit,
    discard: () -> Unit,
    @DrawableRes editIcon: Int = R.drawable.edit,
    edit: () -> Unit
) {
    val editingAnimationProgress by animateFloatAsState(if(isEditing) 1f else 0f)
    Box(
        Modifier
            .width(iconSize+padding + editingAnimationProgress*(iconSize+padding)),
        contentAlignment = Alignment.CenterEnd
    ) {
        val discardShape = remember {
            MaterialShapes.Ghostish.transformed(Matrix().apply { rotateZ(-90f) })
        }.toShape()
        val morph = remember {
            Morph(
                MaterialShapes.Cookie12Sided,
                MaterialShapes.Ghostish.transformed(Matrix().apply { rotateZ(90f) })
            )
        }
        val path = remember(editingAnimationProgress) {
            morph.toPath(editingAnimationProgress).asComposePath()
        }
        val shape = path.toShape()
        Box(
            Modifier
                .offset(x = -editingAnimationProgress*(iconSize+padding))
                .alpha(editingAnimationProgress)
                .size(iconSize+padding)
                .background(Theme.secondaryContainer, discardShape)
                .clip(discardShape)
                .rippleClick{
                    discard()
                }
                .padding(padding)
        ) {
            Icon(painterResource(R.drawable.close), "Discard", Modifier.fillMaxSize(), Theme.onSecondaryContainer)
        }
        Box(
            Modifier
                .size(iconSize+padding)
                .background(Theme.primaryContainer, shape)
                .clip(shape)
                .rippleClick{
                    if(!isEditing) edit() else save()
                }
                .padding(padding)
        ) {
            androidx.compose.animation.AnimatedVisibility(
                !isEditing,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                Icon(painterResource(editIcon), "Edit", Modifier.fillMaxSize(), Theme.onSecondaryContainer)
            }
            androidx.compose.animation.AnimatedVisibility(
                isEditing,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                Icon(painterResource(R.drawable.tick), "Save", Modifier.fillMaxSize(), Theme.onSecondaryContainer)
            }
        }
    }
    BackHandler(isEditing){
        discard()
    }
}
