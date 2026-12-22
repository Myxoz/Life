package com.myxoz.life.menu.suboptions

import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.interfaces.PeopleInterface.Companion.ME_ID

internal object ItemLists {
    val mainMenu = listOf(
        SubOption(R.drawable.birthday, "Geburtstags Quiz", NavPath.Menu.BirthdayQuiz),
        SubOption(R.drawable.streak_icon, "Streaks", NavPath.Menu.Streak.AllStreaks),
        SubOption(R.drawable.alarm_clock, "Wecker", NavPath.Menu.Alarm.AlarmClock),
        SubOption(R.drawable.github, "Repositories", NavPath.Menu.Repos.AllRepos),
        SubOption(R.drawable.graph, "Social Graph", NavPath.Menu.SocialGraph),
        SubOption(R.drawable.bank_transfer, "Transaktionen", NavPath.Transactions.Feed),
        SubOption(R.drawable.location, "Life Maps", NavPath.Menu.Map()),
        SubOption(R.drawable.menu, "Weitere", NavPath.Menu.More.Settings.MainSettings),
        SubOption(R.drawable.contacts, "Kontakte", NavPath.Menu.Contacts.List),
    )
    val moreMenu = listOf(
        SubOption(R.drawable.settings, "Einstellungen", NavPath.Menu.More.Settings.MainSettings),
        SubOption(R.drawable.debug, "Debug", NavPath.Menu.More.Debug),
        SubOption(R.drawable.info, "Informationen", NavPath.Menu.More.Information),
        SubOption(R.drawable.contacts, "Ich", NavPath.Menu.Contacts.SpecificPerson.FullScreen(ME_ID)),
    )
    val settings = listOf(
        SubOption(R.drawable.settings, "Berechtigungen", NavPath.Menu.More.Settings.Permissions),
        SubOption(R.drawable.settings, "Preferences", NavPath.Menu.More.Settings.Preferences)
    )
}