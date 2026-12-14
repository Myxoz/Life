package com.myxoz.life.lifeui.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import com.myxoz.life.lifecore.time.updatingMinuteFlow
import com.myxoz.life.lifecore.time.updatingSecondFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import java.time.Instant
import java.time.LocalDate

@Composable
fun updatingToday(): State<LocalDate> = updatingTodayFlow.collectAsState(LocalDate.now())

@Composable
fun updatingMinute(): State<Instant> = updatingMinuteFlow.collectAsState(Instant.now()!!)

@Composable
fun updatingSecond(): State<Instant> = updatingSecondFlow.collectAsState(Instant.now()!!)

