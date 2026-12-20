package com.myxoz.life.feature.socialgraph

import android.util.Log
import com.myxoz.life.core.minus
import com.myxoz.life.storage.interfaces.PeopleInterface.Companion.ME_ID
import com.myxoz.life.storage.interfaces.aggregator.SocialGraphAggregator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

internal class NodeGenerator(val socialGraphAggregator: SocialGraphAggregator) {
    suspend fun generateNodes(query: SocialGraphApplicationState.SocialGraphQuery): SocialGraph {
        return withContext(Dispatchers.IO) {
            val duration = query.chartScale.days
            val start = if(duration == null) Instant.EPOCH else query.endsAt - duration.days

            val aggregatedEvents = socialGraphAggregator.getAggregatedSocialEventsBetween(start, query.endsAt)

            val edges = mutableMapOf<SocialGraph.EdgeKey, Duration>()
            val nodesList = mutableSetOf<Long>()
            val iterStart = if(query.addMyself) -1 else 0
            for (aggregatedEvent in aggregatedEvents.values) {
                val weight = aggregatedEvent.duration
                val participatingPeople = aggregatedEvent.participants
                for (personIndex in iterStart..<participatingPeople.size) {
                    val firstPersonId = if(personIndex == -1) ME_ID else participatingPeople[personIndex]
                    nodesList.add(firstPersonId)
                    for(secondPerson in (personIndex + 1)..<participatingPeople.size) {
                        val secondPersonId = participatingPeople[secondPerson]
                        edges.merge(SocialGraph.EdgeKey.of(firstPersonId, secondPersonId), weight, Duration::plus)
                    }
                }
            }
            Log.d("SocialGraph","We have ${nodesList.size} nodes with ${edges.size} edges")
            SocialGraph(nodesList, edges)
        }
    }
}