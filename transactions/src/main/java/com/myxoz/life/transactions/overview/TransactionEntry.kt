package com.myxoz.life.transactions.overview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
internal fun TransactionEntry(title: String, value: String) {
    Column {
        Text(title, style = TypoStyle(Theme.primary, FontSize.LARGE))
        Text(value, style = TypoStyle(Theme.secondary, FontSize.MEDIUM), modifier = Modifier.padding(top = 5.dp))
    }
}

