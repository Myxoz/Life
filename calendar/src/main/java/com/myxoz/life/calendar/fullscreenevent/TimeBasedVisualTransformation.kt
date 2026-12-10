package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

internal class TimeBasedVisualTransformation: VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val anotatedText = toTransformed(text.text)
        return TransformedText(
            AnnotatedString(
                anotatedText
            ),
            TimeBasedOffsetMapping(anotatedText, text.text)
        )
    }
    class TimeBasedOffsetMapping(val transformed: String, val original: String): OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            if(original == "0") return transformed.length - 1
            // 1005
            // to 10h 05m
            return transformed.length - when(original.length-offset){ // 0  is at the end
                0 -> 1
                1 -> 2
                2 -> if(original.length > 2) 5 else 3
                else -> 3+original.length-offset
            }
        }

        override fun transformedToOriginal(offset: Int): Int {
            // 10h 05m
            // to 1005
            return original.length - when(transformed.length-offset){ // 0  is at the end
                0 -> 0 // 10h 05m| -> 1005|
                1 -> 0 // 10h 05|m -> 1005|
                2 -> 1 // 10h 0|5m -> 100|5
                3 -> 2 // 10h |05m -> 10|05
                4 -> 2 // 10h| 05m -> 10|05
                5 -> 2 // 10|h 05m -> 10|05
                else -> transformed.length-offset - 3
            }
        }
    }
    companion object {
        fun toTransformed(text: String): String{
            if(text == "0") return "m"
            return if(text.length > 2) "${text.take(text.length-2)}h ${text.takeLast(2)}m" else "${text.takeLast(2)}m"
        }
        fun displayMinutesToDuration(text: String) = (text.toIntOrNull()?:0).let { minutes -> (minutes/100).hours+(minutes%100).minutes }

        /**
         * TimedTagLikeDisplayable is h*mm so 1445 -> 14h 45m
         * */
        fun Duration.formatDurationToTimedTagLikeDisplayable() =
            if(this == Duration.ZERO) "" else "${if(inWholeHours >= 1) inWholeHours else ""}${(inWholeMinutes%60).toString().padStart(2,'0')}"

    }
}
