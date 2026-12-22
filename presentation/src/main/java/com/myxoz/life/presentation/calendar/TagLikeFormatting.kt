package com.myxoz.life.presentation.calendar

import com.myxoz.life.presentation.calendar.DigSocPlatformFormatting.Companion.formattable
import com.myxoz.life.presentation.DisplayFormattable
import com.myxoz.life.presentation.calendar.EventTagFormatting.Companion.formattable
import com.myxoz.life.presentation.calendar.TimewastePlatformFormatting.Companion.formattable
import com.myxoz.life.presentation.calendar.VehicleFormatting.Companion.formattable
import com.myxoz.life.storage.events.additionals.DigSocPlatform
import com.myxoz.life.storage.events.additionals.EventTag
import com.myxoz.life.storage.events.additionals.TagLike
import com.myxoz.life.storage.events.additionals.TimewastePlatform
import com.myxoz.life.storage.events.additionals.Vehicle

fun TagLike.asFormattable(): DisplayFormattable =
    when(this) {
        is DigSocPlatform -> formattable()
        is EventTag -> formattable()
        is TimewastePlatform -> formattable()
        is Vehicle -> formattable()
    }