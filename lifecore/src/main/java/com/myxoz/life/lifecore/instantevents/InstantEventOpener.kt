package com.myxoz.life.lifecore.instantevents

import android.app.PendingIntent

abstract class InstantEventOpener{
    abstract fun openIntent(pendingIntent: PendingIntent)
}
