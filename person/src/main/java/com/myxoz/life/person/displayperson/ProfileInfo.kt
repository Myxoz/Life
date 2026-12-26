package com.myxoz.life.person.displayperson

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.myxoz.life.lifecore.GMaps
import com.myxoz.life.lifecore.HVV
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.components.Chip
import com.myxoz.life.lifeui.components.LISTENTRYANIMTIONDURATION
import com.myxoz.life.lifeui.components.ListEditingField
import com.myxoz.life.lifeui.components.ListEntry
import com.myxoz.life.lifeui.helper.resolveBank
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.person.AndroidContacts
import com.myxoz.life.person.censorLast
import com.myxoz.life.presentation.LocationFormatting
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.Companion.formattable
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.Companion.orderedSocialEventPlatforms
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting.PersonPlatformDetails
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun ProfileInfo(profileInfoModel: ProfileInfoModel) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val nav = LocalNavigation.current
    val isEditing by profileInfoModel.isEditing.collectAsState()
    val isExtendedFlow by profileInfoModel.isExtended.collectAsState()
    val isExtended = isExtendedFlow || isEditing
    val focusManager = LocalFocusManager.current
    BackHandler(isEditing) {
        profileInfoModel.discardChanges()
        focusManager.clearFocus(true)
    }
    Box{
        Column(
            Modifier
                .background(Theme.surfaceContainerHigh, RoundedCornerShape(20.dp))
                .padding(10.dp),
        ) {
            val inspectedPerson by profileInfoModel.displayPerson.collectAsState()
            val extendProgress by animateFloatAsState(if (isExtended) 1f else 0f, animationSpec = tween(LISTENTRYANIMTIONDURATION))
            val profileEntrySize =
                FontSize.MEDIUM.size.toDp() + 4.dp + 5.dp + FontSize.LARGE.size.toDp() + 5.dp + FontSize.SMALL.size.toDp() * 2 + 4.dp // Two line small  height
            val navigationIconSize = FontSize.MEDIUM.size.toDp()
            val platforms = inspectedPerson?.socials ?: setOf()
            val platformBarHeight = FontSize.MEDIUM.size.toDp() + 10.dp + 4.dp + FontSize.MEDIUM.size.toDp() + 10.dp
            val containerHight by animateDpAsState(
                (
                        if(isExtended)
                            (if(platforms.isNotEmpty() || isEditing) platformBarHeight + 20.dp else 0.dp) +
                                    (if(inspectedPerson?.iban!=null || isEditing) profileEntrySize + 20.dp else 0.dp) +
                                    (if(inspectedPerson?.home!=null && !isEditing) navigationIconSize + 10.dp + 10.dp + 5.dp else (-2).dp) +
                                    20.dp + profileEntrySize /* Location */
                        else
                            0.dp
                        ) +
                        profileEntrySize * 2 + 20.dp
                , animationSpec = tween(LISTENTRYANIMTIONDURATION)
            )
            Column(
                Modifier
                    .height(
                        containerHight
                    )
                    .clip(RectangleShape)
            ) {
                //val iban = "DE18446744073709551615"
                ListEntry(
                    "Bürgerlicher Name",
                    painterResource(com.myxoz.life.person.R.drawable.id_card)
                ) {
                    val displayText = inspectedPerson?.fullName?.let {
                            buildString {
                                val whiteSpaces = it.count { c-> c == ' ' }
                                when(whiteSpaces){
                                    0 -> append(it)
                                    1 -> {
                                        append(it.censorLast(
                                            (it.substringAfterLast(" ").length.minus(1) * (1 - extendProgress)).toInt(),
                                            " "
                                        ))
                                    }
                                    else  -> {
                                        append(it.substringBefore(" "))
                                        val between = " "+it.substringAfter(" ").substringBeforeLast(" ")
                                        val end = it.substringAfterLast(" ")
                                        val totalChars = between.length + end.length - 1
                                        val printedChars = (totalChars * extendProgress).roundToInt()
                                        append(between.take(printedChars))
                                        append(" ${end.take(1)}")
                                        if(printedChars>between.length-1) {
                                            append(end.substring(1).censorLast(end.length - (printedChars-between.length)-1, ""))
                                        }
                                    }
                                }
                            }
                        }
                    ListEditingField(
                        isEditing,
                        displayText ?: "???",
                        null,
                        inspectedPerson?.fullName,
                        "Bürgerlicher Name"
                    ) { text ->
                        profileInfoModel.edit{
                            it.fullName = text
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                ListEntry(
                    "Handynummer",
                    painterResource(R.drawable.phone)
                ) {
                    val formatedPhoneRaw by produceState<Pair<String?, String?>>(null to null, inspectedPerson?.phoneNumber) {
                        val phoneNumber = inspectedPerson?.phoneNumber ?: return@produceState
                        value = profileInfoModel.phoneNumberParser.formatPhoneNumber(phoneNumber) to profileInfoModel.phoneNumberParser.getPhoneInfo(phoneNumber)
                    }
                    val (formatedPhone, phoneInfo) = formatedPhoneRaw
                    val censoredPlaces =
                        if (formatedPhone != null) (formatedPhone.substringAfter(" ").length * (1 - extendProgress)).roundToInt() else 3
                    val fullyFormatedNumber = formatedPhone?.censorLast(censoredPlaces, " •")
                    val settings = LocalSettings.current
                    val savedInContacts by (inspectedPerson?.phoneNumber?.let { phone ->
                        if(settings.hasAssured(Feature.AddNewPerson)) profileInfoModel.getSavedInContacts(phone) else null
                    } ?: MutableStateFlow(null)).collectAsState()
                    val subtext = if (!isExtended) null else phoneInfo
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            Modifier.weight(1f)
                        ) {
                            ListEditingField(
                                isEditing,
                                fullyFormatedNumber ?: "???",
                                subtext,
                                inspectedPerson?.phoneNumber,
                                "Handynummer",
                                KeyboardType.Phone
                            ) { text ->
                                profileInfoModel.edit {
                                    it.phoneNumber = text
                                }
                            }
                        }
                        if(inspectedPerson?.phoneNumber!=null && savedInContacts == false) {
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                painterResource(com.myxoz.life.person.R.drawable.save_contact),
                                "Save contact",
                                Modifier
                                    .clip(CircleShape)
                                    .background(Theme.primaryContainer)
                                    .rippleClick{
                                        AndroidContacts.openSaveContactIntent(context, inspectedPerson?.phoneNumber, inspectedPerson?.name)
                                        coroutineScope.launch {
                                            while(
                                                !profileInfoModel.getSavedInContactsNOW(
                                                    inspectedPerson?.phoneNumber?:return@launch
                                                )
                                            ) {
                                                delay(100.milliseconds)
                                            }
                                        }
                                    }
                                    .padding(7.dp)
                                    .size(20.dp)
                                ,
                                Theme.onPrimaryContainer
                            )
                        }
                    }
                }
                if(inspectedPerson?.iban!=null || isEditing)  {
                    Spacer(Modifier.height(20.dp))
                    ListEntry(
                        "IBAN",
                        painterResource(R.drawable.pay_with_card)
                    ) {
                        val iban by resolveBank(context, profileInfoModel.bankParser, inspectedPerson?.iban)
                        ListEditingField(
                            isEditing,
                            inspectedPerson?.iban?.chunked(4)?.joinToString(" ") ?: "???",
                            iban?.format(),
                            inspectedPerson?.iban,
                            "IBAN"
                        ) { text ->
                            profileInfoModel.edit {
                                it.iban = text
                            }
                        }
                    }
                }
                if(platforms.isNotEmpty() || isEditing) {
                    Spacer(Modifier.height(20.dp))
                    Column(
                        Modifier.height(platformBarHeight)
                        ,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Platformen", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                        Row(
                            Modifier
                                .horizontalScroll(rememberScrollState())
                            ,
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val iconSize = FontSize.MEDIUM.size.toDp()
                            val height = iconSize + 10.dp + 4.dp
                            Row(
                                Modifier.height(height),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if(!isEditing) {
                                    platforms.orderedSocialEventPlatforms().forEach { platform ->
                                        Row(
                                            Modifier.background(Theme.secondaryContainer, CircleShape)
                                                .clip(CircleShape)
                                                .rippleClick(isExtended) {
                                                    val details = PersonPlatformDetails.of(inspectedPerson?.phoneNumber, platform)
                                                    platform.platform.formattable().openApp(
                                                        details,
                                                        profileInfoModel.platformOpener,
                                                    )
                                                }
                                                .padding(vertical = 5.dp, horizontal = 10.dp)
                                                .height(iconSize + 4.dp)
                                            ,
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                painterResource(platform.platform.formattable().icon),
                                                platform.platform.name,
                                                Modifier.size(iconSize),
                                                Theme.onSecondaryContainer,
                                            )
                                            Text(
                                                platform.handle.orEmpty(),
                                                style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM)
                                            )
                                        }
                                    }
                                } else {
                                    val platformInputs by profileInfoModel.platformInputs.collectAsState()
                                    platformInputs.forEachIndexed { i, it ->
                                        Row(
                                            Modifier.background(Theme.secondaryContainer, CircleShape)
                                                .padding(vertical = 5.dp, horizontal = 10.dp)
                                                .height(iconSize + 4.dp)
                                            ,
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            val focusManager = LocalFocusManager.current
                                            Icon(
                                                painterResource(R.drawable.close),
                                                "Delete Platform",
                                                Modifier.size(iconSize)
                                                    .clip(CircleShape)
                                                    .rippleClick {
                                                        val cp =
                                                            profileInfoModel.platformInputs.value.toMutableList()
                                                        cp.removeAt(i)
                                                        profileInfoModel.platformInputs.value = cp
                                                    }
                                                ,
                                                Theme.onSecondaryContainer
                                            )
                                            BasicTextField(
                                                it,
                                                { new ->
                                                    val cp = profileInfoModel.platformInputs.value.toMutableList()
                                                    val newValue = if(new == SocialEventPlatformFormatting.WhatsApp.short) {focusManager.clearFocus(true); "wa@WhatsApp"} else new
                                                    cp[i] = newValue
                                                    profileInfoModel.platformInputs.value = cp
                                                },
                                                textStyle = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM),
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                keyboardActions = KeyboardActions{focusManager.clearFocus(true)},
                                                cursorBrush = SolidColor(Theme.onSecondaryContainer),
                                            )
                                        }
                                    }
                                    Row(
                                        Modifier.background(Theme.secondaryContainer, CircleShape)
                                            .clip(CircleShape)
                                            .rippleClick {
                                                val cp =
                                                    profileInfoModel.platformInputs.value.toMutableList()
                                                cp.add("")
                                                profileInfoModel.platformInputs.value = cp
                                            }
                                            .padding(vertical = 5.dp, horizontal = 10.dp)
                                            .height(iconSize + 4.dp)
                                        ,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Neu", style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM))
                                    }
                                }
                            }
                        }
                    }
                }
                val allLocations by profileInfoModel.allLocationsFlow.collectAsState()
                val displayLocationRaw by remember {
                    derivedStateOf {
                        allLocations?.find { it.id == inspectedPerson?.home }
                    }
                }
                val displayLocation = displayLocationRaw
                Spacer(Modifier.height(20.dp))
                ListEntry(
                    "Adresse",
                    painterResource(R.drawable.location),
                ) {
                    if(!isEditing) {
                        ListEditingField(
                            false,
                            if(displayLocation != null) LocationFormatting.formatAddress(displayLocation) else "???",
                            if(displayLocation != null) LocationFormatting.toDisplayableCoords(displayLocation) else null,
                            null,
                            ""
                        ){} // Read only
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            displayLocation?.name?.let {
                                Text(it, style = TypoStyle(Theme.onSecondaryContainer, FontSize.LARGE))
                                Spacer(Modifier.width(10.dp))
                            }
                            Chip(
                                {
                                    nav.navigateForResult<Long>(
                                        NavPath.Menu.Map(),
                                    ) { res ->
                                        profileInfoModel.edit {
                                            it.home = res
                                        }
                                    }
                                },
                                spacing = 5.dp,
                                color = Theme.secondaryContainer
                            ) {
                                Text(if(displayLocation!=null) "Ändern" else "Hinzufügen", style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM))
                                Icon(
                                    painterResource(R.drawable.drop_down),
                                    "Continue",
                                    Modifier.size(FontSize.MEDIUM.size.toDp()).rotate(-90f),
                                    tint = Theme.onSecondaryContainer
                                )
                            }
                            if(displayLocation != null) {
                                Spacer(Modifier.width(5.dp))
                                Chip(
                                    {
                                        profileInfoModel.edit {
                                            it.home = null
                                        }
                                    },
                                    color = Theme.secondaryContainer
                                ) {
                                    Text("", style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM))
                                    Icon(
                                        painterResource(R.drawable.delete),
                                        "Remove",
                                        Modifier.size(FontSize.MEDIUM.size.toDp()),
                                        tint = Theme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val context = LocalContext.current
                    @Composable
                    fun NavigationOption(title: String, icon: Int, onClick: () -> Unit) {
                        Row (
                            Modifier
                                .border(2.dp, Theme.outlineVariant, CircleShape)
                                .clip(CircleShape)
                                .rippleClick(run = onClick)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                            ,
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ){
                            Icon(
                                painterResource(icon),
                                title,
                                Modifier.size(navigationIconSize),
                                Theme.primary
                            )
                            Text(title, style = TypoStyle(Theme.primary, FontSize.MEDIUM))
                        }
                    }
                    NavigationOption("Life Maps", R.drawable.gmaps) {
                        displayLocation?.also {
                            nav.navigate(NavPath.Menu.Map(it.id))
                        }
                    }
                    NavigationOption("HVV", R.drawable.hvv) {
                        openLink(
                            context,
                            HVV.constructLink(
                                null,
                                displayLocation,
                                null,
                                true
                            )
                        )
                    }
                    NavigationOption("Google Maps", R.drawable.gmaps) {
                        GMaps.openInGoogleMaps(context, displayLocation ?: return@NavigationOption)
                    }
                }
            }
            val height = FontSize.MEDIUM.size.toDp() + 2.dp
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(height + 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val phoneNumber = inspectedPerson?.phoneNumber
                val settings = LocalSettings.current
                val context = LocalContext.current
                AnimatedVisibility(
                    !isEditing,
                    enter = fadeIn(tween(LISTENTRYANIMTIONDURATION)) + expandHorizontally(tween(LISTENTRYANIMTIONDURATION)),
                    exit = fadeOut(tween(LISTENTRYANIMTIONDURATION)) + shrinkHorizontally(tween(LISTENTRYANIMTIONDURATION))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        @Composable
                        fun ClickableIcon(icon: Int, desc: String, onClick: ()->Unit){
                            Chip(
                                onClick,
                                color = Theme.secondaryContainer
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painterResource(icon),
                                        desc,
                                        Modifier.size(FontSize.MEDIUM.size.toDp()),
                                        Theme.onSecondaryContainer
                                    )
                                    Text(" ", style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM))
                                }
                            }
                        }
                        ClickableIcon(R.drawable.phone, "Call") {
                            val number = ("tel:" + (phoneNumber ?: return@ClickableIcon)).toUri()
                            val intent = Intent(if(settings.hasAssured(Feature.CallFromLife)) Intent.ACTION_CALL else Intent.ACTION_DIAL)
                            intent.setData(number)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        }
                        val platform = platforms.orderedSocialEventPlatforms().getOrNull(0)
                        val innerPlatform = platform?.platform
                        if(innerPlatform != null) {
                            ClickableIcon(innerPlatform.formattable().icon, innerPlatform.name) {
                                val details = PersonPlatformDetails.of(inspectedPerson?.phoneNumber, platform)
                                platform.platform.formattable().openApp(details, profileInfoModel.platformOpener)
                            }
                        }
                        val lastInteraction by profileInfoModel.lastInteraction.collectAsState()
                        if(lastInteraction != null) {
                            ClickableIcon(R.drawable.graph, "Social Graph") {
                                nav.navigate(NavPath.Menu.SocialGraph)
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                AnimatedVisibility(
                    !isEditing,
                    enter = fadeIn(tween(LISTENTRYANIMTIONDURATION)) + expandHorizontally(tween(LISTENTRYANIMTIONDURATION)),
                    exit = fadeOut(tween(LISTENTRYANIMTIONDURATION)) + shrinkHorizontally(tween(LISTENTRYANIMTIONDURATION))
                ) {
                    Chip(
                        {
                            profileInfoModel.isExtended.value = !isExtended
                        },
                        color = Theme.secondaryContainer
                    ) {
                        Text(
                            if (isExtended) "Weniger" else "Mehr",
                            Modifier.animateContentSize(tween(LISTENTRYANIMTIONDURATION)),
                            style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM)
                        )
                        Icon(
                            painterResource(R.drawable.drop_down),
                            "Menu",
                            Modifier.size(height)
                                .rotate(180f * extendProgress),
                            tint = Theme.onSecondaryContainer
                        )
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.TopEnd)) {
            val offset by animateDpAsState(if(!isEditing) 0.dp else 30.dp+10.dp, tween(LISTENTRYANIMTIONDURATION))
            Box(
                Modifier
                    .offset(x = -offset)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .rippleClick {
                        profileInfoModel.discardChanges()
                        focusManager.clearFocus(true)
                    }
                    .background(Theme.secondaryContainer, CircleShape)
                    .padding(5.dp)
                    .size(20.dp)
                ,
                contentAlignment = Alignment.Center
            ){
                Icon(
                    painterResource(R.drawable.close),
                    "Exit",
                    Modifier.fillMaxSize(),
                    Theme.onSecondaryContainer
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(CircleShape)
                .rippleClick {
                    if (isEditing) {
                        coroutineScope.launch {
                            profileInfoModel.saveAndStageChanges()
                            focusManager.clearFocus(true)
                        }
                    } else {
                        profileInfoModel.edit{}
                    }
                }
                .background(Theme.secondaryContainer, CircleShape)
                .padding(5.dp)
                .size(20.dp)
            ,
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                !isEditing,
                exit = fadeOut(tween(LISTENTRYANIMTIONDURATION)) + scaleOut(tween(LISTENTRYANIMTIONDURATION)),
                enter = fadeIn(tween(LISTENTRYANIMTIONDURATION)) + scaleIn(tween(LISTENTRYANIMTIONDURATION)),
            ) {
                Icon(
                    painterResource(R.drawable.edit),
                    "Edit",
                    Modifier.fillMaxSize(),
                    Theme.onSecondaryContainer
                )
            }
            AnimatedVisibility(
                isEditing,
                exit = fadeOut(tween(LISTENTRYANIMTIONDURATION)) + scaleOut(tween(LISTENTRYANIMTIONDURATION)),
                enter = fadeIn(tween(LISTENTRYANIMTIONDURATION)) + scaleIn(tween(LISTENTRYANIMTIONDURATION)),
            ) {
                Icon(
                    painterResource(R.drawable.tick),
                    "Done",
                    Modifier.fillMaxSize(),
                    Theme.onSecondaryContainer
                )
            }
        }
    }
}
