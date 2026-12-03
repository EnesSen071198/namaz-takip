package app.namaztakip.alarm

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager

/**
 * Namaz vaktinde telefonu sessize alır, süre bitince eski moduna döndürür.
 * "Rahatsız Etmeyin erişimi" verildiyse tam sessiz, verilmediyse titreşim moduna alınır.
 * Kullanıcı arada modu kendisi değiştirdiyse geri yükleme yapılmaz.
 */
object SilentMode {
    private const val PREFS = "silent_mode"
    private const val KEY_PREV = "prev"
    private const val KEY_SET = "set"

    fun hasDndAccess(context: Context): Boolean =
        context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

    /** @return uygulanan mod (SILENT/VIBRATE) ya da zaten sessizse null */
    fun enable(context: Context): Int? {
        val am = context.getSystemService(AudioManager::class.java)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = am.ringerMode
        if (current != AudioManager.RINGER_MODE_NORMAL && !prefs.contains(KEY_SET)) return null
        val target = if (hasDndAccess(context)) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_VIBRATE
        return try {
            if (!prefs.contains(KEY_PREV)) prefs.edit().putInt(KEY_PREV, current).apply()
            am.ringerMode = target
            prefs.edit().putInt(KEY_SET, target).apply()
            target
        } catch (_: SecurityException) {
            null
        }
    }

    fun restore(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val prev = prefs.getInt(KEY_PREV, -1)
        val set = prefs.getInt(KEY_SET, -1)
        prefs.edit().clear().apply()
        if (prev < 0 || set < 0) return
        val am = context.getSystemService(AudioManager::class.java)
        if (am.ringerMode != set) return
        try {
            am.ringerMode = prev
        } catch (_: SecurityException) {
        }
    }

    fun isActive(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).contains(KEY_SET)
}
