package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.ActionBar
import com.myxoz.life.lifeui.reusedcompose.LiffyFace
import com.myxoz.life.lifeui.reusedcompose.UnmodalBottomSheet
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LiffyPopup(
    isVisible: Boolean,
    title: String = "Hey!",
    subtitle: String,
    closeRequest: ()->Unit,
    actionClick: ()->Unit,
    actionText: String,
    content: @Composable ColumnScope.()->Unit
) {
    UnmodalBottomSheet(
        isVisible,
        closeRequest,
    ) {
        Column(
            Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(70.dp)
            ) {
                Icon(
                    painterResource(R.drawable.liffy_outer),
                    "Liffy",
                    Modifier
                        .size(70.dp),
                    tint = Theme.primary
                )
                LiffyFace(70.dp)
            }
            Text(title, style = TypoStyle(Theme.primary, FontSize.LARGE))
            Text(
                subtitle,
                style = TypoStyle(Theme.secondary, FontSize.MEDIUM)
            )
            content()
            ActionBar(
                closeRequest,
                {
                    Icon(
                        painterResource(R.drawable.close),
                        "Close",
                        Modifier.fillMaxSize(),
                        Theme.onSecondaryContainer
                    )
                },
                Theme.primaryContainer,
                {
                    actionClick()
                    closeRequest()
                },
            ) {
                Text(
                    actionText,
                    style = TypoStyle(
                        Theme.onPrimaryContainer,
                        FontSize.LARGE
                    ).copy(fontWeight = FontWeight.W900)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painterResource(R.drawable.arrow_right),
                    "Continue",
                    tint = Theme.onPrimaryContainer,
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}

