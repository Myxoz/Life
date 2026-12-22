package com.myxoz.life.menu.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifecore.settings.Permission
import com.myxoz.life.lifeui.clipboard.copy
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.switchColors
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.settings.FeatureFormatting.Companion.formattable
import com.myxoz.life.presentation.settings.PermissionFormatting.Companion.formattable
import kotlinx.coroutines.launch

@Composable
fun SettingsPermissionComposable(testSign: suspend ()->String?, getBase64Public: ()->String) {
    val innerPadding = windowPadding
    val screens = LocalNavigation.current
    Box(
        Modifier
            .background(Theme.background)
            .fillMaxSize()
            .edgeToEdgeGradient(Theme.background, innerPadding)
            .verticalScroll(rememberScrollState())
        ,
        Alignment.BottomCenter
    ) {
        Column(
            Modifier
                .setMaxTabletWidth()
            ,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val settings = LocalSettings.current
            Spacer(Modifier.height(innerPadding.calculateTopPadding() + 10.dp))
            Text("Berechtigungen", style = TypoStyle(Theme.secondary, FontSize.MEDIUM), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            val coroutineScope = rememberCoroutineScope()
            Column(
                Modifier
                    .background(Theme.surfaceContainer, RoundedCornerShape(30.dp))
                ,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Permission.entries.forEachIndexed { i, c ->
                    if(i != 0){
                        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = Theme.outlineVariant)
                    }
                    PermissionComposable(settings, c) {
                        coroutineScope.launch {
                            settings.set(c, it)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Features", style = TypoStyle(Theme.secondary, FontSize.MEDIUM), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.background(Theme.surfaceContainer, RoundedCornerShape(30.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val context = LocalContext.current
                val clipboard = LocalClipboard.current
                Feature.entries.forEach {
                    FeatureItem(settings, it) { newVal ->
                        if(it == Feature.SyncWithServer) {
                            coroutineScope.launch {
                                if(newVal) {
                                    val check = testSign()
                                    if(check == null) {
                                        Toast.makeText(context, "Verifiziert", Toast.LENGTH_SHORT).show()
                                        settings.set(Feature.SyncWithServer, true)
                                    } else {
                                        Toast.makeText(context, check, Toast.LENGTH_LONG).show()
                                        coroutineScope.launch {
                                            clipboard.copy(getBase64Public())
                                        }
                                    }
                                } else {
                                    settings.set(Feature.SyncWithServer, false)
                                }
                            }
                            return@FeatureItem
                        }
                        settings.set(it, newVal)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 15.dp), color = Theme.outlineVariant)
                }
            }
            Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
        }
    }
}

@Composable
fun PermissionComposable(settings: CompositionSettings, permission: Permission, toggle: (new: Boolean)->Unit) {
    val state by settings.has(permission).collectAsState()
    val isUseless by settings.isUnnecessary(permission).collectAsState(false)
    Row(
        Modifier
            .clip(CircleShape)
            .rippleClick{
                toggle(!state)
            }
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(permission.formattable().displayName, Modifier.weight(1f), style = TypoStyle(if(!isUseless) Theme.secondary else Theme.tertiary, FontSize.LARGE))
        Switch(state, {
            toggle(it)
        }, colors = switchColors())
    }
}

@Composable
fun FeatureItem(settings: CompositionSettings, feature: Feature, setTo: (Boolean)->Unit) {
    val state by settings.has(feature).collectAsState()
    val isEnablable by settings.isEnableable(feature).collectAsState(false)
    // This is scuffed, I admit it. 2 mo later: But it works. Another while later: And we've fixed,
    // Just move to settings, just like unnecessary, not that hard. Btw, reader: Have a great day!
    LaunchedEffect(Unit) {
        if(!settings.hasAssured(feature)) settings.set(feature, false)
        // Disables the feature if it's relied on permissions aren't granted, could else lead to undisablable features
    }
    val formattable = feature.formattable()
    Column(
        Modifier
            .padding(15.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(formattable.displayName, Modifier.weight(1f), style = TypoStyle(Theme.primary, FontSize.LARGE))
            Switch(
                state,
                { setTo(!state) },
                enabled = isEnablable,
                colors = switchColors()
            )
        }
        Column(
            Modifier.padding(start = 10.dp)
        ) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                feature.reliesOn.forEach {
                    val has by settings.has(it).collectAsState()
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .rippleClick{
                                if(!has) setTo(true)
                            }
                            .background(if(has) OldColors.Permissions.GRANTED else OldColors.Permissions.REVOKED)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(painterResource(if(has) R.drawable.tick else R.drawable.close), "Needs", Modifier.size(FontSize.SMALL.size.value.dp*.8f), Theme.onPrimary)
                        Text(it.formattable().displayName, style = TypoStyle(Theme.onPrimary, FontSize.SMALL))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(formattable.description, style = TypoStyle(Theme.secondary, FontSize.MEDIUM), modifier = Modifier.padding(end = 52.dp))
        }
    }
}
