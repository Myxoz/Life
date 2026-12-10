package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.GMaps
import com.myxoz.life.lifecore.HVV
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.LocationFormatting
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.api.syncables.LocationSyncable
import com.myxoz.life.storage.events.additionals.EventTime

@Composable
internal fun RenderLocation(location: LocationSyncable?, isFrom: Boolean, eventTime: EventTime) {
    val nav = LocalNavigation.current
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(Theme.surfaceContainerHighest, RoundedCornerShape(20))
            .clip(RoundedCornerShape(20))
            .rippleClick{
                nav.navigate(NavPath.Menu.Map(location?.id))
            }
            .padding(20.dp)
    ) {
        if(location == null) return
        Text(
            location.name,
            style = TypoStyle(Theme.primary, FontSize.XLARGE)
        )
        Spacer(Modifier.height(5.dp))
        Text(
            LocationFormatting.formatAddress(location, false),
            style = TypoStyle(Theme.secondary, FontSize.MEDIUM)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            LocationFormatting.toDisplayableCoords(location),
            style = TypoStyle(Theme.secondary, FontSize.SMALLM)
        )
        Spacer(Modifier.height(15.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .background(Theme.primaryContainer, CircleShape)
                    .clip(CircleShape)
                    .rippleClick {
                        HVV.openHVV(
                            context,
                            if(isFrom) location else null,
                            if(isFrom) null else location,
                            eventTime,
                            isFrom
                        )
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    10.dp,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.hvv),
                    "HVV",
                    Modifier.height(FontSize.LARGE.size.toDp()),
                    Theme.onPrimaryContainer
                )
                Text(
                    "HVV App",
                    style = TypoStyle(Theme.onPrimaryContainer, FontSize.MEDIUM)
                )
            }
            Row(
                Modifier
                    .weight(1f)
                    .background(Theme.primaryContainer, CircleShape)
                    .clip(CircleShape)
                    .rippleClick {
                        GMaps.openInGoogleMaps(context, location)
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    10.dp,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.gmaps),
                    "Maps",
                    Modifier.height(FontSize.LARGE.size.toDp()),
                    Theme.onPrimaryContainer
                )
                Text(
                    "Google Maps",
                    style = TypoStyle(Theme.onPrimaryContainer, FontSize.MEDIUM)
                )
            }
        }
    }
}
