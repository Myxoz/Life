package com.myxoz.life.vsc.commits

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
internal fun RowScope.AddDelItem(text: String, value: Int, color: Color){
    Column(
        Modifier
            .weight(1f)
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        Text(value.toString(), color = color, fontSize = FontSize.XXLARGE.size, fontFamily = FontFamily.Display.family)
    }
}
