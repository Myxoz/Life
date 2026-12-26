package com.myxoz.life.presentation.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
private val dateFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(Locale.GERMANY)
private val timeFormatter =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.GERMANY)

private val dateTimeFormatter =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(Locale.GERMANY)

fun LocalDate.formatToDate(): String = format(dateFormatter)

fun Instant.formatDayTime(zone: ZoneId): String = atZone(zone).format(timeFormatter)

fun Instant.formatDateTime(zone: ZoneId): String = atZone(zone).format(dateTimeFormatter)
