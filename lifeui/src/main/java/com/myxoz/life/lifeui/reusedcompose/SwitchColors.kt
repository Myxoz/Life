package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.material3.SwitchColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.myxoz.life.lifeui.providers.Theme

@Composable
fun switchColors(
    selectedHandleColor: Color = Theme.onPrimary,
    selectedTrackColor: Color = Theme.primary,
    selectedIconColor: Color = Theme.onPrimaryContainer,

    unselectedHandleColor: Color = Theme.outline,
    unselectedTrackColor: Color = Theme.surfaceContainerHigh,
    unselectedIconColor: Color = Theme.surfaceContainerHigh,

    disabledSelectedHandleColor: Color =
        Theme.surface,
    disabledSelectedTrackColor: Color =
        Theme.onSurface.copy(alpha = 0.12f),

    disabledUnselectedHandleColor: Color =
        Theme.onSurface.copy(alpha = 0.38f),
    disabledUnselectedTrackColor: Color =
        Theme.surfaceContainerHigh.copy(alpha = 0.12f),

    borderColor: Color = Theme.outline,
): SwitchColors = SwitchColors(
    checkedThumbColor = selectedHandleColor,
    checkedTrackColor = selectedTrackColor,
    checkedIconColor = selectedIconColor,

    uncheckedThumbColor = unselectedHandleColor,
    uncheckedTrackColor = unselectedTrackColor,
    uncheckedIconColor = unselectedIconColor,

    disabledCheckedThumbColor = disabledSelectedHandleColor,
    disabledCheckedTrackColor = disabledSelectedTrackColor,
    disabledCheckedIconColor =
        Theme.onSurface.copy(alpha = 0.38f),

    disabledUncheckedThumbColor = disabledUnselectedHandleColor,
    disabledUncheckedTrackColor = disabledUnselectedTrackColor,
    disabledUncheckedIconColor =
        Theme.surfaceContainerHigh.copy(alpha = 0.38f),

    checkedBorderColor = Color.Transparent,
    uncheckedBorderColor = borderColor,
    disabledCheckedBorderColor = Color.Transparent,
    disabledUncheckedBorderColor =
        Theme.onSurface.copy(alpha = 0.12f),
)

