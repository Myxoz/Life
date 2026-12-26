package com.myxoz.life.person.displayperson

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.minus
import com.myxoz.life.core.nullIfBlank
import com.myxoz.life.lifecore.android.image.ImagePostProcessor.PostProcessingOption.Compress
import com.myxoz.life.lifecore.android.image.ImagePostProcessor.PostProcessingOption.CropToSquare
import com.myxoz.life.lifecore.android.image.ImagePostProcessor.PostProcessingOption.Scale
import com.myxoz.life.lifecore.android.image.ImagePostProcessor.process
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.ldc.BankParser
import com.myxoz.life.lifecore.ldc.PhoneNumberParser
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.diagrams.PieChart
import com.myxoz.life.person.DeviceContactRepo
import com.myxoz.life.presentation.calendar.SocialEventPlatformFormatting
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.aggregator.PeopleEventAggregator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

class ProfileInfoModel(
    internal val inspectedPersonId: Long,
    internal val bankParser: BankParser,
    internal val platformOpener: SocialEventPlatformFormatting.PlatformOpener,
    internal val phoneNumberParser: PhoneNumberParser,
    private val peopleEventAggregator: PeopleEventAggregator,
    private val deviceContactRepo: DeviceContactRepo,
    private val peopleInterface: PeopleInterface,
    private val locationInterface: LocationInterface,
    bankingInterface: BankingInterface,
): ViewModel(), LocationProvider {
    internal val inspectedPerson = peopleInterface.getPerson(inspectedPersonId).map { DisplayPerson.UnediablePerson(it ?: return@map null) }.subscribeToColdFlow(viewModelScope, null)
    internal suspend fun getPersonOrAwait(): DisplayPerson.UnediablePerson {
        val person = inspectedPerson.value
        if(person != null) return person
        return inspectedPerson.filterNotNull().first()
    }
    internal val lastInteraction = peopleEventAggregator
        .getLastInteraction(inspectedPersonId)
        .subscribeToColdFlow(viewModelScope, null)

    internal val nextInteraction = peopleEventAggregator
        .getNextInteraction(inspectedPersonId)
        .subscribeToColdFlow(viewModelScope, null)

    internal val debt = bankingInterface
        .getDebtFor(inspectedPersonId)
        .subscribeToColdFlow(viewModelScope, null)
    internal val editingPerson = MutableStateFlow<DisplayPerson.EditingPerson?>(null)
    internal fun edit(editWith: (DisplayPerson.EditingPerson)-> Unit) {
        viewModelScope.launch {
            val editPerson = editingPerson.value ?: DisplayPerson.EditingPerson(getPersonOrAwait().backingPerson)
            editWith(editPerson)
            platformInputs.value = editPerson.socials.map { "${it.handle}@${it.platform}" }
            editingPerson.update { editPerson }
        }
    }
    internal fun discardChanges() {
        editingPerson.value = null
    }
    internal suspend fun saveAndStageChanges() {
        val asEdited = editingPerson.value ?: return
        val iban = asEdited.iban?.takeIf { it.length > 4 }?.replace(" ", "")
        val socials = platformInputs.value.mapNotNull { SocialEventPlatformFormatting.parsePersonSyncablePlatformByDisplay(it) }.toSet()
        val fullName = asEdited.fullName?.nullIfBlank()
        val phoneNumber = asEdited.phoneNumber?.replace(" ", "")?.takeIf { it.isNotBlank() }
        peopleInterface.updatePerson(asEdited.backingPerson, asEdited.name, fullName,
            phoneNumber, iban, asEdited.home, asEdited.birthday, socials)
        editingPerson.value = null
    }
    private val savedInContactsCache = StateFlowCache<String, Boolean?>{
        deviceContactRepo.isSavedInContacts(it).subscribeToColdFlow(viewModelScope, null)
    }

    private fun mergeIntervals(intervals: List<Pair<Instant, Instant>>): List<Pair<Instant, Instant>> {
        if (intervals.isEmpty()) return emptyList()
        val sorted = intervals.sortedBy { it.first }
        val out = mutableListOf<Pair<Instant, Instant>>()
        var current = sorted[0]

        for (i in 1 until sorted.size) {
            val next = sorted[i]
            if (next.first <= current.second) {
                // overlap, extend
                current = current.first to maxOf(current.second, next.second)
            } else {
                out += current
                current = next
            }
        }
        out += current
        return out
    }
    internal suspend fun getPieChartFor(id: Long, chartScale: ProfileInfoChartScale): Map<String, PieChart.Companion.PieChartPart> {
        val totals = mutableMapOf<FormattableEvent, Duration>()
        val (socialEvents, overlappingEvents) = peopleEventAggregator.getEventsWithPerson(id, chartScale.durationConsiderInfinite())
        for (social in socialEvents) {
            val sStart = social.raw.eventTime.start
            val sEnd = social.raw.eventTime.end
            val time = social.raw.eventTime
            val overlapping = overlappingEvents.filter { it.raw.eventTime.overlaps(time) }
            val coverage = mutableListOf<Pair<Instant, Instant>>()
            for (e in overlapping) {
                if (e.id == social.id) continue
                val eTime = e.raw.eventTime
                val oStart = maxOf(sStart, eTime.start)
                val oEnd = minOf(sEnd, eTime.end)
                if (oStart < oEnd) {
                    val duration = oEnd - oStart
                    totals.merge(e.raw.formattable(), duration) { old, new ->
                        old + new
                    }
                    coverage += oStart to oEnd
                }
            }
            val merged = mergeIntervals(coverage)
            // Not already grabed parts
            var cursor = sStart
            for ((cStart, cEnd) in merged) {
                if (cursor < cStart) {
                    val pureSocial = cStart - cursor
                    totals.merge(social.raw.formattable(), pureSocial) { old, new -> old + new}
                }
                cursor = maxOf(cursor, cEnd)
            }
            if (cursor < sEnd) {
                val pureSocial = sEnd - cursor
                totals.merge(social.raw.formattable(), pureSocial) { old, new -> old + new}
            }
        }
        val newChart = PieChart.build {
            totals.forEach {
                add(it.key.bg, it.value.inWholeMilliseconds.toDouble(), it.key.displayName)
            }
        }
        return newChart
    }
    internal fun getSavedInContacts(phoneNumber: String) = savedInContactsCache.get(phoneNumber)
    internal suspend fun getSavedInContactsNOW(phoneNumber: String) = deviceContactRepo.isSavedInContactsNOW(phoneNumber)
    internal val isEditing = editingPerson.map { it != null }.subscribeToColdFlow(viewModelScope, false)
    internal val isExtended = MutableStateFlow(false)
    internal val chartScale = MutableStateFlow(ProfileInfoChartScale.MONTH)
    internal val chartUnit = MutableStateFlow(1)
    internal val platformInputs = MutableStateFlow(listOf<String>())
    internal val isProfilePictureFullScreen = MutableStateFlow(false) /* This doesnt belong here, but this is my app so I dont care */

    internal val pieChart = combine(
            peopleEventAggregator.getLastInteraction(inspectedPersonId),
            chartScale
        ) { _, scale ->
            getPieChartFor(inspectedPersonId, scale)
        }.subscribeToColdFlow(viewModelScope, null)

    internal val profilePic = peopleInterface.getProfilePicture(inspectedPersonId).subscribeToColdFlow(viewModelScope, null)

    internal val displayPerson = combine(editingPerson, inspectedPerson) { editing, inspected ->
        editing ?: inspected ?: return@combine null
    }.subscribeToColdFlow(viewModelScope, null)

    internal companion object {
        fun Double.formatPercent(precision: Int): String =
            "${(this*100).toInt()}.${(this*100).toString().substringAfter(".").padStart(precision, '0').substring(0, precision)}%"
        fun formatTime(duration: Duration): String{
            val prefix = if (duration.isPositive()) "in " else "vor "
            return prefix + formatTimeDuration(duration)
        }
        fun formatTimeDuration(duration: Duration): String { // AI
            val abs = duration.absoluteValue
            val totalSeconds = abs.inWholeSeconds


            // Helper for singular/plural seconds and minutes
            fun secStr(s: Long): String =
                when (s) {
                    1L -> "einer Sekunde"
                    else -> "$s Sekunden"
                }

            fun minStr(m: Long): String =
                when (m) {
                    1L -> "einer Minute"
                    else -> "$m Minuten"
                }

            fun hourStr(h: Long): String =
                when (h) {
                    1L -> "einer Stunde"
                    else -> "$h Stunden"
                }

            // 1. Seconds
            if (totalSeconds < 60) {
                return secStr(totalSeconds)
            }

            // 2. Minutes
            val minutes = totalSeconds / 60
            if (minutes < 60) {
                return minStr(minutes)
            }

            // 3. Hours
            val hours = minutes / 60
            if (hours < 24) {
                return hourStr(hours)
            }

            // 4. Days
            val days = hours / 24
            if (days <= 7) {
                val remHours = hours % 24
                return if (days == 1L) {
                    if (remHours == 0L) "1d"
                    else "1d ${remHours}h"
                } else {
                    if (remHours == 0L) "${days}d"
                    else "${days}d ${remHours}h"
                }
            }

            // 5. Weeks (up to 4), remainder days
            val weeks = days / 7
            if (weeks <= 4) {
                val remDays = days % 7
                return when {
                    remDays == 0L -> "${weeks}w"
                    else -> "${weeks}w ${remDays}d"
                }
            }

            // 6. Months + weeks (month = 30 days)
            val months = days / 30
            if (months < 12) {
                val remDays = days % 30
                val remWeeks = remDays / 7
                return when {
                    remWeeks == 0L -> "${months}mo"
                    else -> "${months}mo ${remWeeks}w"
                }
            }

            // 7. Years + months (year = 12 months)
            val years = months / 12
            val remMonths = months % 12

            return when {
                remMonths == 0L -> "${years}y"
                else -> "${years}Y ${remMonths}mo"
            }
        }
    }
    internal enum class ProfileInfoChartScale(val displayName: String, val duration: Duration) {
        ALL("All", Duration.INFINITE),
        YEAR("365d", 365.days),
        MONTH("30d",30.days),
        WEEK("1w",7.days);
        fun durationConsiderInfinite() = if(this.duration != Duration.INFINITE) duration else null
        companion object {
            val ascendingEntries = entries.sortedBy(ProfileInfoChartScale::duration)
            fun minIncluding(duration: Duration): ProfileInfoChartScale =
                ascendingEntries
                    .firstOrNull { it.duration >= duration }
                    ?: ALL
        }
    }

    internal val imageCompressionPipeline = listOf(CropToSquare, Scale(480), Compress())
    internal suspend fun setProfilePicture(profilePictureRaw: Bitmap) {
        val processedBitmap = imageCompressionPipeline.process(profilePictureRaw)
        peopleInterface.updatePP(inspectedPersonId, processedBitmap)
    }

    override val allLocationsFlow = locationInterface.getAllLocations().subscribeToColdFlow(viewModelScope, null)
}
