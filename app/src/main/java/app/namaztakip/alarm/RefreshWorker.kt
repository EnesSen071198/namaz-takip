package app.namaztakip.alarm

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.namaztakip.repo
import app.namaztakip.widget.WidgetUpdater

/** İnternet olduğunda önbelleği tazeler (10 günden az veri kaldıysa yeni 30 gün çeker). */
class RefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val result = applicationContext.repo.refresh()
        AlarmScheduler.scheduleAll(applicationContext)
        WidgetUpdater.updateAll(applicationContext)
        return if (result.isSuccess) Result.success() else Result.retry()
    }

    companion object {
        fun enqueueOnce(context: Context) {
            val request = OneTimeWorkRequestBuilder<RefreshWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("refresh_once", ExistingWorkPolicy.KEEP, request)
        }
    }
}
