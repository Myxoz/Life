package com.myxoz.life.person.contactslist

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.components.BOTTOMSEARCHBARHEIGHT
import com.myxoz.life.lifeui.components.BottomSearchBar
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.person.contactslist.AnyContact.Companion.contactSearch
import com.myxoz.life.presentation.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ContactsFeed(contactsApplicationState: ContactsApplicationState) {
    val innerPadding = windowPadding
    Box(
        Modifier
            .background(Theme.background)
            .fillMaxSize()
        ,
        Alignment.BottomCenter
    ) {
        var search by remember { mutableStateOf("") }
        val context = LocalContext.current
        Column(
            Modifier
                .fillMaxHeight()
            ,
            verticalArrangement = Arrangement.Bottom
        ) {
            val settings = LocalSettings.current
            val lifeContacts by contactsApplicationState.lifeContacts.collectAsState()
            val deviceContacts by contactsApplicationState.allSortedDeviceContacts.collectAsState()
            val favoriteIds by contactsApplicationState.favoritePeople.collectAsState()
            LaunchedEffect(Unit) {
                if(settings.hasAssured(Feature.AddNewPerson)) withContext(Dispatchers.IO){
                     contactsApplicationState.requestRefetchDeviceContacts()
                }
            }
            val filteredLifeContacts by remember {
                derivedStateOf { lifeContacts.contactSearch(search) }
            }
            val filteredDeviceContacts by remember {
                derivedStateOf { deviceContacts.contactSearch(search) }
            }
            val favoriteContacts by remember {
                derivedStateOf {
                    lifeContacts.filter { favoriteIds.contains(it.personSyncable.id) }.contactSearch(search)
                }
            }
            val lettered by remember {
                derivedStateOf {
                    buildMap {
                        val allNonFavorite = filteredLifeContacts.filter { !favoriteIds.contains(it.personSyncable.id)}
                        for(person in allNonFavorite) {
                            val startsWith = person.personSyncable.name.firstOrNull()?.lowercaseChar()
                            val letter = ContactsApplicationState.letterRenderOrder.firstOrNull { it == startsWith } ?: ContactsApplicationState.ANYCHAR
                            computeIfAbsent(letter) { mutableListOf() }.add(person)
                        }
                    }
                }
            }
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .edgeToEdgeGradient(Theme.background, innerPadding)
                ,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                reverseLayout = true
            ) {
                //  End due to reverse layout
                item {
                    Spacer(Modifier.height(innerPadding.calculateBottomPadding() + BOTTOMSEARCHBARHEIGHT))
                }
                RenderItems(favoriteContacts, contactsApplicationState, "Favoriten", true)
                for(letter in ContactsApplicationState.letterRenderOrder) {
                    RenderItems(lettered[letter] ?: continue, contactsApplicationState, letter.uppercase())
                }
                RenderItems(filteredDeviceContacts, contactsApplicationState, "Kontakte")
            }
        }
        val coroutineScope = rememberCoroutineScope()
        Box(
            Modifier
                .setMaxTabletWidth()
        ) {
            BottomSearchBar(
                Theme.background,
                innerPadding.calculateBottomPadding(),
                {search = it},
                painterResource(R.drawable.add),
                {
                    if (search.isNotBlank()) {
                        coroutineScope.launch {
                            contactsApplicationState.createNewContact(search, setOf(), null)
                            Toast.makeText(context, "Erstellt!", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(context, "Gib einen Namen ein", Toast.LENGTH_LONG).show()
                    }
                },
            ) {
                Toast.makeText(context, "Halte gedrückt zum erstellen", Toast.LENGTH_LONG).show()
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(innerPadding)
                .padding(10.dp)
                .background(Theme.secondaryContainer, CircleShape)
                .border(1.dp, Theme.outline, CircleShape)
                .clip(CircleShape)
                .rippleClick {
                    contactsApplicationState.showIcons.value = !contactsApplicationState.showIcons.value
                }
                .padding(10.dp)
        ) {
            val visible by contactsApplicationState.showIcons.collectAsState()
            Icon(
                painterResource(if (visible) com.myxoz.life.person.R.drawable.visible else com.myxoz.life.person.R.drawable.visible_off),
                "Toggle Icons",
                Modifier.size(20.dp),
                Theme.onSecondaryContainer
            )
        }
    }
}

private fun LazyListScope.RenderItems(items: List<AnyContact>, contactRepo: ContactsApplicationState, title: String, bold: Boolean = false) {
    items(items, {it.identifier}) { contact ->
        PersonRenderer(contact, contact == items.firstOrNull(), contact == items.lastOrNull(), contactRepo)
    }
    ContactListItemHeader(title, bold)
}