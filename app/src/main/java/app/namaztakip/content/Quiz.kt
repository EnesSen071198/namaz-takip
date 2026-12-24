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

    /** Son eklenen sorular: listenin en üstünde ve "Yeni sorular" turunda. */
    val fresh = listOf(
        // İbadet ve Fıkıh
        q(I, "Hanefî mezhebine göre vitir namazı kaç rekâttır?", "3", "1", "2", "5"),
        q(I, "İkindi namazının farzı kaç rekâttır?", "4", "2", "3", "6"),
        q(I, "Yatsı namazının farzı kaç rekâttır?", "4", "3", "2", "5"),
        q(I, "Vitir namazının üçüncü rekâtında okunan dualar hangileridir?", "Kunut duaları", "Rabbenâ duaları", "Salli-Bârik", "Sübhâneke"),
        q(I, "Namazın içindeki farzlara (rükünlere) ne ad verilir?", "Erkân", "Şurût", "Vâcibât", "Âdâb"),
        q(I, "Namazın rükünlerinden biri hangisidir?", "Kıyam", "Hadesten taharet", "Vakit", "Niyet", note = "Kıyam, kıraat, rükû, secde ve kade-i ahîre namazın içindeki farzlardır."),
        q(I, "Namazda son oturuşta okunan ilk dua hangisidir?", "Ettehiyyâtü", "Sübhâneke", "Kunut", "Âyetü'l-Kürsî"),
        q(I, "Namazda Fâtiha'dan sonra en az ne kadar okumak vaciptir?", "Kısa bir sure veya üç kısa ayet", "Bir cüz", "Âyetü'l-Kürsî", "Hiçbir şey"),
        q(I, "Rükûda okunan tesbih hangisidir?", "Sübhâne rabbiye'l-azîm", "Sübhâne rabbiye'l-a'lâ", "Semiallâhu limen hamideh", "Allâhu ekber"),
        q(I, "Secdede okunan tesbih hangisidir?", "Sübhâne rabbiye'l-a'lâ", "Sübhâne rabbiye'l-azîm", "Rabbenâ leke'l-hamd", "Estağfirullâh"),
        q(I, "Bayram namazı kaç rekâttır?", "2", "4", "3", "6"),
        q(I, "Cenaze namazında rükû ve secde var mıdır?", "Hayır, ayakta kılınır", "Evet, ikisi de var", "Sadece rükû var", "Sadece secde var"),
        q(I, "Cenaze namazında kaç tekbir alınır?", "4", "3", "5", "7"),
        q(I, "Guslün (boy abdesti) farzı kaçtır (Hanefî)?", "3", "4", "2", "5", note = "Ağza, burna su vermek ve bütün bedeni yıkamak."),
        q(I, "Mestler üzerine mesh, mukim için kaç gün geçerlidir?", "1 gün (24 saat)", "3 gün", "1 hafta", "Süresiz", note = "Yolcu için 3 gün (72 saat)."),
        q(I, "Yolculukta dört rekâtlı farzların iki rekât kılınmasına ne denir?", "Kasr", "Cem", "Kaza", "İade"),
        q(I, "Hanefî mezhebine göre seferîlik için gidilecek en az mesafe yaklaşık kaç kilometredir?", "90 km", "30 km", "200 km", "10 km"),
        q(I, "Teravih namazı hangi ayda kılınır?", "Ramazan", "Şaban", "Recep", "Zilhicce"),
        q(I, "Teşrik tekbirleri hangi bayramla ilgilidir?", "Kurban Bayramı", "Ramazan Bayramı", "Mevlid Kandili", "Aşure günü"),
        q(I, "Kurban kesmek Hanefî mezhebine göre hangi hükümdedir?", "Vacip", "Farz", "Sünnet", "Mubah"),
        q(I, "Oruçlu iken unutarak yemek orucu bozar mı?", "Bozmaz", "Bozar, kaza gerekir", "Bozar, kefaret gerekir", "Sadece öğleden önce bozar"),
        q(I, "Hacda Kâbe'nin etrafında yedi kez dönmeye ne denir?", "Tavaf", "Sa'y", "Vakfe", "İhram"),
        q(I, "Safa ile Merve arasında gidip gelmeye ne denir?", "Sa'y", "Tavaf", "Remy", "Vakfe"),
        // Kur'an-ı Kerim
        q(K, "Kur'an-ı Kerim kaç sureden oluşur?", "114", "110", "120", "99"),
        q(K, "Kur'an'ın en uzun suresi hangisidir?", "Bakara", "Âl-i İmrân", "Nisâ", "Yâsîn"),
        q(K, "Kur'an'ın en kısa suresi hangisidir?", "Kevser", "İhlâs", "Nâs", "Asr"),
        q(K, "Besmele ile başlamayan sure hangisidir?", "Tevbe", "Fâtiha", "Yâsîn", "Mülk"),
        q(K, "Besmelesi iki kez geçen sure hangisidir?", "Neml", "Fâtiha", "Bakara", "Tevbe", note = "Biri surenin başında, biri 30. ayette."),
        q(K, "\"Kur'an'ın kalbi\" olarak bilinen sure hangisidir?", "Yâsîn", "Fâtiha", "Mülk", "Rahmân"),
        q(K, "Allah'ın birliğini anlatan, \"Kul hüvallâhu ehad\" ile başlayan sure hangisidir?", "İhlâs", "Felak", "Nâs", "Kâfirûn"),
        q(K, "Muavvizeteyn (koruyucu iki sure) hangileridir?", "Felak ve Nâs", "Fâtiha ve İhlâs", "Kevser ve Asr", "Fil ve Kureyş"),
        q(K, "Kur'an kaç cüzdür?", "30", "40", "114", "60"),
        q(K, "Ebrehe'nin Kâbe'yi yıkmaya gelişini anlatan sure hangisidir?", "Fil", "Kureyş", "Mâûn", "Tebbet"),
        q(K, "Kur'an'daki en büyük ayet olarak bilinen ayet hangisidir?", "Âyetü'l-Kürsî", "Âmenerrasûlü", "Besmele", "Fâtiha'nın ilk ayeti"),
        q(K, "Âyetü'l-Kürsî hangi surededir?", "Bakara", "Âl-i İmrân", "Yâsîn", "Mülk"),
        q(K, "Adı \"Peygamberler\" anlamına gelen sure hangisidir?", "Enbiyâ", "Mü'minûn", "Furkân", "Kasas"),
        q(K, "Kadir Gecesi'ni anlatan sure hangisidir?", "Kadr", "Duhâ", "Alak", "Beyyine"),
        // Peygamberler
        q(P, "Kur'an'da adı geçen peygamber sayısı kaçtır?", "25", "12", "40", "99"),
        q(P, "Kendisine Zebur verilen peygamber kimdir?", "Hz. Dâvûd", "Hz. Mûsâ", "Hz. Îsâ", "Hz. Süleyman"),
        q(P, "Kendisine Tevrat verilen peygamber kimdir?", "Hz. Mûsâ", "Hz. Dâvûd", "Hz. İbrâhim", "Hz. Hârûn"),
        q(P, "Balığın karnında kalan peygamber kimdir?", "Hz. Yûnus", "Hz. Eyyûb", "Hz. Nûh", "Hz. İlyas"),
        q(P, "Sabrıyla örnek gösterilen, ağır hastalığa sabreden peygamber kimdir?", "Hz. Eyyûb", "Hz. Yûnus", "Hz. Lût", "Hz. Hûd"),
        q(P, "Kâbe'yi oğluyla birlikte inşa eden peygamber kimdir?", "Hz. İbrâhim", "Hz. Nûh", "Hz. Âdem", "Hz. Mûsâ", note = "Oğlu Hz. İsmâil ile birlikte."),
        q(P, "Kuyuya atılan ve Mısır'a vezir olan peygamber kimdir?", "Hz. Yûsuf", "Hz. Yakûb", "Hz. Mûsâ", "Hz. Şuayb"),
        q(P, "Hayvanların dilini bilen ve rüzgâra hükmeden peygamber kimdir?", "Hz. Süleyman", "Hz. Dâvûd", "Hz. Zülkifl", "Hz. Hızır"),
        q(P, "Hz. Muhammed'in (s.a.v.) dedesinin adı nedir?", "Abdülmuttalib", "Ebû Tâlib", "Hâşim", "Abdullah"),
        q(P, "Hz. Peygamber'in annesinin adı nedir?", "Âmine", "Halîme", "Hatice", "Fâtıma"),
        q(P, "Hz. Peygamber'in süt annesi kimdir?", "Halîme", "Âmine", "Ümmü Eymen", "Sevde"),
        // Siyer ve Tarih
        q(S, "Hz. Peygamber hangi yılda doğdu?", "571", "570", "610", "622"),
        q(S, "İlk vahiy hangi mağarada geldi?", "Hira", "Sevr", "Uhud", "Arafat"),
        q(S, "Hicret sırasında Hz. Peygamber ve Hz. Ebû Bekir hangi mağarada saklandı?", "Sevr", "Hira", "Kuba", "Bedir"),
        q(S, "Müslümanların ilk büyük zaferi hangi savaştır?", "Bedir", "Uhud", "Hendek", "Huneyn"),
        q(S, "Medine'nin etrafına hendek kazma fikrini veren sahabi kimdir?", "Selmân-ı Fârisî", "Hz. Ömer", "Hâlid b. Velîd", "Hz. Hamza"),
        q(S, "\"Seyyidü'ş-şühedâ\" (şehitlerin efendisi) olarak bilinen sahabi kimdir?", "Hz. Hamza", "Hz. Ali", "Hz. Mus'ab", "Hz. Talha"),
        q(S, "İstanbul'u fetheden Osmanlı padişahı kimdir?", "Fatih Sultan Mehmed", "Yavuz Sultan Selim", "Kanuni Sultan Süleyman", "II. Murad"),
        q(S, "İstanbul surları önünde şehit düşen ve türbesi Eyüp'te bulunan sahabi kimdir?", "Ebû Eyyûb el-Ensârî", "Ebû Hüreyre", "Enes b. Mâlik", "Selmân-ı Fârisî"),
        q(S, "Kur'an'ı mushaf hâlinde ilk kez bir araya getiren halife kimdir?", "Hz. Ebû Bekir", "Hz. Osman", "Hz. Ömer", "Hz. Ali", note = "Çoğaltıp şehirlere gönderen ise Hz. Osman'dır."),
        q(S, "Hz. Peygamber'in vefat ettiği yıl hangisidir?", "632", "630", "622", "640"),
        // Genel Kültür
        q(G, "Kelime-i şehâdetin anlamı nedir?", "Allah'tan başka ilah olmadığına ve Muhammed'in O'nun kulu ve elçisi olduğuna şahitlik ederim", "Allah en büyüktür", "Allah'tan bağışlanma dilerim", "Hamd Allah'a mahsustur"),
        q(G, "Kandil gecelerinden hangisi Ramazan ayındadır?", "Kadir Gecesi", "Regâib Kandili", "Berat Kandili", "Miraç Kandili"),
        q(G, "Regâib Kandili hangi aydadır?", "Recep", "Şaban", "Ramazan", "Rebiülevvel"),
        q(G, "Berat Kandili hangi aydadır?", "Şaban", "Recep", "Ramazan", "Muharrem"),
        q(G, "Aşure günü hangi ayın 10'udur?", "Muharrem", "Ramazan", "Zilhicce", "Safer"),
        q(G, "Hz. Peygamber'in sözlerine ne ad verilir?", "Hadis", "Ayet", "Sure", "Fetva"),
        q(G, "\"Kütüb-i Sitte\" neyi ifade eder?", "Altı temel hadis kitabını", "Altı tefsiri", "Altı mezhebi", "Altı halifeyi"),
        q(G, "Türkiye'de dinî hizmetleri yürüten kurum hangisidir?", "Diyanet İşleri Başkanlığı", "Vakıflar Genel Müdürlüğü", "Millî Eğitim Bakanlığı", "Kültür Bakanlığı"),
    )

    private val classic = listOf(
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

    val all = fresh + classic

    fun of(category: QuizCategory?): List<Question> = if (category == null) all else all.filter { it.category == category }
}
