package com.myxoz.life.lifeui.bars

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.components.Chip
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.storage.events.additionals.TagLike
import com.myxoz.life.storage.events.additionals.TimedTagLikeContainer
import com.myxoz.life.storage.events.additionals.Vehicle

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun <T: TagLike> TimedTagLikeBar(tags: List<TimedTagLikeContainer<T>>, onClick: ((T)->Unit)? = null){
    val size = FontSize.MEDIUM.size.toDp()
    FlowRow {
        tags.forEach {
            Box(
                Modifier.padding(2.dp)
                // Due to weirdness with vertical arrangement: last item ommited
            ) {
                Chip(
                    {
                        onClick?.invoke(it.type)
                    },
                    spacing = 5.dp
                ) {
                    Icon(
                        painterResource(it.type.asFormattable().drawable),
                        null,
                        Modifier.run {
                            if (it.type == Vehicle.Bus) width(2f * size).height(
                                size
                            ) else size(size)
                        },
                        Theme.onSecondaryContainer
                    )
                    Text(
                        it.duration.formatDuration(true),
                        style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM)
                    )
                }
            }
        }
    }
}
