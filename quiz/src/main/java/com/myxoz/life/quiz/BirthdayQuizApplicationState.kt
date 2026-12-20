package com.myxoz.life.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.stored.QuizStored
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.random.Random
import kotlin.random.nextInt

class BirthdayQuizApplicationState(peopleInterface: PeopleInterface, settings: CompositionSettings): ViewModel() {
    internal var cachedValue: BirthdayQuiz? = null
    private val allPeople = peopleInterface.getAllPeople()
    private val changeFlow = MutableStateFlow(0)
    internal val currentStreak = settings.localSettings.getAsWritableMutableState(QuizStored.BirthdayStreak.key, 0)
    internal val questionFlow = combine(allPeople, changeFlow) { people, _ ->
        val randomValue = Random.nextDouble()
        val allPeopleWithBirthdays = people.filter { it.birthday != null }
        if (allPeopleWithBirthdays.isEmpty()) return@combine null
        when {
            randomValue < 0.30 -> { // Age
                val person = allPeopleWithBirthdays.random()
                val offset = Random.nextInt(-5..0)
                if (randomValue < 0.1) {
                    val realAge = ChronoUnit.YEARS.between(person.birthday!!, LocalDate.now()).toInt()
                    BirthdayQuiz.PersonToAge(
                        person,
                        (0..5).map { BirthdayQuiz.BirthdayAge(realAge + offset + it) })
                } else {
                    val realMonth = person.birthday!!.monthValue - 1
                    BirthdayQuiz.PersonToMonth(person, (0..5).map {
                        BirthdayQuiz.BirthdayMonth(Math.floorMod(realMonth + offset + it, 12) + 1)
                    })
                }
            }

            else -> { // Person to Date
                val person = allPeopleWithBirthdays.random()
                val birthday = person.birthday!!
                val candidates = allPeopleWithBirthdays
                    .filter {
                        val date = it.birthday!!
                        date.monthValue != birthday.monthValue || date.dayOfMonth != birthday.dayOfMonth
                    }
                    .asSequence()
                    .map {
                        val candidateBirthday = it.birthday!!
                        val diff = abs(candidateBirthday.dayOfYear - birthday.dayOfYear)
                        val dayDiff = if (diff > 182) 365 - diff else diff
                        val score =
                            (5f - dayDiff / 365f * 10f) + // Value between 0-ca. 5 how close the birthday is
                                    (if (candidateBirthday.dayOfMonth == birthday.dayOfMonth || candidateBirthday.month == birthday.month) 1 else 0) +
                                    // Both is not possible
                                    Random.nextDouble()
                        it to score
                    }
                    .sortedByDescending { it.second }
                    .distinctBy {
                        val date = it.first.birthday!!
                        date.monthValue to date.dayOfMonth
                    }
                    .take(20)
                    .shuffled()
                    .map { it.first }
                    .take(5)
                    .plus(person)
                    .shuffled()
                    .toList()

                if (randomValue < 0.8)
                    BirthdayQuiz.PersonToDate(
                        person,
                        candidates.mapNotNull {
                            BirthdayQuiz.BirthdayDate.of(
                                it.birthday ?: return@mapNotNull null
                            )
                        }.sortedBy { it.month * 100 + it.date }
                    )
                else
                    BirthdayQuiz.DateToPerson(
                        BirthdayQuiz.BirthdayDate.of(birthday),
                        candidates
                    )
            }
        }
    }.subscribeToColdFlow(viewModelScope, null)
    internal fun answered(correct: Boolean) {
        changeFlow.update { it+1 }
        currentStreak.update { if(correct) it+1 else 0 }
    }
}