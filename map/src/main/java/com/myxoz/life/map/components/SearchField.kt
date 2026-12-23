package com.myxoz.life.map.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.map.MapApplicationState
import com.myxoz.life.map.MapDisplayState
import kotlinx.coroutines.launch

@Composable
internal fun SearchField(mapApplicationState: MapApplicationState, startScreen: MapDisplayState.SearchPage, onSubmit: suspend ()->Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp)
        ,
        contentAlignment = Alignment.Center
    ) {
        var hasFocus by remember { mutableStateOf(false) }
        val focusManager = LocalFocusManager.current
        val focusRequester = remember { FocusRequester() }
        val isFieldEnabled = mapApplicationState.sheetState.state != ThreeStateBottomSheetState.SheetValue.Collapsed
        val coroutineScope = rememberCoroutineScope()

        BackHandler(startScreen.inputQuery != "") {
            focusManager.clearFocus()
            startScreen.inputQuery = ""
        }
        BasicTextField(
            startScreen.inputQuery,
            { text ->
                startScreen.inputQuery = text
                startScreen.onlineSearchResults = null
            },
            Modifier
                .padding(vertical = 5.dp)
                .background(Theme.surfaceContainerHighest, RoundedCornerShape(10.dp))
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .focusRequester(focusRequester)
                .onFocusChanged {
                    hasFocus = it.hasFocus || it.isFocused || it.isCaptured
                }
                .rippleClick {
                    coroutineScope.launch {
                        mapApplicationState.sheetState.expandTo(ThreeStateBottomSheetState.SheetValue.Partial)
                        focusRequester.requestFocus()
                    }
                }
                .padding(horizontal = 15.dp, vertical = 10.dp)
            ,
            textStyle = TypoStyle(Theme.primary, FontSize.LARGE),
            cursorBrush = SolidColor(Theme.primary),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions {
                coroutineScope.launch {
                    onSubmit()
                }
            },
            enabled = isFieldEnabled
        ) { innerTextField ->
            if(hasFocus || startScreen.inputQuery != "") {
                innerTextField()
            } else{
                Text(
                    "Suchen",
                    style = TypoStyle(Theme.secondary, FontSize.LARGE),
                )
            }
        }
    }
}
