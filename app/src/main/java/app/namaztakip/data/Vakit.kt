package app.namaztakip.data

/** Günün 6 vakti. Güneş bir namaz vakti değildir (kerahat), takip edilmez. */
enum class Vakit(val label: String, val prayerLabel: String, val isPrayer: Boolean) {
    IMSAK("İmsak", "Sabah", true),
    GUNES("Güneş", "Güneş", false),
    OGLE("Öğle", "Öğle", true),
    IKINDI("İkindi", "İkindi", true),
    AKSAM("Akşam", "Akşam", true),
    YATSI("Yatsı", "Yatsı", true);

    companion object {
        val prayers = entries.filter { it.isPrayer }
    }
}
