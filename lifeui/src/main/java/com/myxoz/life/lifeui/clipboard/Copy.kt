package com.myxoz.life.lifeui.clipboard

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard

suspend fun Clipboard.copy(text: String) {
    setClipEntry(ClipEntry(ClipData.newPlainText(text, text)))
}

