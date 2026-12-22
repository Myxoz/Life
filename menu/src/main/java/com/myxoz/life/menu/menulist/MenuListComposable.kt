package com.myxoz.life.menu.menulist

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.NavigationIntentProvider
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.menu.suboptions.ItemLists
import com.myxoz.life.menu.suboptions.RenderSubOptions
import com.myxoz.life.menu.suboptions.SubOption
import com.myxoz.life.presentation.R
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds

@Composable
fun MenuListComposable(navigationIntentProvider: NavigationIntentProvider) {
    val currentDate = LocalDate.now()
    Box(
        Modifier
            .background(Theme.background)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
        ,
        Alignment.BottomCenter
    ) {
        val displayWrapped = currentDate.dayOfYear < 20
        val wrappedEntry =
            SubOption(R.drawable.liffy_outer, "Wrapped", NavPath.Menu.Wrapped) { mod ->
                val gradient = Brush.linearGradient(
                    listOf(
                        Color(0xFF1BA1E3),
                        Color(0xFF5489D6),
                        Color(0xFF9B72CB),
                        Color(0xFFD96570),
                        Color(0xFFF49C46)
                    )
                )
                Column(
                    mod
                        .border(1.dp, gradient, RoundedCornerShape(20.dp))
                        .background(Theme.surfaceContainer, RoundedCornerShape(20.dp))
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val fontSize = FontSize.DISPLAY.size.toDp()
                    Box {
                        val rotation = remember { Animatable(0f) }

                        LaunchedEffect(Unit) {
                            while (true) {
                                delay(2.seconds)
                                rotation.animateTo(
                                    targetValue = 180f,
                                    animationSpec = spring(
                                        Spring.DampingRatioMediumBouncy,
                                        Spring.StiffnessVeryLow
                                    )
                                )

                                delay(2.seconds)

                                rotation.animateTo(
                                    targetValue = 360f,
                                    animationSpec = spring(
                                        Spring.DampingRatioMediumBouncy,
                                        Spring.StiffnessVeryLow
                                    )
                                )
                                rotation.snapTo(0f)
                            }
                        }
                        Column(
                            Modifier
                                .size(fontSize)
                                .rotate(rotation.value),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val style = TextStyle.Default.copy(
                                brush = gradient,
                                fontSize = FontSize.DISPLAY.size / 2,
                                fontFamily = FontFamily.Display.family
                            )
                            Text(
                                currentDate.year.minus(1).toString().take(2),
                                style = style
                            )
                            Text(
                                currentDate.year.minus(1).toString().takeLast(2),
                                Modifier
                                    .rotate(180f),
                                style = style
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Wrapped",
                        style = TypoStyle(Theme.primary, FontSize.LARGE, FontFamily.Display)
                    )
                }
            }
        RenderSubOptions(
            listOfNotNull(if (displayWrapped) wrappedEntry else null) + ItemLists.mainMenu,
            navigationIntentProvider
        )
    }
}
