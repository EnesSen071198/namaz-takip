package app.namaztakip.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri

/** Vakit bildirimi ve alarm için seçilebilir sesler. */
data class SoundOption(val key: String, val label: String, val group: String, val credit: String? = null)

object Sounds {
    val options = listOf(
        SoundOption("default", "Telefonun bildirim sesi", "Sistem"),
        SoundOption("ezan_mekke", "Ezan · Mekke, Mescid-i Haram", "Ezan", "Wikimedia Commons, CC BY 3.0"),
        SoundOption("ezan_halep", "Ezan · Sabah Fahri (Halep)", "Ezan", "Wikimedia Commons, kamu malı"),
        SoundOption("ezan_kazakistan", "Ezan · Kazakistan, Şalkar", "Ezan", "Wikimedia Commons, CC BY-SA 4.0"),
        SoundOption("ezan_malmo", "Ezan · Malmö, bayram sabahı", "Ezan", "Wikimedia Commons, CC BY 3.0"),
        SoundOption("snd_kanun_hicaz", "Kanun · Hicaz", "Makam ezgileri"),
        SoundOption("snd_kanun_nihavend", "Kanun · Nihavend", "Makam ezgileri"),
        SoundOption("snd_ud_rast", "Ud · Rast", "Makam ezgileri"),
        SoundOption("snd_ud_saba", "Ud · Saba", "Makam ezgileri"),
        SoundOption("snd_ney_ussak", "Ney · Uşşak", "Makam ezgileri"),
        SoundOption("snd_ney_segah", "Ney · Segâh", "Makam ezgileri"),
        SoundOption("snd_kase", "Kristal kâse", "Sakin sesler"),
        SoundOption("snd_arp", "Arp esintisi", "Sakin sesler"),
        SoundOption("snd_kutu", "Müzik kutusu", "Sakin sesler"),
        SoundOption("snd_marimba", "Ahşap tınısı", "Sakin sesler"),
        SoundOption("snd_ney", "Ney esintisi", "Sakin sesler"),
        SoundOption("snd_sabah", "Hicaz melodisi", "Sakin sesler"),
        SoundOption("snd_can", "Yumuşak çan", "Sakin sesler"),
        SoundOption("snd_zil", "Kristal zil", "Sakin sesler"),
        SoundOption("snd_damla", "Su damlası", "Sakin sesler"),
        SoundOption("silent", "Sessiz (sadece titreşim)", "Sistem"),
    )

    private fun prefs(c: Context) = c.getSharedPreferences("sound", Context.MODE_PRIVATE)

    /** Seçili ses anahtarı veya "custom". */
    fun selected(c: Context): String {
        val k = prefs(c).getString("key", "default")!!
        // Kaldırılan bir ses seçiliyse telefonun varsayılan sesine dön.
        return if (k in listOf("default", "silent", "custom") || rawId(c, k) != 0) k else "default"
    }
    fun customUri(c: Context): Uri? = prefs(c).getString("custom", null)?.let(Uri::parse)
    fun customName(c: Context): String? = prefs(c).getString("custom_name", null)

    /** Uygulamada bulunan (derlemeye girmiş) sesler. */
    fun available(c: Context) = options.filter { it.key == "default" || it.key == "silent" || rawId(c, it.key) != 0 }

    private fun rawId(c: Context, key: String) = c.resources.getIdentifier(key, "raw", c.packageName)

    fun uriFor(c: Context, key: String): Uri? = when (key) {
        "default" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        "silent" -> null
        "custom" -> customUri(c)
        else -> rawId(c, key).takeIf { it != 0 }?.let { Uri.parse("android.resource://${c.packageName}/$it") }
    }

    fun select(c: Context, key: String, custom: Uri? = null, customName: String? = null) {
        prefs(c).edit().putString("key", key).apply {
            if (custom != null) putString("custom", custom.toString()).putString("custom_name", customName)
        }.apply()
        ensureChannels(c)
    }

    /**
     * Telefondaki herhangi bir ses dosyasını (mp3, m4a, ogg…) uygulamanın içine kopyalar.
     * Bildirim kanalı dosyayı okuyabilsin diye FileProvider adresi verilir ve sistem uygulamalarına okuma izni tanınır.
     */
    fun importFile(c: Context, src: Uri): Uri? = runCatching {
        val dir = java.io.File(c.filesDir, "sounds").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val f = java.io.File(dir, "ozel_${System.currentTimeMillis()}.audio")
        c.contentResolver.openInputStream(src)!!.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        val uri = androidx.core.content.FileProvider.getUriForFile(c, c.packageName + ".sounds", f)
        grantSystem(c, uri)
        uri
    }.getOrNull()

    private fun grantSystem(c: Context, uri: Uri) {
        listOf("com.android.systemui", "android").forEach {
            runCatching { c.grantUriPermission(it, uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }

    fun displayName(c: Context, uri: Uri): String? = runCatching {
        c.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0)?.substringBeforeLast('.') else null
        }
    }.getOrNull()

    private fun suffix(c: Context): String {
        val k = selected(c)
        return if (k == "custom") "custom_" + (customUri(c)?.toString()?.hashCode()?.toUInt() ?: 0u) else k
    }

    fun vakitChannel(c: Context): String { ensureChannels(c); return "vakit_" + suffix(c) }
    fun alarmChannel(c: Context): String { ensureChannels(c); return "alarm_" + suffix(c) }

    /** Ses kanala bağlıdır; ses değişince eski kanallar silinip yenisi açılır. */
    fun ensureChannels(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        val s = suffix(c)
        val vakitId = "vakit_$s"
        val alarmId = "alarm_$s"
        nm.notificationChannels.forEach { ch ->
            val id = ch.id
            if ((id.startsWith("vakit") && id != vakitId) || (id.startsWith("alarm") && id != alarmId)) nm.deleteNotificationChannel(id)
        }
        customUri(c)?.takeIf { it.authority == c.packageName + ".sounds" }?.let { grantSystem(c, it) }
        if (nm.getNotificationChannel(vakitId) == null) {
            val uri = uriFor(c, selected(c))
            nm.createNotificationChannel(
                NotificationChannel(vakitId, "Vakit girişi", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Namaz vakti girdiğinde bildirim"
                    setSound(uri, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    enableVibration(true)
                }
            )
        }
        if (nm.getNotificationChannel(alarmId) == null) {
            val key = selected(c)
            val uri = if (key == "default") {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            } else uriFor(c, key)
            nm.createNotificationChannel(
                NotificationChannel(alarmId, "Alarm (çalar saat)", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Kapatılana kadar çalan vakit alarmı"
                    setSound(uri, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 800, 400, 800)
                    setBypassDnd(true)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
            )
        }
    }
}
