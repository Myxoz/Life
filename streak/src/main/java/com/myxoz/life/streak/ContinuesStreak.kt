package com.myxoz.life.streak

fun continuesStreak(value: Long, threshold: Long, atLeast: Boolean): Boolean {
    return if(atLeast) value >= threshold else value < threshold
}
