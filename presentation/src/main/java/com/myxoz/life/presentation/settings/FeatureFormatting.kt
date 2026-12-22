package com.myxoz.life.presentation.settings

import com.myxoz.life.lifecore.settings.Feature

enum class FeatureFormatting(
    val displayName: String,
    val description: String
) {
    AutoDetectCalls(
        "Anruferfassung",
        "Automatische Vorschläge für Anrufe im Kalender basierend auf deinen vergangenen Telefonaten",
    ),
    AutoDetectWhatsAppCalls(
        "WhatsApp-Anruferfassung",
        "Wie ${AutoDetectCalls.displayName}, aber für auch WhatsApp. Diese Einstellung fängt nur die Anruf Benachrichtigungen von \"WhatsApp\" (com.whatsapp) ab. Wenn diese App nicht installiert ist, ist diese Option funktionslos.",
    ),
    AutoDetectSleep(
        "Schlafenszeiterfassung",
        "Automatische Vorschläge für Schlafenszeiten im Kalender basierend auf Nutzungszeiten",
    ),
    MapBoxLocation(
        "MapBox Standort",
        "Zeige den aktuellen Standort in MapBox an",
    ),
    StepCounting(
        "Schritterfassung",
        "Schritterfassung im Kalenderfeed, als auch in der Tageszusammenfassung, braucht eine " +
                "Vordergrundbenachrichtigung, um zu funktionieren, deaktiviere wenn dann die Benachrichtigungskategorie, aber nicht generell Benachrichtigungen",
    ),
    ScreenTime(
        "Bildschirmzeiterfassung",
        "Zum erfassen der Bildschirmzeit im Kalenderfeed, auf der Tagesübersichtsseite und bei der Tageszusammenfassung",
    ),
    CallFromLife(
        "Anrufe aus Life",
        "Anrufe können direkt aus der App ausgeführt werden, andernfalls" +
                " wird man in die Telefonapp mit eingetippter Nummer weitergeleitet",
    ),
    AddNewPerson(
        "Kontaktvorschläge",
        "In den Kontakten werden über den Life Kontakten zusätzliche Kontakte deines Handys angezigt, " +
                "zudem wird erkannt, ob Life Kontakte in den Telefonkontakten gespeichert sind und ein Vorschlag zum Einspeichern auf der Profilseite gemacht",
    ),
    ReadPaymentNotifications(
        "Bargeldlose Bezahlungen im Feed anzeigen",
        "Diese Einstellung fängt nur die Benachrichtigungen von \"Digitales Bezahlen\" (de.fiduciagad.android.wlwallet) ab. Wenn diese App nicht installiert ist, ist diese Option funktionslos",
    ),
    LifeAlarmClock(
        "Wecker",
        "Ermöglicht es Wecker zum Aufstehen zu stellen. Dafür muss einerseits ein exakter Alarm gestellt werden (${PermissionFormatting.AlarmAndTimers.displayName}) als auch eine Vollbildbenachrichtigung (${PermissionFormatting.Notifications.displayName}) zu dem  Zeitpunkt versendet werden.",
    ),
    SyncWithServer(
        "Serversync",
        "Syncronisiert alle Daten mit dem Server, nur für meine private Nutzung",
    );
    companion object {
        fun Feature.formattable(): FeatureFormatting = when(this) {
            Feature.AutoDetectPhoneCalls -> AutoDetectCalls
            Feature.AutoDetectWhatsAppCalls -> AutoDetectWhatsAppCalls
            Feature.AutoDetectSleep -> AutoDetectSleep
            Feature.ShowLocationOnMap -> MapBoxLocation
            Feature.StepCounting -> StepCounting
            Feature.ScreenTime -> ScreenTime
            Feature.CallFromLife -> CallFromLife
            Feature.AddNewPerson -> AddNewPerson
            Feature.ReadPaymentNotifications -> ReadPaymentNotifications
            Feature.LifeAlarmClock -> LifeAlarmClock
            Feature.SyncWithServer -> SyncWithServer
        }
    }
}