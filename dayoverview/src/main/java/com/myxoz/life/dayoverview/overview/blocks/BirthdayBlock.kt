package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.dayoverview.overview.confetti
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.time.updatingToday
import com.myxoz.life.storage.api.syncables.PersonSyncable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
internal fun BirthdayBlock(dayOverviewViewModel: DayOverviewViewModel) {
    val birthdays by dayOverviewViewModel.birthdays.collectAsState()
    if(birthdays.isEmpty()) return

    val date by dayOverviewViewModel.date.collectAsState()
    val today by updatingToday()
    Column (
        Modifier
            .fillMaxWidth()
            .border(1.dp, Theme.outlineVariant,  RoundedCornerShape(25.dp))
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .confetti(date == today)
            .padding(20.dp)
    ) {
        Text("Geburtstage", style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            birthdays.forEach { person  ->
                PersonPictureWithAge(person, dayOverviewViewModel, today)
            }
        }
    }
}

@Composable
private fun PersonPictureWithAge(person: PersonSyncable, dayOverviewViewModel: DayOverviewViewModel, today: LocalDate) {
    val screens = LocalNavigation.current

    Box {
        Column(
            Modifier
                .width(80.dp)
                .clip(RoundedCornerShape(5.dp))
                .rippleClick{
                    screens.navigate(NavPath.Menu.Contacts.SpecificPerson.FullScreen(person.id))
                }
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(70.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
            ) {
                val pic by dayOverviewViewModel.getProfilePicture(person).collectAsState(null)
                val image = remember(pic) { pic?.asImageBitmap() }
                if(image != null) {
                    Image(
                        image,
                        person.name,
                        Modifier
                            .fillMaxSize()
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(OldColors.TERTIARY)
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(person.name, style = TypoStyle(Theme.secondary, FontSize.MEDIUM), textAlign = TextAlign.Center)
        }

        val age = if(person.birthday == null) null else ChronoUnit.YEARS.between(person.birthday, today)

        Text(
            age.toString(),
            style = TypoStyle(Theme.secondary, FontSize.MLARGE, FontFamily.Display).copy(shadow = Shadow(blurRadius = 10f)),
            textAlign = TextAlign.Center
        )
    }
}