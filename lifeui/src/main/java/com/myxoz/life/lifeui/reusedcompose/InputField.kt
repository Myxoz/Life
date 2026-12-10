package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle


@Composable
fun InputField(
    defaultValue: String?,
    placeholder: String,
    focusRequester: FocusRequester?=null,
    onImeAction: (()-> ImeActionClicked)?=null,
    multiline: Boolean = false,
    background: Color = Theme.secondaryContainer,
    visualTransformation: VisualTransformation? = null,
    keyboardType: KeyboardType? = null,
    onChange: (String)->Unit
){
    var value by remember(defaultValue, placeholder) {
        mutableStateOf(defaultValue?:"")
    }
    val focusManager = LocalFocusManager.current
    TextField(
        value,
        {
            value = it
            onChange(it)
        },
        Modifier
            .let{ if(focusRequester!=null) it.focusRequester(focusRequester) else it }
            .fillMaxWidth(),
        textStyle = TypoStyle(Theme.primary, FontSize.LARGE),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedContainerColor = background,
            unfocusedContainerColor = background,
            cursorColor = Theme.primary,
        ),
        singleLine = !multiline,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done, keyboardType = keyboardType ?: KeyboardType.Unspecified),
        keyboardActions = KeyboardActions{
            if(onImeAction!=null) {
                val imeAction = onImeAction()
                if(imeAction.clearField) {
                    value = ""; onChange("")}
                if(imeAction.unfocusField) focusManager.clearFocus()
            } else {
                focusManager.clearFocus()
            }
        },
        visualTransformation = visualTransformation ?: VisualTransformation.None,
        shape = RoundedCornerShape(10.dp),
        placeholder = {
            Text(placeholder, style = TypoStyle(Theme.secondary, FontSize.LARGE))
        }
    )
}

data class ImeActionClicked(val unfocusField: Boolean, val clearField: Boolean)
