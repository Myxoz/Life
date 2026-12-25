package com.myxoz.life.calendar.fullscreenevent.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.filteredWith
import com.myxoz.life.core.matchesNormalized
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.components.ImeActionClicked
import com.myxoz.life.lifeui.components.InputField
import com.myxoz.life.lifeui.components.RowChip
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.calendar.EventTagFormatting.Companion.formattable
import com.myxoz.life.storage.events.additionals.EventTag

@Composable
internal fun TagsBar(ev: Set<EventTag>, updateEvent: (Set<EventTag>)->Unit){
    val tagsHeight = FontSize.SMALL.size.toDp() + 2.dp
    val selectedTags = remember { ev.toMutableStateList() }
    var search: String? by remember {
        mutableStateOf(null)
    }
    val allEventTags = EventTag.entries.filter { it != EventTag.S }
    val leftItems by remember {
        derivedStateOf {
            val tags = allEventTags.filter {
                !selectedTags.contains(it)
            }
            val search = search
            if(search != null)
                tags.filteredWith(search, {it.formattable().searchStrings.joinToString(";")}){it.formattable().displayName}
            else
                tags
        }
    }
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(selectedTags.isNotEmpty()) {
                Row(
                    Modifier
                        .background(Theme.primaryContainer, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    selectedTags.forEach {
                        Icon(
                            painterResource(it.formattable().drawable),
                            it.formattable().displayName,
                            modifier = Modifier
                                .height(tagsHeight)
                                .clickable(null, null){
                                    selectedTags.remove(it)
                                    updateEvent(selectedTags.toSet())
                                },
                            tint = Theme.onPrimaryContainer,
                        )
                    }
                }
                Box(
                    Modifier
                        .padding(horizontal = 10.dp)
                        .background(Theme.outlineVariant, CircleShape)
                        .padding(horizontal = 1.dp)
                        .height(20.dp)
                )
            }
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .weight(1f)
                ,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leftItems.forEachIndexed{ i, it ->
                    RowChip ({
                        selectedTags.add(it)
                        updateEvent(selectedTags.toSet())
                    }, spacing = 3.dp, isFirst = i == 0, isLast = i == leftItems.size - 1) {
                        Icon(
                            painterResource(it.formattable().drawable),
                            it.formattable().displayName,
                            modifier = Modifier.height(tagsHeight),
                            tint = Theme.onSecondaryContainer,
                        )
                        val displayString = if(it.formattable().displayName.matchesNormalized(search?:""))
                            it.formattable().displayName
                        else
                            "${it.formattable().displayName} (${it.formattable().searchStrings.toList().filteredWith(search?:"\na", {""}){ l -> l}.firstOrNull() ?:"NULL"})"
                        Text(displayString, style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL))
                    }
                }
            }
        }
        InputField(null, "Tags", onImeAction = {
            return@InputField if(search!=null) {
                when (search) {
                    "xkwreS".removeRange(1..3).reversed() -> { selectedTags.add(EventTag.S); updateEvent(selectedTags.toSet()) }
                    else -> leftItems.getOrNull(0)?.apply { selectedTags.add(this); updateEvent(selectedTags.toSet()) }
                }
                ImeActionClicked(false, clearField = true)
            } else {
                ImeActionClicked(true, clearField = false)
            }
        }) {
            search = it.ifEmpty { null }
        }
    }
}
