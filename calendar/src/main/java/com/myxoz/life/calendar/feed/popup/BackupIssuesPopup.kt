package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.clipboard.copy
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValid
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.storage.api.API
import kotlinx.coroutines.launch

@Composable
internal fun BackupIssuesPopup(homePopupAggregator: HomePopupAggregator){
    val lastApiResp by homePopupAggregator.lastAPIResponse.collectAsState()
    var ignore by remember { mutableStateOf(false) }
    val nav = LocalNavigation.current
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    LiffyPopup(
        // Only handles server responses not offline / connection problems
        !ignore && lastApiResp is API.SyncingResponse.FAILED,
        "Aua!",
        "Der Server hat unverarbeitbar geantwortet. Du kannst entweder die " +
                "Serversynchronisation ausschalten oder das serverseitige Problem beheben.",
        {ignore = true},
        {
            nav.navigate(NavPath.Menu.More.Settings.Permissions)
        },
        "Berechtigungen"
    ) {
        val lastAPIResp = rememberLastValid(lastApiResp) { it as? API.SyncingResponse.FAILED }
        Spacer(Modifier.height(10.dp))
        Text("Serverantwort:", style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        Text(lastAPIResp?.reason ?:"", style = TypoStyle(Theme.secondary, FontSize.LARGE))
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier
                .background(Theme.primary, CircleShape)
                .clip(CircleShape)
                .rippleClick{
                    coroutineScope.launch {
                        clipboard.copy(homePopupAggregator.getBase64Public())
                    }
                }
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text("Publickey kopieren", style = TypoStyle(Theme.onPrimary, FontSize.MEDIUM))
        }
        Spacer(Modifier)
    }
}