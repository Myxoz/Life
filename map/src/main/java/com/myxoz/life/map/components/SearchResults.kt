package com.myxoz.life.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.map.LocationDisplayable

@Composable
internal fun SearchResults(results: List<LocationDisplayable>?, onClick: (LocationDisplayable) -> Unit, startSearching: ()-> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (results.isNullOrEmpty())
                    Modifier.border(1.dp, Theme.outlineVariant, RoundedCornerShape(15.dp))
                else
                    Modifier.background(Theme.surfaceContainerHigh, RoundedCornerShape(15.dp))
            )
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(results.isNullOrEmpty()) {
            if(results == null) {
                Text(
                    "Suchen",
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .rippleClick(run = startSearching)
                        .padding(vertical = 10.dp)
                    ,
                    style = TypoStyle(Theme.secondary, FontSize.LARGE),
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    "Keine Ergebnisse",
                    Modifier
                        .padding(vertical = 15.dp)
                        .fillMaxWidth(),
                    style = TypoStyle(Theme.secondary, FontSize.LARGE).copy(fontStyle = FontStyle.Italic),
                    textAlign = TextAlign.Center
                )
            }
        }
        results?.forEach {
            RenderLocationListItem(it) { onClick(it) }
        }
    }
}

