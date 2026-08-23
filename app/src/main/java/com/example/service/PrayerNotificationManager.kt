package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.PrayerType

class PrayerNotificationManager(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Ezan & Vakit Kanalı
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "Namaz Vakitleri & Ezan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Namaz vakti girdiğinde ezan ve sesli bildirim uyarısı"
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }

            // Vakit Öncesi Hatırlatıcı Kanalı
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                "Vakit Öncesi Hatırlatıcı",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Namaz vaktine 15-30 dakika kala hazırlık uyarısı"
                enableLights(true)
                lightColor = Color.CYAN
            }

            notificationManager.createNotificationChannel(prayerChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }

    fun showPrayerAlert(prayerType: PrayerType, prayerTime: String, cityName: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("🕌 ${prayerType.turkishName} Vakti Girdi! ($prayerTime)")
            .setContentText("$cityName için ${prayerType.turkishName} ezanı okunuyor. Haydi namaza, haydi kurtuluşa!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$cityName için ${prayerType.turkishName} vakti ($prayerTime) girdi.\n\n\"Namaz, müminin miracı ve dinin direğidir.\" Hayırlı ve huzurlu ibadetler dileriz.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_PRAYER, notification)
    }

    fun showTestNotification(prayerName: String = "İkindi", timeStr: String = "15:45", cityName: String = "İstanbul") {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🔔 Huzur Vakti Bildirim Testi: $prayerName ($timeStr)")
            .setContentText("Bildirim sisteminiz ve ezan hatırlatıcıları sorunsuz çalışıyor.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("✅ Bildirim ve Ezan Servisi Aktif!\n$cityName için namaz vakti girdiğinde ve vakit öncesinde zamanında uyarılacaksınız.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_TEST, notification)
    }

    companion object {
        const val CHANNEL_PRAYER = "huzur_prayer_channel"
        const val CHANNEL_REMINDER = "huzur_reminder_channel"
        const val NOTIFICATION_ID_PRAYER = 1001
        const val NOTIFICATION_ID_TEST = 1002
    }
}
