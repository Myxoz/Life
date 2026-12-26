package com.myxoz.life.alarm.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
fun ColumnScope.AlarmItem(title: String, content: @Composable ()->Unit) {
    Row(
        Modifier
            .setMaxTabletWidth()
        ,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment =  Alignment.CenterVertically
    ) {
        Text(title, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        content()
    }
}