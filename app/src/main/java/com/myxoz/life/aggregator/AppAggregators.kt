package com.myxoz.life.aggregator

import com.myxoz.life.storage.interfaces.DatabaseInterface

class AppAggregators internal constructor(
    repos: DatabaseInterface
) {
    val peopleAggregator = repos.aggregators.
    val calendarAggregator = CalendarAggregator(repos)
    val streakAggregator = StreakAggregator(repos)
}