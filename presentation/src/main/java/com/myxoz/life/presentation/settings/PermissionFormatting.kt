package com.myxoz.life.presentation.settings

import com.myxoz.life.lifecore.settings.Permission

enum class PermissionFormatting(val displayName: String) {
    Location("Standort"),
    ReadCallLogs("Anrufliste"),
    PhysicalActivity("Physische Aktivität"),
    Internet("Internet"),
    ReadNotifications("Benachrichtigungen lesen"),
    UsageStats("Nutzungszeiten"),
    Contacts("Kontake"),
    Phone("Telefon"),
    Notifications("Benachrichtigungen"),
    AlarmAndTimers("Wecker & Erinnerungen");
    companion object {
        fun Permission.formattable() = when(this) {
            Permission.Location -> Location
            Permission.ReadCallLogs -> ReadCallLogs
            Permission.PhysicalActivity -> PhysicalActivity
            Permission.Internet -> Internet
            Permission.ReadNotifications -> ReadNotifications
            Permission.UsageStats -> UsageStats
            Permission.Contacts -> Contacts
            Permission.Phone -> Phone
            Permission.Notifications -> Notifications
            Permission.AlarmAndTimers -> AlarmAndTimers
        }
    }
}