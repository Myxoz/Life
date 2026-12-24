package com.myxoz.life.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit

fun LocalDate.getAge(now: LocalDate) = ChronoUnit.YEARS.between( this, now).toInt()