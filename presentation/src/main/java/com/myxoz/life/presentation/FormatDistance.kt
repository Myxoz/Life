package com.myxoz.life.presentation

object FormatDistance {
    fun Int.formatMToDistance(): String =
        when(this) {
            in 0..1000 -> "${this}m"
            in 1000..10_000 -> "${this/1000},${(this/10)%100} km"
            else -> "${this/1000},${(this/100)%10} km"
        }
}