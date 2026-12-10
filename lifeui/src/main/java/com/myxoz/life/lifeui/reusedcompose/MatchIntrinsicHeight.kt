package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


// Overwrite default height to 0.dp so while messuring this appears as 0.dp and gets streched later. Remember this trick.
fun Modifier.matchInstrinsicHeight() = this.fillMaxHeight().height(0.dp)
fun Modifier.matchInstrinsicHeight(fraction: Float) = this.fillMaxHeight(fraction).height(0.dp)
