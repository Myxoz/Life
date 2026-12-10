package com.myxoz.life.dayoverview.screentime

import android.content.pm.PackageManager
import android.content.pm.PackageManager.MATCH_UNINSTALLED_PACKAGES
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.myxoz.life.lifecore.android.ScreenTimeCollector.AccUsageDataSession
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalVerticalCornerRadius
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.time.formatDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AppItemComposable(item: AccUsageDataSession, pm: PackageManager, isFirst: Boolean, isLast: Boolean) {
    var icon: ImageBitmap? by remember(item.pkg) { mutableStateOf(null) }
    var recoveredName: String? by remember(item.pkg) { mutableStateOf(null) }
    var showsPackageName by remember(item.pkg) { mutableStateOf(false) }
    LaunchedEffect(item.pkg) {
        icon = withContext(Dispatchers.IO) {
            try {
                val info = pm.getApplicationInfo(item.pkg, MATCH_UNINSTALLED_PACKAGES)
                recoveredName = info.loadLabel(pm).toString()
                val rawIcon = pm.getApplicationIcon(info)
                return@withContext rawIcon.toBitmap(64, 64).asImageBitmap()
            } catch(_: Exception){
                null
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(rememberAsymmetricalVerticalCornerRadius(isFirst, isLast, 40))
            .background(Theme.surfaceContainer)
            .rippleClick{showsPackageName=!showsPackageName}
            .padding(10.dp)
        ,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon?.let {
                Image(it, recoveredName?:item.pkg, Modifier.size(FontSize.LARGE.size.toDp() + 10.dp))
            } ?: Box(
                Modifier.background(OldColors.SECONDARY, CircleShape).size(FontSize.LARGE.size.toDp() + 10.dp)
            )
            Text((if(showsPackageName) null else recoveredName)?:item.pkg, style = TypoStyle(Theme.primary, FontSize.LARGE))
        }
        Text(item.duration.formatDuration(false), style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
    }
}
