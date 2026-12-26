package com.myxoz.life.storage.interfaces.aggregator

import com.myxoz.life.storage.dbwrapper.events.ReadEventDetailsDao
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class SocialGraphAggregator internal constructor(private val eventDetailsDao: ReadEventDetailsDao) {
    suspend fun getAggregatedSocialEventsBetween(from: Instant, to: Instant): Map<Long, EventAggregate> {
        val startMillisecond = from.toEpochMilli()
        val endMillisecond = to.toEpochMilli()
        val events = eventDetailsDao.getAllPeopleEvents(startMillisecond, endMillisecond)
        val aggregates = HashMap<Long, EventAggregate>(events.size)

        for (event in events) {
            val eventStart = event.start.coerceAtLeast(startMillisecond)
            val eventEnd = event.end.coerceAtMost(endMillisecond)
            aggregates[event.id] = EventAggregate((eventEnd - eventStart).milliseconds)
        }

        val peopleMapping = eventDetailsDao.getMappingsForPeopleParticipatingIn(events.map { it.id })
        for (mapping in peopleMapping) {
            aggregates[mapping.eventId]?.mutParticipants?.add(mapping.personId)
        }
        return aggregates
    }

    @ConsistentCopyVisibility
    data class EventAggregate internal constructor(
        val duration: Duration,
        internal val mutParticipants: MutableList<Long> = mutableListOf()
    ) {
        val participants: List<Long> = mutParticipants
    }
}