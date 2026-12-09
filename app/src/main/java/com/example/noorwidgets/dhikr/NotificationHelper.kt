package com.example.noorwidgets.dhikr

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.noorwidgets.data.model.DhikrAlertStyle
import com.example.noorwidgets.data.model.DhikrPhrase
import com.example.noorwidgets.ui.MainActivity

object NotificationHelper {

    const val CHANNEL_ID_DHIKR = "dhikr_reminders"
    const val NOTIFICATION_ID_DHIKR = 4001

    fun ensureDhikrChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID_DHIKR) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID_DHIKR,
                "Tasbih & Salawat Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic gentle Dhikr and Salawat reminders (isolated from Adhan alerts)"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun postDhikrNotification(
        context: Context,
        phrase: DhikrPhrase,
        dailyCount: Int,
        alertStyle: DhikrAlertStyle
    ) {
        ensureDhikrChannel(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val recitedIntent = PendingIntent.getBroadcast(
            context,
            4001,
            Intent(context, DhikrActionReceiver::class.java).apply {
                action = DhikrActionReceiver.ACTION_RECITED_INCREMENT
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_DHIKR)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("${phrase.category.displayName} · Today: $dailyCount")
            .setContentText(phrase.arabic)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${phrase.arabic}\n${phrase.transliteration}")
            )
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(alertStyle == DhikrAlertStyle.SILENT)
            .addAction(0, "Recited (+1)", recitedIntent)

        when (alertStyle) {
            DhikrAlertStyle.SILENT -> builder.setSilent(true)
            DhikrAlertStyle.VIBRATE -> builder.setVibrate(longArrayOf(0, 120, 80, 120))
            DhikrAlertStyle.GENTLE_CHIME, DhikrAlertStyle.VOICE_CLIP -> Unit
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DHIKR, builder.build())
        }
    }

    fun dismissDhikrNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_DHIKR)
    }
}
