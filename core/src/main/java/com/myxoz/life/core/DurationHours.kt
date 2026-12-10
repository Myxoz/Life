package com.myxoz.life.core

import kotlin.time.Duration
import kotlin.time.DurationUnit

inline val Duration.inDoubleHours: Double
    get() = toDouble(DurationUnit.HOURS)