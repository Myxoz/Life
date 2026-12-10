package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.myxoz.life.lifeui.providers.Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun datePickerColors() = DatePickerDefaults.colors(
    containerColor = Theme.surfaceContainer,
    titleContentColor = Theme.secondary,
    headlineContentColor = Theme.secondary,
    weekdayContentColor = Theme.secondary,
    subheadContentColor = Theme.secondary,
    navigationContentColor = Theme.secondary,
    yearContentColor = Theme.secondary,
    currentYearContentColor = Theme.primary,
    selectedYearContentColor = Theme.primary,
    selectedYearContainerColor = Theme.primaryContainer,
    dayContentColor = Theme.secondary,
    selectedDayContentColor = Theme.primary,
    selectedDayContainerColor = Theme.primaryContainer,
    todayContentColor = Theme.primary,
    todayDateBorderColor = Theme.primary,
    dividerColor = Theme.outline,
    dateTextFieldColors = TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedContainerColor = Theme.surfaceContainer,
        unfocusedContainerColor = Theme.surfaceContainer,
        cursorColor = Theme.primary,
        focusedTextColor = Theme.primary,
        unfocusedTextColor = Theme.primary,
        focusedLabelColor = Theme.primary,
        unfocusedLabelColor = Theme.primary,
        focusedSupportingTextColor = Theme.primary,
    ),
)

