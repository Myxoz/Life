package com.myxoz.life.presentation.time

import kotlin.time.Duration

@Deprecated("Move to using kotlin.duration")
fun Long.formatMsToDuration(ignoreSeconds: Boolean=false): String {
    if(this == 0L) return if(ignoreSeconds) "0m" else "0s"
    val t = this/1000
    val h = (t/3600)
    val m = (t/60)%60
    val s = t%60
    return "" +
            (if(h!=0L) "${h}h" else "") +
            "${if(h!=0L && m!=0L) if(m<=9) " 0" else " " else ""}${if(m!=0L) "${m}m" else ""}" +
            if(!ignoreSeconds) "${if((h!=0L || m!=0L) && s<=9) " 0" else " "}${s}s" else ""
}

fun Duration.formatDuration(ignoreSeconds: Boolean=true): String {
    if(inWholeMilliseconds == 0L) return if(ignoreSeconds) "0m" else "0s"
    val days = inWholeDays
    val hasDays = days != 0L
    val hours = inWholeHours % 24
    val hasHours = hours != 0L
    val minute = inWholeMinutes % 60
    val hasMinutes = minute != 0L
    val seconds = inWholeSeconds % 60
    val hasSeconds = seconds != 0L
    // displayEverytingAfter dea
    var displayAfter: Boolean
    return buildString {
        displayAfter = hasDays
        if(displayAfter) append("${days}d ")

        if(displayAfter && hasHours && hours < 10) append("0")
        displayAfter = displayAfter || hasHours
        if(displayAfter) append("${hours}h ")

        if(displayAfter && hasMinutes && minute < 10) append("0")
        displayAfter = displayAfter || hasMinutes
        if(displayAfter) append("${minute}m")

        if(ignoreSeconds) return@buildString

        displayAfter = displayAfter || hasSeconds
        if(displayAfter) {
            if(seconds<=9) append(" 0") else append(" ")
            append("${seconds}s")
        }
    }.trim()
}