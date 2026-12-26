package app.namaztakip.data

import android.content.Context
import android.net.Uri
import app.namaztakip.repo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Yedekle / geri yükle: kılınan vakitler, kaza borcu ve uygulama tercihleri (Ramazan, zikir, tema, kısayollar)
 * tek bir JSON dosyasına yazılır. Hesap gerekmez; dosya kullanıcının seçtiği yere kaydedilir.
 */
object Backup {
    private val prefFiles = listOf("ramazan", "ui", "theme", "zikir", "quiz", "sound")

    suspend fun export(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val dao = context.repo.dao
            val prayed = dao.allPrayed()
            val root = JSONObject()
            root.put("app", "salahly").put("version", 1).put("created", System.currentTimeMillis())
            root.put("prayed", JSONArray().apply { prayed.forEach { put(JSONObject().put("d", it.date).put("v", it.vakit).put("t", it.markedAt)) } })
            root.put("kaza", JSONObject().apply { dao.allKaza().forEach { put(it.type, it.count) } })
            val prefs = JSONObject()
            prefFiles.forEach { name ->
                val o = JSONObject()
                context.getSharedPreferences(name, Context.MODE_PRIVATE).all.forEach { (k, v) ->
                    when (v) {
                        is Boolean -> o.put(k, JSONObject().put("b", v))
                        is Int -> o.put(k, JSONObject().put("i", v))
                        is Long -> o.put(k, JSONObject().put("l", v))
                        is Float -> o.put(k, JSONObject().put("f", v.toDouble()))
                        is String -> o.put(k, JSONObject().put("s", v))
                        is Set<*> -> o.put(k, JSONObject().put("ss", JSONArray(v.map { it.toString() })))
                    }
                }
                prefs.put(name, o)
            }
            root.put("prefs", prefs)
            context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(root.toString().toByteArray()) }
            prayed.size
        }
    }

    suspend fun import(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
            val root = JSONObject(text)
            require(root.optString("app") == "salahly") { "Bu dosya bir Salahly yedeği değil." }
            val dao = context.repo.dao
            val arr = root.optJSONArray("prayed") ?: JSONArray()
            val entries = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PrayedEntry(o.getString("d"), o.getString("v"), o.optLong("t"))
            }
            dao.insertPrayedAll(entries)
            root.optJSONObject("kaza")?.let { k -> k.keys().forEach { t -> dao.upsertKaza(KazaEntity(t, k.getInt(t))) } }
            root.optJSONObject("prefs")?.let { prefs ->
                prefs.keys().forEach { name ->
                    if (name !in prefFiles) return@forEach
                    val o = prefs.getJSONObject(name)
                    val ed = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit()
                    o.keys().forEach { k ->
                        val v = o.getJSONObject(k)
                        when {
                            v.has("b") -> ed.putBoolean(k, v.getBoolean("b"))
                            v.has("i") -> ed.putInt(k, v.getInt("i"))
                            v.has("l") -> ed.putLong(k, v.getLong("l"))
                            v.has("f") -> ed.putFloat(k, v.getDouble("f").toFloat())
                            v.has("s") -> ed.putString(k, v.getString("s"))
                            v.has("ss") -> ed.putStringSet(k, v.getJSONArray("ss").let { a -> (0 until a.length()).map { a.getString(it) }.toSet() })
                        }
                    }
                    ed.apply()
                }
            }
            entries.size
        }
    }
}
