package com.ighorosipov.core_android_service.notification

import android.app.PendingIntent
import com.ighorosipov.domain.timer.notification.NotificationTarget

fun interface ActivityIntentProvider {
    fun intentFor(target: NotificationTarget): PendingIntent
}