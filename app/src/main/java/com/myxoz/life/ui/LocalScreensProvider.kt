package com.myxoz.life.ui

import androidx.navigation.NavController
import com.myxoz.life.feature.socialgraph.SocialGraphPanel
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.state.ActivityScopedState
import com.myxoz.life.storage.api.extensions.StreakExtendable
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import com.myxoz.life.storage.api.syncables.LocationSyncable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.api.syncables.TodoSyncable
import com.myxoz.life.ui.feed.instantevents.InstantEvent
import com.myxoz.life.ui.feed.search.SearchField
import com.myxoz.life.ui.map.MapDisplayState
import com.myxoz.life.ui.person.displayperson.navigateForResult
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

class LocalScreensProvider(
    val activityScopedState: ActivityScopedState,
    private val nav: NavController,
) {
    private var calendarCooldown = System.currentTimeMillis()
    fun openPersonDetails(personId: Long){
        nav.navigate(NavPath.Menu.Contacts.DISPLAY_PERSON.with(personId))
    }
    fun setProfileInfoChartScale(socialRepoScale: SocialGraphPanel.SocialGraphScale){
        // TODO
    }
    fun openCalendarWithSearch(applied: SearchField.()->Unit){
        // TODO NAV HOME
        activityScopedState.calendarRepo.search.openCalendarWithSearch(nav, applied)
    }
    fun openCalendarAt(date: LocalDate, pop: Boolean = true){
        if(System.currentTimeMillis() - calendarCooldown > 2000L) {
            activityScopedState.calendarApplicationState.setDay(date)
            // Todo
            if(pop) {
                nav.popBackStack(NavPath.HOME, false)
            } else {
                nav.navigate(NavPath.HOME)
            }
            calendarCooldown = System.currentTimeMillis()
        }
    }
    fun openSocialGraphWithNodeSelected(personId: Long?, adjustDateRangeToInclude: Long?) {
        activityScopedState.socialGraphApplicationState.socialGraph.setNodeSelection(personId)
        if(adjustDateRangeToInclude != null) {
            val currentScale = activityScopedState.socialGraphApplicationState.controlPanel.chartScale
            val minToInclude = SocialGraphPanel.SocialGraphScale.minIncluding((System.currentTimeMillis() - adjustDateRangeToInclude).milliseconds)
            val chosen = if(minToInclude.duration > currentScale.duration) minToInclude else currentScale
            activityScopedState.socialGraphApplicationState.controlPanel.chartScale = chosen
        }
        nav.navigate(NavPath.Menu.SOCIAL_GRAPH)
    }
    fun openFullScreenEvent(event: SyncedEvent) {
        nav.navigate(NavPath.FULLSCREEN_EVENT.with(event.id))
    }
    fun gotoEventDetails() {
        nav.navigate(NavPath.FULLSCREEN_EVENT.with(activityScopedState.calendarRepo.event.value.id))
    }
    fun openLocation(location: LocationSyncable){
        nav.navigate(NavPath.Menu.MAP)
        activityScopedState.mapRepo.focusLocation(MapDisplayState.DisplayedLifeLocation(location))
    }
    fun openTransaction(transaction: MixedBankingEntity) {
        nav.navigate(
            NavPath.Transaction.DETAILS
                .with(MixedBankingEntity.parcel(transaction.key))
        )
    }

    fun editTransaction(transaction: MixedBankingEntity) {
        val sync = transaction.getStoredManualTransactionSyncable() ?: return
        editSyncable(sync)
    }

    // fun editSyncable(syncable: Syncable.FeedInstantEventSyncable) {
        // appRepos.calendarRepo.setEditedSyncableTo(syncable)
    // nav.navigate(NavPath.FULLSCREEN_EVENT.with(syncable.id)) {
    // popUpTo(NavPath.HOME)
    // }
    // }

    fun openCommit(commitSha: String) {
        nav.navigate(NavPath.Menu.Repos.COMMIT.with(commitSha))
    }
    fun openInstantEventRange(instantEvents: List<InstantEvent>){
        val upload = activityScopedState.transportRepo.instantEvents.upload(instantEvents)
        nav.navigate(NavPath.INSTANT_EVENT_SELECTION.with(upload))
    }

    fun editLocation(location: LocationSyncable) {
        // TODO
        // appRepos .nowEditing = location
        nav.navigate(NavPath.MODIFY_LOCATION)
    }

    fun openDayOverview(date: LocalDate) {
        nav.navigate(NavPath.DAY_OVERVIEW.with(date.toEpochDay()))
    }

    fun fullScreenTodo(todo: TodoSyncable) {
        nav.navigate(NavPath.Menu.Todo.DETAILS.with(todo.id))
    }
    fun getPerson(onResolve: (Long?)->Unit) {
        activityScopedState.contactsRepo.selectMode.value = true
        nav.navigateForResult(
            NavPath.Menu.CONTACTS,
            "person",
            onComplete = { it: Long? ->
                onResolve(it)
                activityScopedState.contactsRepo.selectMode.value = false
            }
        )
    }

    fun returnContact(id: Long?) {
        nav.previousBackStackEntry?.savedStateHandle?.set("person", id)
        activityScopedState.contactsRepo.selectMode.value = false
        nav.popBackStack()
    }

    fun openStreak(streak: StreakExtendable.StreakItem) {
        val now = streak.timespan.now()
        activitySRenderEventcopedState.streakRepo.days.value = (now.minus(20)..now).reversed().toList()
        activityScopedState.streakRepo.scrollStateSubScreen.requestScrollToItem(0)
        nav.navigate(NavPath.Menu.Streak.FULL_SCREEN_STREAK.with(streak.id))
    }
    fun openStreakEditing(streak: StreakExtendable.StreakItem) {
        // TODO Streak View Model to Streak
        activityScopedState.streakRepo.editingStreak.update { streak }
        nav.navigate(NavPath.Menu.Streak.EDIT_SCREEN_STREAK)
    }
}