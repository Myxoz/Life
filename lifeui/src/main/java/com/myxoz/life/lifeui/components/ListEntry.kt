package com.myxoz.life.lifeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.holdToCopy
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

const val LISTENTRYANIMTIONDURATION = 300 // Default Compose Speed
@Composable
fun ListEntry(title: String, icon: Painter, text: @Composable ()->Unit){
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val height = FontSize.LARGE.size.toDp() + 5.dp + FontSize.SMALL.size.toDp()*2 + 4.dp // Text is not exactly fontsize small*2 for two line support
            Box(
                Modifier.height(height),
                contentAlignment = Alignment.Center
            )  {
                Icon(icon, "Icon", Modifier.size(30.dp), tint = Theme.secondary)
            }
            Column(
                Modifier.height(height),
                verticalArrangement = Arrangement.Center
            ) {
                text()
            }
        }
    }
}

@Composable
fun ListEditingField(isEditing: Boolean, displayText: String, subtext: String?, text: String?, placeHolder: String, keyboardType: KeyboardType = KeyboardType.Text, onEdit: (String)->Unit){
    if(isEditing) {
        var hasFocus by remember { mutableStateOf(false) }
        val focusManager = LocalFocusManager.current
        BasicTextField(
            text?:"",
            {
                onEdit(it)
            },
            Modifier
                .onFocusChanged {
                    hasFocus = it.hasFocus
                }
                .fillMaxWidth(),
            textStyle = TypoStyle(Theme.primary, FontSize.LARGE),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
                keyboardType = keyboardType
            ),
            keyboardActions = KeyboardActions{
                focusManager.clearFocus()
            },
            cursorBrush = SolidColor(Theme.primary),
            decorationBox = {
                if(!hasFocus && text?.isBlank()?:true) Text(placeHolder, style = TypoStyle(Theme.secondary, FontSize.LARGE)) else it()
            }
        )
    } else {
        Text(
            displayText,
            modifier = Modifier
                .holdToCopy(displayText.takeIf { it.isNotBlank() && it != "???" }),
            style = TypoStyle(Theme.primary, FontSize.LARGE),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    Column {
        AnimatedVisibility(
            subtext!=null && !isEditing,
            enter = fadeIn(tween(LISTENTRYANIMTIONDURATION)) + expandVertically(tween(LISTENTRYANIMTIONDURATION)),
            exit = fadeOut(tween(LISTENTRYANIMTIONDURATION)) + shrinkVertically(tween(LISTENTRYANIMTIONDURATION)),
        ) {
            val rememberedText = rememberLastValidNonNull(subtext)
            Spacer(Modifier.height(5.dp))
            Text(rememberedText?:"", style = TypoStyle(Theme.secondary, FontSize.SMALL))
        }
    }
}
