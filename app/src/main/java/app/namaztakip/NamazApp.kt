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
        app.namaztakip.ui.theme.ThemeStore.load(this)
        createChannels()
        schedulePeriodicRefresh()
    }

    private fun createChannels() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_BEFORE, "Vakit yaklaşıyor", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Vakte X dakika kala hatırlatma"
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_KERAHAT, "Kerahat vakti uyarısı", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Namaz kılınması mekruh olan vakit başladığında uyarır"
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_DAILY, "Günün ayeti, hadisi ve duası", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Her sabah kısa bir ayet, hadis veya dua"
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_CUMA, "Cuma hatırlatması", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Cuma sabahı Kehf sûresi, salavat ve cuma namazı hatırlatması"
            }
        )
        app.namaztakip.alarm.Sounds.ensureChannels(this)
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
        const val CHANNEL_KERAHAT = "kerahat"
        const val CHANNEL_CUMA = "cuma"
        const val CHANNEL_DAILY = "daily"
        const val CHANNEL_ALARM = "alarm_v1"
        const val CHANNEL_PIN = "pinned_v2"
    }
}

val Context.repo: Repository get() = (applicationContext as NamazApp).repo
