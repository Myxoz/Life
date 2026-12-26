package com.myxoz.life.activities

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myxoz.life.MainActivity
import com.myxoz.life.alarm.alarming.AlarmingScreen
import com.myxoz.life.alarm.alarming.AlarmingViewModel
import com.myxoz.life.android.MainApplication
import com.myxoz.life.background.alarm.AlarmReceiver
import com.myxoz.life.core.plus
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.navigation.LocalNavigationProvider
import com.myxoz.life.lifecore.navigation.addNavigateToRouteExtra
import com.myxoz.life.lifeui.providers.LocalColors
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.reusedcompose.systemColorScheme
import com.myxoz.life.storage.DatabaseInterfacable
import com.myxoz.life.storage.stored.AlarmSound
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import java.time.LocalDate
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.minutes

class AlarmActivity: ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null

    val repos by lazy { (application as? MainApplication)?.dbInterface }
    val aggregator by lazy { (application as? DatabaseInterfacable)?.dbInterface?.aggregators?.alarmAggregators }
    val alarmScheduler by lazy { (application as? AlarmReceiver.AlarmHandler)?.alarmScheduler }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        // wake the screen
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )

        startAlarmSound(aggregator?.sound?.value?.value)
        val alarmNavigation = object: LocalNavigationProvider {
            override fun navigate(route: NavPath, popupToHomeIfNecessary: Boolean) {
                val intent = Intent(applicationContext, MainActivity::class.java)
                intent.addNavigateToRouteExtra(route)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            }
            override fun openCalendarAt(date: LocalDate) = navigate(NavPath.Home)
            override fun <T> navigateForResult(route: NavPath, callback: (T) -> Unit) = navigate(route) // Not supported
            override fun back() = finishAffinity()
            override fun <T : NavPath> fullyNavigatedTo(destination: KClass<T>): Flow<Boolean> = flowOf(true)
        }
        val repo = repos ?: return

        setContent {
            val alarmingViewModel = viewModel {
                AlarmingViewModel(
                    repo.locationInterface,
                    repo.calendarInterface,
                    this@AlarmActivity::dismissAlarm,
                    this@AlarmActivity::snoozeAlarm,

                )
            }
            val colorScheme = systemColorScheme()
            CompositionLocalProvider(
                LocalColors provides colorScheme,
                LocalNavigation provides alarmNavigation
            ) {
                AlarmingScreen(alarmingViewModel)
            }
        }
    }

    private fun startAlarmSound(preferedSound: AlarmSound?) {
        // Get default alarm URI
        val alertUri = resolveAlarmUri(application, preferedSound?.uri)

        mediaPlayer = MediaPlayer().apply {
            setDataSource(applicationContext, alertUri)
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            isLooping = true
            try {
                prepare()
                start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Vibrate the phone
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        val pattern = longArrayOf(0, 500, 500)
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }
    fun resolveAlarmUri(context: Context, preferred: Uri?): Uri {
        if (preferred != null) {
            val ringtone = RingtoneManager.getRingtone(context, preferred)
            if (ringtone != null) {
                return preferred
            }
        }

        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
    }

    private fun dismissAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        vibrator.cancel() // stop looping vibration
        killNotification()
        alarmScheduler?.resetAlarm(applicationContext)
        finishAndRemoveTask()
    }

    private fun snoozeAlarm() {
        dismissAlarm()
        killNotification()

        alarmScheduler?.setAlarm(Instant.now() + 2.minutes, this)
        finishAndRemoveTask()
    }

    private fun killNotification(){
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(161)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}