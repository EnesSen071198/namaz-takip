package app.namaztakip.content

enum class QuizCategory(val label: String, val emoji: String) {
    IBADET("İbadet ve Fıkıh", "🕌"),
    KURAN("Kur'an-ı Kerim", "📖"),
    PEYGAMBER("Peygamberler", "🌙"),
    SIYER("Siyer ve Tarih", "🏜️"),
    GENEL("Genel Kültür", "💡"),
}

/** answer: doğru seçeneğin indeksi (0-3). Seçenekler oyunda karıştırılır. */
data class Question(val category: QuizCategory, val text: String, val options: List<String>, val answer: Int, val note: String = "")

object QuizBank {
    private fun q(c: QuizCategory, t: String, a: String, b: String, cc: String, d: String, ans: Int = 0, note: String = "") =
        Question(c, t, listOf(a, b, cc, d), ans, note)

    private val I = QuizCategory.IBADET
    private val K = QuizCategory.KURAN
    private val P = QuizCategory.PEYGAMBER
    private val S = QuizCategory.SIYER
    private val G = QuizCategory.GENEL

    val all = listOf(
        // İbadet ve Fıkıh
        q(I, "Günde kaç vakit namaz farzdır?", "5", "3", "4", "6"),
        q(I, "Sabah namazının farzı kaç rekâttır?", "2", "4", "3", "1"),
        q(I, "Akşam namazının farzı kaç rekâttır?", "3", "2", "4", "5"),
        q(I, "Öğle namazı toplam kaç rekâttır (sünnetler dahil)?", "10", "8", "12", "6", note = "4 ilk sünnet, 4 farz, 2 son sünnet."),
        q(I, "Yatsı namazından sonra kılınan, vacip olan namaz hangisidir?", "Vitir", "Teravih", "Duha", "Evvâbîn"),
        q(I, "Namazın dışındaki farzlarından (şartlarından) biri hangisidir?", "Kıbleye yönelmek", "Rükû", "Kıraat", "Secde", note = "Rükû, kıraat ve secde namazın içindeki farzlardır (rükünler)."),
        q(I, "Abdestin farzı kaçtır (Hanefî mezhebine göre)?", "4", "6", "3", "5", note = "Yüzü yıkamak, kolları dirseklerle yıkamak, başın dörtte birini meshetmek, ayakları topuklarla yıkamak."),
        q(I, "Su bulunamadığında abdest yerine ne yapılır?", "Teyemmüm", "Gusül", "Mesh", "İstinca"),
        q(I, "Namazda yapılan bir hata sebebiyle sonda yapılan secdeye ne denir?", "Sehiv secdesi", "Tilavet secdesi", "Şükür secdesi", "Kaza secdesi"),
        q(I, "Cuma namazının farzı kaç rekâttır?", "2", "4", "3", "6"),
        q(I, "Bayram namazı hangi hükümdedir (Hanefî)?", "Vacip", "Farz", "Sünnet", "Müstehap"),
        q(I, "Zekât, kırk malın kaçta biri olarak verilir?", "Kırkta bir", "Onda bir", "Yirmide bir", "Beşte bir"),
        q(I, "Ramazan orucu hicretin kaçıncı yılında farz kılındı?", "2.", "1.", "5.", "10."),
        q(I, "Namaza başlarken alınan tekbire ne denir?", "İftitah tekbiri", "Teşrik tekbiri", "İntikal tekbiri", "Ziyade tekbiri"),
        q(I, "Kur'an'da secde ayeti okunduğunda yapılan secdeye ne denir?", "Tilavet secdesi", "Sehiv secdesi", "Şükür secdesi", "Nafile secde"),
        // Kur'an
        q(K, "Kur'an-ı Kerim kaç sureden oluşur?", "114", "110", "120", "99"),
        q(K, "Kur'an'ın ilk suresi hangisidir?", "Fâtiha", "Bakara", "Alak", "İhlâs"),
        q(K, "İlk inen ayetler hangi surededir?", "Alak", "Fâtiha", "Müddessir", "Bakara"),
        q(K, "Kur'an'ın en uzun suresi hangisidir?", "Bakara", "Âl-i İmrân", "Nisâ", "Yâsîn"),
        q(K, "Kur'an'ın en kısa suresi hangisidir?", "Kevser", "İhlâs", "Asr", "Nasr"),
        q(K, "Başında besmele bulunmayan sure hangisidir?", "Tevbe", "Fâtiha", "Neml", "Mülk", note = "Neml suresinde ise besmele iki kez geçer."),
        q(K, "\"Kur'an'ın kalbi\" olarak bilinen sure hangisidir?", "Yâsîn", "Mülk", "Rahmân", "Fetih"),
        q(K, "Kur'an kaç cüzden oluşur?", "30", "40", "20", "114"),
        q(K, "Ayetü'l-Kürsî hangi surededir?", "Bakara", "Âl-i İmrân", "Yâsîn", "Mülk"),
        q(K, "Kur'an hangi ayda indirilmeye başlandı?", "Ramazan", "Recep", "Şaban", "Muharrem"),
        q(K, "Kur'an'ın indirildiği gece hangisidir?", "Kadir Gecesi", "Miraç Kandili", "Berat Kandili", "Regaip Kandili"),
        q(K, "Kur'an'ı kitap hâlinde (mushaf) ilk kez toplatan halife kimdir?", "Hz. Ebû Bekir", "Hz. Ömer", "Hz. Osman", "Hz. Ali", note = "Hz. Osman döneminde ise çoğaltılıp merkezlere gönderildi."),
        // Peygamberler
        q(P, "İlk insan ve ilk peygamber kimdir?", "Hz. Âdem", "Hz. Nuh", "Hz. İbrahim", "Hz. İdris"),
        q(P, "Kâbe'yi oğluyla birlikte yeniden inşa eden peygamber kimdir?", "Hz. İbrahim", "Hz. Musa", "Hz. Davud", "Hz. Süleyman"),
        q(P, "Tufan ve gemi kıssasıyla bilinen peygamber kimdir?", "Hz. Nuh", "Hz. Hud", "Hz. Salih", "Hz. Lut"),
        q(P, "Balığın karnında kalan peygamber kimdir?", "Hz. Yunus", "Hz. Yusuf", "Hz. Eyüp", "Hz. Zekeriya"),
        q(P, "Sabrıyla tanınan, ağır hastalıklarla imtihan edilen peygamber kimdir?", "Hz. Eyüp", "Hz. Yakup", "Hz. İshak", "Hz. Şuayb"),
        q(P, "Tevrat hangi peygambere indirildi?", "Hz. Musa", "Hz. Davud", "Hz. İsa", "Hz. İbrahim"),
        q(P, "Zebur hangi peygambere indirildi?", "Hz. Davud", "Hz. Süleyman", "Hz. Musa", "Hz. Yahya"),
        q(P, "Kur'an'da adı geçen peygamber sayısı kaçtır?", "25", "12", "40", "99"),
        q(P, "Kuyuya atılan ve sonra Mısır'a vezir olan peygamber kimdir?", "Hz. Yusuf", "Hz. Musa", "Hz. Harun", "Hz. Yakup"),
        q(P, "Hz. Muhammed'in (s.a.v.) annesinin adı nedir?", "Âmine", "Hatice", "Halime", "Fâtıma"),
        // Siyer ve Tarih
        q(S, "Hz. Peygamber hangi yılda doğdu?", "571", "610", "622", "632"),
        q(S, "Mekke'den Medine'ye hicret hangi yılda gerçekleşti?", "622", "610", "630", "571"),
        q(S, "İlk vahiy hangi mağarada geldi?", "Hira", "Sevr", "Uhud", "Kehf"),
        q(S, "Hicret sırasında saklanılan mağara hangisidir?", "Sevr", "Hira", "Arafat", "Safa"),
        q(S, "İlk Müslüman kadın kimdir?", "Hz. Hatice", "Hz. Aişe", "Hz. Fâtıma", "Hz. Sümeyye"),
        q(S, "Müslümanların Mekkeli müşriklerle yaptığı ilk büyük savaş hangisidir?", "Bedir", "Uhud", "Hendek", "Huneyn"),
        q(S, "Mekke hangi yılda fethedildi?", "630", "624", "628", "632"),
        q(S, "İlk halife kimdir?", "Hz. Ebû Bekir", "Hz. Ömer", "Hz. Osman", "Hz. Ali"),
        q(S, "Hicrî takvimi resmî olarak başlatan halife kimdir?", "Hz. Ömer", "Hz. Ebû Bekir", "Hz. Osman", "Hz. Ali"),
        q(S, "Kıble hangi şehirden Kâbe'ye çevrildi?", "Kudüs", "Medine", "Şam", "Taif"),
        q(S, "Ezanı ilk okuyan sahabi kimdir?", "Hz. Bilâl", "Hz. Hamza", "Hz. Zeyd", "Hz. Enes"),
        // Genel Kültür
        q(G, "İslam'ın şartı kaçtır?", "5", "6", "4", "7"),
        q(G, "İmanın şartı kaçtır?", "6", "5", "4", "7"),
        q(G, "Hac ibadeti hangi ayda yapılır?", "Zilhicce", "Ramazan", "Muharrem", "Şevval"),
        q(G, "Kurban Bayramı'nda Arafat'ta durulan güne ne denir?", "Arefe", "Terviye", "Teşrik", "Nahr"),
        q(G, "Hicrî takvimin ilk ayı hangisidir?", "Muharrem", "Ramazan", "Recep", "Şevval"),
        q(G, "Üç aylar hangileridir?", "Recep, Şaban, Ramazan", "Muharrem, Safer, Rebiülevvel", "Şevval, Zilkade, Zilhicce", "Şaban, Ramazan, Şevval"),
        q(G, "Mevlid Kandili hangi olayı anar?", "Hz. Peygamber'in doğumu", "İlk vahiy", "Miraç", "Hicret"),
        q(G, "Allah'ın 99 güzel ismine ne denir?", "Esmâ-ül Hüsnâ", "Sıfat-ı Zâtiyye", "Kelime-i Tevhid", "Kelime-i Şehâdet"),
        q(G, "Fıtır sadakası hangi ibadetle ilgilidir?", "Ramazan orucu", "Hac", "Kurban", "Cuma namazı"),
        q(G, "Medine'deki ilk mescit hangisidir?", "Kuba Mescidi", "Mescid-i Nebevî", "Kıbleteyn Mescidi", "Mescid-i Aksâ"),
    )

    fun of(category: QuizCategory?): List<Question> = if (category == null) all else all.filter { it.category == category }
}
