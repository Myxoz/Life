package com.myxoz.life.person.contactslist

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.net.toUri
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.modifiers.SCREENMAXWIDTH
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.dpWidth
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalVerticalCornerRadius
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.Companion.formattable
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.PersonPlatformDetails
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun PersonRenderer(
    contact: AnyContact,
    isFirst: Boolean,
    isLast: Boolean,
    contactsApplicationState: ContactsApplicationState
) {
    val settings = LocalSettings.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val nav = LocalNavigation.current
    val screenWidth = LocalWindowInfo.current.dpWidth

    val shape = rememberAsymmetricalVerticalCornerRadius(isFirst, isLast, 40, true)
    val offsetX = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    val swipedRight = offsetX.value > 0
    val platform = if(!swipedRight) contact.orderedSocialEventPlatforms().getOrNull(0) else null
    var snapTo by remember { mutableStateOf(true) }
    val dragThreshold = .8 /* Personal preference */ * with(LocalDensity.current) {
        min(screenWidth * .95f, SCREENMAXWIDTH).toPx()
    } / 2
    val screenWidthPx = LocalWindowInfo.current.containerSize.width
    Box(
        Modifier
            .setMaxTabletWidth()
            .padding(vertical = 1.dp)
            .draggable(
                rememberDraggableState {
                    if(
                        (offsetX.value > -dragThreshold && offsetX.value + it < -dragThreshold) ||
                        (offsetX.value < dragThreshold && offsetX.value + it > dragThreshold)
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    }
                    coroutineScope.launch {
                        if(snapTo) offsetX.snapTo(offsetX.value + it)
                    }
                },
                Orientation.Horizontal,
                onDragStarted = {
                    snapTo = true
                },
                onDragStopped = {
                    snapTo = false
                    if (swipedRight) {
                        if (offsetX.value > dragThreshold && contact.number != null) {
                            val number = ("tel:" + contact.number).toUri()
                            val intent =
                                Intent(if (settings.hasAssured(Feature.CallFromLife)) Intent.ACTION_CALL else Intent.ACTION_DIAL)
                            intent.setData(number)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                            delay(1.seconds)
                        }
                    } else {
                        if (offsetX.value < -dragThreshold && platform != null) {
                            val formatPlatform = platform.platform.formattable()
                            val details = PersonPlatformDetails.of(contact.number, platform)
                            formatPlatform.openApp(details, contactsApplicationState.platformOpener)
                            delay(1.seconds)
                        }
                    }
                    offsetX.animateTo(targetValue = 0f)
                }
            )
    ) {
        Row(
            Modifier
                .matchParentSize()
                .background(
                    if (offsetX.value == 0f) Theme.surfaceContainerHigh else if (swipedRight) if (contact.number != null) OldColors.Transactions.PLUS else Theme.primary else platform?.platform?.formattable()?.color
                        ?: Theme.primary, shape
                )
                .padding(horizontal = 10.dp)
            ,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, if(swipedRight) Alignment.Start else Alignment.End)
        ){
            val fontSize = FontSize.LARGE.size
            if(swipedRight) {
                val hasPhone = contact.number!=null
                Icon(painterResource(if(hasPhone) com.myxoz.life.presentation.R.drawable.phone else R.drawable.close), "Call",
                    Modifier.size(fontSize.toDp()), Theme.background)
                Text(if(hasPhone) "Anrufen" else "Keine Nummer hinterlegt", style = TextStyle.Default.copy(color = Theme.background, fontSize = fontSize))
            } else {
                Icon(painterResource(platform?.platform?.formattable()?.icon?: R.drawable.close), "Call",
                    Modifier.size(fontSize.toDp()), Theme.background)
                Text(platform?.platform?.formattable()?.fullName?:"Keine Platform", style = TextStyle.Default.copy(color = Theme.background, fontSize = fontSize))
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .alpha(
                    1 - (abs(offsetX.value) / screenWidthPx * 2).coerceIn(
                        0f,
                        1f
                    )
                )
                .background(Theme.surfaceContainerHigh, shape)
        ) {
            Row(
                Modifier
                    .clip(shape)
                    .fillMaxWidth()
                    .rippleClick {
                        contactsApplicationState.clickedOn(contact, nav)
                    }
                    .padding(vertical = 12.dp, horizontal = 12.dp)
                ,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val fontSize = FontSize.LARGE.size.toDp()
                Row(
                    Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        contact.name,
                        Modifier,
                        style = TypoStyle(Theme.primary, FontSize.LARGE)
                    )
                    val showIcons by contactsApplicationState.showIcons.collectAsState()
                    if(!showIcons) return@Row
                    val textSize = FontSize.LARGE.size.toDp()
                    val icons by remember {
                        derivedStateOf {
                            val additionalIcons = when (contact) {
                                is AnyContact.LifePerson -> {
                                    val person = contact.personSyncable
                                    listOfNotNull(
                                        person.home?.let { R.drawable.house },
                                        person.iban?.let { R.drawable.pay_with_card },
                                        person.phoneNumber?.let { R.drawable.phone },
                                        person.fullName?.let { com.myxoz.life.person.R.drawable.id_card },
                                        person.birthday?.let { R.drawable.birthday },
                                    )
                                }

                                is AnyContact.SavedContact -> listOf()
                            }.toMutableList()
                            additionalIcons.addAll(contact.socials.map { it.platform.formattable().icon })
                            additionalIcons
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (i in icons) {
                            Icon(painterResource(i), null,
                                Modifier.size(textSize * .8f), tint = Theme.secondary.copy(.35f))
                        }
                    }
                }
                when(contact) {
                    is AnyContact.LifePerson -> {
                        val isFavorite by contactsApplicationState.isFavorite(contact.personSyncable.id).collectAsState()
                        Box(
                            Modifier.size(fontSize)
                                .background(
                                    if (isFavorite == true) Theme.primary else Theme.primary.copy(.2f),
                                    MaterialShapes.Flower.toShape()
                                )
                                .clip(CircleShape)
                                .rippleClick {
                                    coroutineScope.launch {
                                        when(val fav = isFavorite) {
                                            true -> contactsApplicationState.removePersonFromFavoriteContacts(contact.personSyncable)
                                            false -> contactsApplicationState.addPersonToFavoriteContacts(contact.personSyncable)
                                            else -> { /* no-op, not yet loaded */ }
                                        }
                                    }
                                }
                        )
                    }
                    is AnyContact.SavedContact -> {
                        Box(
                            Modifier.size(fontSize)
                                .clip(CircleShape)
                                .rippleClick {
                                    coroutineScope.launch {
                                        contactsApplicationState.createNewContact(contact.name, contact.socials, contact.number)
                                    }
                                }
                        ) {
                            Icon(painterResource(R.drawable.add), "New", Modifier.fillMaxSize(), Theme.primary)
                        }
                    }
                }
            }
        }
    }
}