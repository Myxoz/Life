package com.myxoz.life.calendar.fullscreenevent

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.ArrowDirection
import com.myxoz.life.lifeui.reusedcompose.drawArrowBehind
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.toPx
import com.myxoz.life.lifeui.theme.FontColor
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyleOld
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.events.additionals.TimedTagLikeContainer
import com.myxoz.life.storage.events.additionals.Vehicle

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VehicleSelection(
    defSelected: List<TimedTagLikeContainer<Vehicle>>,
    setVehiclesTo: (List<TimedTagLikeContainer<Vehicle>>) -> Unit
) {
    val iconHeight = FontSize.MEDIUM.size.toDp()
    val density = LocalDensity.current
    Row(
        Modifier
            .height(IntrinsicSize.Min)
            .padding(end = 20.dp)
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(iconHeight*3)
                .drawArrowBehind(ArrowDirection.Down, iconHeight.toPx(density), Theme.primary)
        )
        Column(Modifier.fillMaxWidth()) {
            TimeBasedTagLikeSelection(Vehicle.entries.toList(), defSelected) {
                setVehiclesTo(it)
            }
            Spacer(Modifier.height(5.dp))
            val context = LocalContext.current
            Row(
                Modifier
                    .clip(CircleShape)
                    .rippleClick{
                        Toast.makeText(context, "Deprecated, move to new version", Toast.LENGTH_SHORT).show()
                    }
                    .border(2.dp, Theme.outlineVariant, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                ,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(painterResource(R.drawable.hvv), "HVV", Modifier.size(FontSize.MEDIUM.size.toDp()), tint = Theme.primary)
                Text("Mit HVV App ermitteln", style = TypoStyleOld(FontColor.PRIMARY, FontSize.MEDIUM))
            }
        }
    }
}
