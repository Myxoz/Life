package com.myxoz.life.streak

import android.R.attr.type
import android.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.visualtransformation.TimeBasedVisualTransformation
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.presentation.time.formatMsToDuration
import com.myxoz.life.storage.api.extensions.StreakExtendable
import com.myxoz.life.storage.api.extensions.StreakExtendable.DayTargetType
import com.myxoz.life.storage.api.extensions.StreakExtendable.StreakTarget.*
import kotlin.time.Duration.Companion.milliseconds

object Formattable {
    private fun EventTarget.format(current: Long): String =
        if(searchEventAmount) current.toString() else current.formatMsToDuration(true)
    private fun DayTarget.format(current: Long): String = when(type) {
        DayTargetType.Steps -> current.toString().reversed().chunked(3).joinToString(".").reversed()
        DayTargetType.Screentime -> current.formatMsToDuration(true)
    }
    fun StreakExtendable.StreakTarget.format(current: Long): String = when(this) {
        is DayTarget -> format(current)
        is EventTarget -> format(current)
    }

    private fun DayTarget.bgColor() = when(type)  {
        DayTargetType.Steps -> OldColors.STEPS
        DayTargetType.Screentime -> OldColors.SCREENTIME
    }
    fun EventTarget.bgColor() = type.
    fun DayTarget.icon() = when(type)  {
        DayTargetType.Steps -> R.drawable.shoe
        DayTargetType.Screentime -> R.drawable.screentime
    }
    fun DayTarget.visualTransformation() = lazy {
        if(type == DayTargetType.Screentime) TimeBasedVisualTransformation else null
    }
    fun DayTarget.stringToThreshold(enteredThreshold: String): Long =
        when(type) {
            DayTargetType.Steps -> {
                enteredThreshold.nullIfEmpty()?.toLong() ?: 0L
            }
            DayTargetType.Screentime -> {
                TimeBasedVisualTransformation.displayMinutesToDuration(enteredThreshold).inWholeMilliseconds
            }
        }

    fun DayTarget.thresholdToString(current: Long): String =
        when(type) {
            DayTargetType.Steps -> current.toString()
            DayTargetType.Screentime -> current.milliseconds.formatDuration()
        }

    fun DayTarget.getInvalidReason(): String? = null

    fun DayTarget.iconColor() = Color.White

    fun EventTarget.visualTransformation: Lazy<VisualTransformation?>
    fun EventTarget.stringToThreshold(enteredThreshold: String): Long
    fun EventTarget.thresholdToString(current: Long): String
    abstract fun getInvalidReason(): String?

    fun EventTarget.visualTransformation() = lazy { if(!searchEventAmount) TimeBasedVisualTransformation else null }
    fun EventTarget.stringToThreshold(enteredThreshold: String): Long =
        if(searchEventAmount)
            enteredThreshold.nullIfEmpty()?.toLong() ?: 0L
        else
            TimeBasedVisualTransformation.displayMinutesToMinutes(enteredThreshold) * 60 * 1000L

    fun EventTarget.thresholdToString(current: Long): String =
        if(searchEventAmount) current.toString() else current.div(60*1000L).formatMinutesToVisual()

    fun EventTarget.getInvalidReason() =
        when{
            type == EventType.Empty -> "Wähle einen Eventyp aus"
            else -> null
        }

    fun EventTarget.iconColor() = type.colors.tagColors?.ICON ?: type.colors.textColor
    fun EventTarget.icon() = tags.getOrNull(0)?.drawable ?: com.myxoz.life.R.drawable.streak_icon
}