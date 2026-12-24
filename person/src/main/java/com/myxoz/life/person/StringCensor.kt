package com.myxoz.life.person

internal fun String.censorLast(amount: Int, censor: String) =
    substring(0, (length - amount).coerceIn(0, length))+
    substring((length - amount).coerceIn(0, length))
        .map { c -> if(!c.isWhitespace()) censor else c }.joinToString("")
