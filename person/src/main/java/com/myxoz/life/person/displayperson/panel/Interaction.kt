package com.myxoz.life.person.displayperson.panel

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.myxoz.life.core.minus
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.time.updatingMinute
import com.myxoz.life.person.R
import com.myxoz.life.person.displayperson.ProfileInfoModel
import com.myxoz.life.presentation.calendar.DigSocPlatformFormatting.Companion.formattable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.events.DigSocEvent
import java.time.Instant

@Composable
internal fun FlowRowScope.LastAndNextInteracted(profileInfoModel: ProfileInfoModel) {
    val nav = LocalNavigation.current
    val lastInteraction by profileInfoModel.lastInteraction.collectAsState()
    val nextInteraction by profileInfoModel.nextInteraction.collectAsState()
    ContactInteraction(
        "Zuletzt interagiert",
        lastInteraction?.raw?.eventTime?.end,
        lastInteraction?.icon,
    ) {
        nav.navigate(NavPath.FullScreenSyncable(FullScreenable.Event(lastInteraction?.id ?: return@ContactInteraction)))
    }
    ContactInteraction(
        "Nächste Interaktion",
        nextInteraction?.raw?.eventTime?.start,
        nextInteraction?.icon,
    ) {
        nav.navigate(NavPath.FullScreenSyncable(FullScreenable.Event(nextInteraction?.id ?: return@ContactInteraction)))
    }
}
private val SyncedEvent.icon
    get() = (raw as? DigSocEvent)?.digSocEntries?.maxByOrNull { c -> c.duration }?.type?.formattable()?.drawable ?: R.drawable.met

@Composable
private fun FlowRowScope.ContactInteraction(title: String, timestamp: Instant?, @DrawableRes icon: Int?, onclick: ()->Unit) {
    timestamp ?: return; icon ?: return
    val minuteFlow by updatingMinute()
    val content = ProfileInfoModel.formatTime(timestamp - minuteFlow)
    FlowRowItem(title, icon, content, onClick = onclick)
}