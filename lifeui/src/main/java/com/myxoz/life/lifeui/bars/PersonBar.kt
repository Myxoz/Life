package com.myxoz.life.lifeui.bars

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.filteredWith
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.Chip
import com.myxoz.life.lifeui.reusedcompose.ImeActionClicked
import com.myxoz.life.lifeui.reusedcompose.InputField
import com.myxoz.life.lifeui.reusedcompose.RowChip
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonBar(
    peopleCollector: PeopleProvider,
    defaultSelectedPeople: Set<Long>,
    defaultMore: Boolean,
    isMoreEvent: Boolean,
    updateEvent: (Set<Long>, Boolean)->Unit
) {
    val nav = LocalNavigation.current
    val allPeople by peopleCollector.allPeopleFlow.collectAsState(listOf())
    var selectedPeople = remember { defaultSelectedPeople }
    var more by remember { mutableStateOf(if(isMoreEvent) defaultMore else false) }
    var search: String? by remember {
        mutableStateOf(null)
    }
    val leftItems by remember {
        derivedStateOf {
            val people = allPeople.filter {
                !selectedPeople.contains(it.id)
            }
            val search = search
            if(search != null)
                people.filteredWith(search, {it.fullName?:""}){it.name}
            else
                people
        }
    }
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            selectedPeople.forEach { person ->
                val decPerson = allPeople.firstOrNull { it.id == person }
                Chip({
                    selectedPeople = selectedPeople - person
                    updateEvent(selectedPeople, more)
                }) {
                    Text(
                        decPerson?.name ?: "NULL",
                        style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL)
                    )
                }
            }
            if(isMoreEvent)
                Chip({
                    more = !more
                    updateEvent(selectedPeople, more)
                }) {
                    Text(
                        "+ weitere",
                        style = TypoStyle(
                            if (more) Theme.onSecondaryContainer else Theme.outline,
                            FontSize.SMALL
                        )
                    )
                }
        }
        Row(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Chip({
                nav.navigate(NavPath.Menu.Contacts.List)
            }) {
                Text(
                    "Neu",
                    style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL)
                )
            }
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .weight(1f)
                ,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                leftItems.forEachIndexed { i, person ->
                    RowChip ({
                        selectedPeople = selectedPeople + person.id
                        updateEvent(selectedPeople, more)
                    },
                        isFirst = i == 0,
                        isLast = i == leftItems.size - 1
                    ) {
                        Text(
                            person.name,
                            style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL)
                        )
                    }
                }
            }
        }
        InputField(null, "Name", onImeAction = {
            return@InputField if(search!=null) {
                leftItems.getOrNull(0)?.apply { selectedPeople = selectedPeople + id; updateEvent(selectedPeople, more) }
                ImeActionClicked(false, clearField = true)
            } else {
                ImeActionClicked(true, clearField = false)
            }
        }) {
            search = it.ifEmpty { null }
        }
    }
}
