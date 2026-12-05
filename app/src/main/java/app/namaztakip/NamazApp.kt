package app.namaztakip

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import app.namaztakip.alarm.RefreshWorker
import app.namaztakip.data.Repository
import java.util.concurrent.TimeUnit

class NamazApp : Application() {
    lateinit var repo: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        repo = Repository(this)
        createChannels()
        schedulePeriodicRefresh()
    }

    private fun createChannels() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_VAKIT, "Vakit girişi", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Namaz vakti girdiğinde bildirim"
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_BEFORE, "Vakit yaklaşıyor", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Vakte X dakika kala hatırlatma"
            }
        )
        createAlarmChannel(nm)
        nm.deleteNotificationChannel("pinned")
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PIN, "Sabit vakit bildirimi", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Bildirim panelinde sıradaki vakti gösterir"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
        )
    }

    private fun createAlarmChannel(nm: NotificationManager) {
        val sound = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
            ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ALARM, "Alarm (çalar saat)", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Kapatılana kadar çalan vakit alarmı"
                setSound(
                    sound,
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 800, 400, 800)
                setBypassDnd(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
        )
    }

    private fun schedulePeriodicRefresh() {
        val request = PeriodicWorkRequestBuilder<RefreshWorker>(12, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork("refresh", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    companion object {
        const val CHANNEL_VAKIT = "vakit"
        const val CHANNEL_BEFORE = "before"
        const val CHANNEL_ALARM = "alarm_v1"
        const val CHANNEL_PIN = "pinned_v2"
    }
}

val Context.repo: Repository get() = (applicationContext as NamazApp).repo
