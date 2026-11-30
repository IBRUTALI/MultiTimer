package com.ighorosipov.multitimer.navigation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.ighorosipov.core_android_service.notification.ActivityIntentProvider
import com.ighorosipov.domain.timer.notification.NotificationTarget
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ActivityIntentProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ActivityIntentProvider {

    override fun intentFor(target: NotificationTarget): PendingIntent {
        val uri = when (target) {
            NotificationTarget.Timers -> "multitimer://timers".toUri()
            is NotificationTarget.TimerDetail -> "multitimer://timer?id=${target.id}".toUri()
            NotificationTarget.Stopwatch -> "multitimer://stopwatch".toUri()
        }

        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val requestCode = target.requestCode()

        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun NotificationTarget.requestCode(): Int = when (this) {
        is NotificationTarget.Timers -> 0
        is NotificationTarget.TimerDetail -> id.hashCode()
        is NotificationTarget.Stopwatch -> 1
    }
}