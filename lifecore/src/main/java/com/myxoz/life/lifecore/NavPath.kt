@file:UseSerializers(LocalDateSerializer::class)
package com.myxoz.life.lifecore

import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifecore.serializer.LocalDateSerializer
import com.myxoz.life.storage.interfaces.BankingDisplayEntityKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

@Serializable
sealed interface NavPath {
    @Serializable
    data object Home: NavPath
    @Serializable
    data class FullScreenSyncable(val fullScreenable: FullScreenable): NavPath

    @Serializable
    data object SummarizeDay: NavPath

    @Serializable
    data object AdvancedSearch: NavPath

    object Pick {
        @Serializable
        data object Location: NavPath
    }

    @Serializable
    sealed interface FullDay: NavPath {
        val dateElseToday: LocalDate?
        @Serializable
        class Overview(override val dateElseToday: LocalDate?): FullDay

        @Serializable
        class ScreenTime(override val dateElseToday: LocalDate?): FullDay

        @Serializable
        class Transactions(override val dateElseToday: LocalDate?): FullDay
    }

    object Transactions {
        @Serializable
        data object Feed: NavPath

        @Serializable
        data class Details(val transaction: BankingDisplayEntityKey): NavPath

        @Serializable
        data object Me: NavPath
    }
    object Menu {
        @Serializable
        data object MenuItems: NavPath

        @Serializable
        data object Wrapped: NavPath

        @Serializable
        data object BirthdayQuiz: NavPath

        object Contacts {
            @Serializable
            data object List: NavPath
            @Serializable
            sealed interface SpecificPerson: NavPath {
                val personId: Long
                @Serializable
                class FullScreen(override val personId: Long): SpecificPerson
                @Serializable
                class DebtFeed(override val personId: Long): SpecificPerson
            }
        }
        @Serializable
        data object SocialGraph: NavPath

        object Alarm {
            @Serializable
            data object AlarmClock: NavPath

            @Serializable
            data object SoundSettings: NavPath
        }

        object Streak {
            @Serializable
            data object AllStreaks: NavPath

            @Serializable
            sealed interface SpecificStreak: NavPath {
                val streakId: Long
                @Serializable
                class FullScreen(override val streakId: Long): SpecificStreak

                @Serializable
                class EditStreak(override val streakId: Long): SpecificStreak
            }
        }

        @Serializable
        data class Map(val focusedLocation: Long? = null): NavPath

        object Repos {
            @Serializable
            data object AllRepos: NavPath

            @Serializable
            data class Commit(val sha: String): NavPath

            @Serializable
            data class Repo(val name: String): NavPath
        }

        object More {
            @Serializable
            data object MoreList: NavPath

            @Serializable
            data object Information: NavPath

            object Settings {
                @Serializable
                data object MainSettings: NavPath

                @Serializable
                data object Permissions: NavPath

                @Serializable
                data object Preferences: NavPath
            }

            @Serializable
            data object AI: NavPath

            @Serializable
            data object Debug: NavPath
        }

        object Todo {
            @Serializable
            data object TodoList: NavPath

            @Serializable
            data class SpecificTodo(val id: Long): NavPath
        }
    }
}