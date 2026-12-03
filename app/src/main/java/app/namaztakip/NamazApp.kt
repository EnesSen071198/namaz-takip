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
    }
}

val Context.repo: Repository get() = (applicationContext as NamazApp).repo
