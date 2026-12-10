package com.myxoz.life.dayoverview.overview

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.DateHolder
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.time.formatToDate

@Composable
internal fun DateText(dateHolder: DateHolder, prefix: String? = null) {
    val date by dateHolder.date.collectAsState()
    val dateString = date.formatToDate()
    Text(
        if(prefix != null) "$prefix $dateString" else dateString,
        style = TypoStyle(Theme.primary, FontSize.XLARGE, FontFamily.Display).copy(
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(top = windowPadding.calculateTopPadding() + 10.dp, bottom = 10.dp)
    )
}
