package com.myxoz.life.lifeui.modifiers

import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import com.myxoz.life.lifeui.clipboard.copy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun Modifier.holdToCopy(text: String?, coroutineScope: CoroutineScope? = null, click: ()->Unit = {}): Modifier {
    val clipboard = LocalClipboard.current
    val coroutineScope = coroutineScope ?: rememberCoroutineScope()
    return this.combinedClickable(null, null, onLongClick = {
        if(text == null) return@combinedClickable
        coroutineScope.launch {
            clipboard.copy(text)
        }
    }, onClick = click)
}

