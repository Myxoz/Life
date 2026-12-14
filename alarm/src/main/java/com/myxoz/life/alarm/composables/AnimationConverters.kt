package com.myxoz.life.alarm.composables

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.TwoWayConverter
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.core.toInstant
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

internal val InstantTwoWayConverter = TwoWayConverter<Instant, AnimationVector1D>(
    convertToVector = { AnimationVector1D(it.toEpochMilli().toFloat()) },
    convertFromVector = { it.value.toLong().toInstant() }
)

internal val DurationTwoWayConverter = TwoWayConverter<Duration, AnimationVector1D>(
    convertToVector = { AnimationVector1D(it.inDoubleHours.toFloat()) },
    convertFromVector = { it.value.toDouble().hours }
)
