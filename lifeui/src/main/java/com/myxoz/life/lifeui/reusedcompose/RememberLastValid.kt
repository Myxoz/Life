package com.myxoz.life.lifeui.reusedcompose

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@SuppressLint("ComposableNaming")
@Composable
fun <T, M> rememberLastValid(value: T, map: (T)->M?): M? {
    val mapped = remember(value) { map(value) }
    val rememberedValue = remember { Ref(mapped) }
    if(mapped != null) {
        rememberedValue.value = mapped
    }
    return rememberedValue.value
}

@SuppressLint("ComposableNaming")
@Composable
fun <T> rememberLastValidNonNull(value: T) =
    rememberLastValid(value) { it }
