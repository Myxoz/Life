package com.myxoz.life.dayoverview

import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

internal interface DateHolder {
    val date: StateFlow<LocalDate>
}