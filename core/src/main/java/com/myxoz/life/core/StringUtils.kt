package com.myxoz.life.core

inline fun String.nullIfEmpty() = ifEmpty { null }