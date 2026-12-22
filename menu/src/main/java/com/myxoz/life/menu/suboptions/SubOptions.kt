package com.myxoz.life.menu.suboptions

import android.R
import android.content.Context
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.graphics.drawable.InsetDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.graphics.drawable.toDrawable
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.NavigationIntentProvider
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle

internal class SubOption(
    val icon: Int,
    val text: String,
    val route: NavPath,
    val subtext: String? = null,
    val customRenderer: @Composable ((Modifier)->Unit)? = null
) {
    private fun adaptiveIconFromDrawables(context: Context, fg: Drawable): Icon {
        val size = context.resources.getDimensionPixelSize(R.dimen.app_icon_size)
        val renderSize = size * 4
        val bg = OldColors.APPICONBG.toArgb().toDrawable()
        val tintedFg = DrawableCompat.wrap(fg.mutate()).apply {
            setTint(OldColors.PRIMARYFONT.toArgb())
        }
        val pad = (renderSize * 0.48f).toInt()
        val insetFg = InsetDrawable(tintedFg, pad, pad, pad, pad)
        val adaptive = AdaptiveIconDrawable(bg, insetFg)
        val bitmap = createBitmap(renderSize, renderSize)
        val canvas = Canvas(bitmap)
        // Full-bleed draw so background fills the entire bitmap (no outline)
        adaptive.setBounds(0, 0, canvas.width, canvas.height)
        adaptive.draw(canvas)

        return Icon.createWithAdaptiveBitmap(bitmap)
    }
    fun createAndRequestShortcut(context: Context, navigationIntentProvider: NavigationIntentProvider) {
        val intent = navigationIntentProvider.withNavigateTo(route)

        val shortcut = ShortcutInfo.Builder(context, route.toString()+"v7")
            .setShortLabel(text)
            .setIcon(adaptiveIconFromDrawables(context, context.getDrawable(icon)?:return))
            .setIntent(intent)
            .build()

        val shortcutManager = context.getSystemService(ShortcutManager::class.java)

        if (shortcutManager.isRequestPinShortcutSupported) {
            shortcutManager.requestPinShortcut(shortcut, null)
        }
    }
    @Composable
    fun Render(modifier: Modifier){
        customRenderer?.invoke(modifier) ?:
        Column(
            modifier
                .border(1.dp, Theme.outlineVariant, RoundedCornerShape(20.dp))
                .background(Theme.surfaceContainer, RoundedCornerShape(20.dp))
                .padding(vertical = 20.dp)
            , horizontalAlignment = Alignment.CenterHorizontally) {
            val fontSize = FontSize.DISPLAY.size.toDp()
            androidx.compose.material3.Icon(painterResource(icon), text, Modifier.size(fontSize), Theme.secondary)
            if(subtext!=null){
                Spacer(Modifier.height(10.dp))
                Text(subtext, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
            }
            Spacer(Modifier.height(5.dp))
            Text(text, style = TypoStyle(Theme.primary, FontSize.LARGE, FontFamily.Display))
        }
    }
}
