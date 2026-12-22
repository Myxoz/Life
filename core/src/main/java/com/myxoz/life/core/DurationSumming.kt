package com.myxoz.life.core

import kotlin.time.Duration

fun Iterable<Duration>.sum() = reduce { acc, duration -> acc + duration }

inline fun <T> Iterable<T>.sumOfDuration(selector: (T) -> Duration): Duration {
    var sum: Duration = Duration.ZERO
    for (element in this) {
        sum += selector(element)
    }
    return sum
}
