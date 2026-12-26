package com.myxoz.life.feature.socialgraph

import android.util.Log
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.aggregator.SocialGraphAggregator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class SocialGraphApplicationState(
    private val peopleInterface: PeopleInterface,
    calendarInterface: CalendarInterface,
    socialGraphAggregator: SocialGraphAggregator
): ViewModel() {
    private val nodeGenerator = NodeGenerator(socialGraphAggregator)
    val zone: ZoneId = ZoneId.systemDefault()
    val earliestEventFlow = calendarInterface.firstEventTimestamp
        .map { it?.toLocalDate(zone) ?: LocalDate.of(1970, 1, 1) }
        .subscribeToColdFlow<LocalDate>(viewModelScope, LocalDate.of(1970, 1, 1))
    val controlPanel = SocialGraphPanel()
    val socialGraph = RenderableSocialGraph()
    val socialGraphQueryFlow: Flow<SocialGraphQuery> =
        combine(
            snapshotFlow {
                Triple(controlPanel.addMyself, controlPanel.chartScale, controlPanel.currentTimelineDate)
            },
            updatingTodayFlow,
            calendarInterface.debouncedInteractedWithAnyPerson
        ) { (addMyself, scale, _), today, _ ->
            SocialGraphQuery(
                addMyself,
                scale,
                controlPanel.endDate(today).atEndAsInstant(zone)
            )
        }
    fun updateSocialGraph(newSocialGraph: SocialGraph) {
        socialGraph.updateSocialGraph(newSocialGraph)
    }
    suspend fun keepNodesUpdated() {
        socialGraphQueryFlow.collectLatest { query ->
            Log.d("SocialGraph", "Generating: $query")
            updateSocialGraph(nodeGenerator.generateNodes(query))
        }
    }

    fun allPeopleForIds(it: Set<Long>): Flow<List<PersonSyncable>> = peopleInterface.getPeople(it)

    data class SocialGraphQuery(
        val addMyself: Boolean,
        val chartScale: SocialGraphPanel.SocialGraphScale,
        val endsAt: Instant
    )
}