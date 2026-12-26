package com.myxoz.life.person.displayperson.panel

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.myxoz.life.core.getAge
import com.myxoz.life.lifeui.modifiers.confetti
import com.myxoz.life.lifeui.time.updatingToday
import com.myxoz.life.presentation.R
import java.time.LocalDate


@Composable
internal fun FlowRowScope.BirthdayPanel(birthday: LocalDate?, startPickingBirthday: ()-> Unit) {
    birthday ?: return
    val today by updatingToday()
    val dateString by remember {
        derivedStateOf {
            val month = birthday.monthValue
            val year = birthday.year
            val day = birthday.dayOfMonth
            val age = birthday.getAge(today)
            "$day.$month.$year · ${age}J"
        }
    }
    FlowRowItem(
        "Geburtstag",
        R.drawable.birthday,
        dateString,
        Modifier.confetti(birthday.month == today.month && birthday.dayOfMonth == today.dayOfMonth, 20),
        startPickingBirthday
    )
}
