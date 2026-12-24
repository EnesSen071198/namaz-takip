package app.namaztakip.content

import java.time.LocalDate

data class Esma(val no: Int, val name: String, val arabic: String, val meaning: String) {
    /** Ebced (harf hesabı) değeri; geleneksel olarak ismin bu sayıda zikredilmesi tavsiye edilir. */
    val ebced: Int get() = Ebced.of(arabic)

    /** Dua ederken kullanılan nida şekli: "Yâ Rahmân" gibi. */
    val nida: String get() {
        val prefixes = listOf("El-", "Er-", "Es-", "Et-", "Ed-", "Ez-", "En-", "Eş-", "Es-", "Ed-")
        val bare = prefixes.firstOrNull { name.startsWith(it) }?.let { name.removePrefix(it).replaceFirstChar { c -> c.uppercase() } } ?: name
        return "Yâ $bare"
    }
}

/** Arapça harflerin ebced değerleri. Hareke ve şedde sayılmaz; kelime başındaki "el" takısı (Allah hariç) düşülür. */
object Ebced {
    private val values = mapOf(
        'ا' to 1, 'أ' to 1, 'إ' to 1, 'آ' to 1, 'ٱ' to 1, 'ء' to 1, 'ؤ' to 6, 'ئ' to 10,
        'ب' to 2, 'ج' to 3, 'د' to 4, 'ه' to 5, 'ة' to 5, 'و' to 6, 'ز' to 7, 'ح' to 8, 'ط' to 9,
        'ي' to 10, 'ى' to 10, 'ك' to 20, 'ل' to 30, 'م' to 40, 'ن' to 50, 'س' to 60, 'ع' to 70,
        'ف' to 80, 'ص' to 90, 'ق' to 100, 'ر' to 200, 'ش' to 300, 'ت' to 400, 'ث' to 500,
        'خ' to 600, 'ذ' to 700, 'ض' to 800, 'ظ' to 900, 'غ' to 1000,
    )

    fun of(arabic: String): Int {
        val clean = arabic.filter { it !in '\u064B'..'\u065F' && it != '\u0670' && it != '\u0640' }
        return clean.split(' ').filter { it.isNotBlank() }.sumOf { w ->
            val word = if (w != "الله" && w.startsWith("ال") && w.length > 3) w.drop(2) else w
            word.sumOf { values[it] ?: 0 }
        }
    }
}

/** Esmâ-ül Hüsnâ: Allah'ın 99 güzel ismi (Tirmizî, Deavât 82 rivayetindeki sıra). */
object EsmaulHusna {
    val list: List<Esma> = listOf(
        "Allah" to ("الله" to "Bütün güzel isimleri kendinde toplayan, varlığı zorunlu olan yüce Zat"),
        "Er-Rahmân" to ("الرَّحْمَٰن" to "Dünyada bütün yaratılmışlara merhamet eden"),
        "Er-Rahîm" to ("الرَّحِيم" to "Ahirette müminlere sonsuz rahmet eden"),
        "El-Melik" to ("الْمَلِك" to "Mülkün ve kâinatın tek sahibi, hükümdarı"),
        "El-Kuddûs" to ("الْقُدُّوس" to "Her türlü eksiklikten uzak, tertemiz"),
        "Es-Selâm" to ("السَّلَام" to "Kullarını selamete çıkaran, her tehlikeden koruyan"),
        "El-Mü'min" to ("الْمُؤْمِن" to "Güven veren, kalplere iman nuru veren"),
        "El-Müheymin" to ("الْمُهَيْمِن" to "Her şeyi gözetip koruyan"),
        "El-Azîz" to ("الْعَزِيز" to "İzzet sahibi, mağlup edilmesi imkânsız olan"),
        "El-Cebbâr" to ("الْجَبَّار" to "Dilediğini zorla yaptırmaya gücü yeten, kırıkları onaran"),
        "El-Mütekebbir" to ("الْمُتَكَبِّر" to "Büyüklükte eşi olmayan"),
        "El-Hâlık" to ("الْخَالِق" to "Yoktan var eden, yaratan"),
        "El-Bâri'" to ("الْبَارِئ" to "Her şeyi kusursuz ve uyumlu yaratan"),
        "El-Musavvir" to ("الْمُصَوِّر" to "Her varlığa ayrı bir şekil ve özellik veren"),
        "El-Gaffâr" to ("الْغَفَّار" to "Günahları çokça örten ve bağışlayan"),
        "El-Kahhâr" to ("الْقَهَّار" to "Her şeye, her istediğini yapacak surette galip olan"),
        "El-Vehhâb" to ("الْوَهَّاب" to "Karşılıksız nimetler veren"),
        "Er-Rezzâk" to ("الرَّزَّاق" to "Bütün yaratılmışların rızkını veren"),
        "El-Fettâh" to ("الْفَتَّاح" to "Her türlü müşkülü açan, hayır kapılarını açan"),
        "El-Alîm" to ("الْعَلِيم" to "Gizli açık, geçmiş gelecek her şeyi bilen"),
        "El-Kâbıd" to ("الْقَابِض" to "Dilediğine darlık veren, ruhları alan"),
        "El-Bâsıt" to ("الْبَاسِط" to "Dilediğine bolluk veren"),
        "El-Hâfıd" to ("الْخَافِض" to "Dilediğini alçaltan"),
        "Er-Râfi'" to ("الرَّافِع" to "Dilediğini yükselten"),
        "El-Muiz" to ("الْمُعِزّ" to "Dilediğini aziz kılan, şeref veren"),
        "El-Müzil" to ("الْمُذِلّ" to "Dilediğini zillete düşüren"),
        "Es-Semî'" to ("السَّمِيع" to "Her şeyi işiten"),
        "El-Basîr" to ("الْبَصِير" to "Gizli açık her şeyi gören"),
        "El-Hakem" to ("الْحَكَم" to "Mutlak hakim, hakkı batıldan ayıran"),
        "El-Adl" to ("الْعَدْل" to "Mutlak adaletli olan"),
        "El-Latîf" to ("اللَّطِيف" to "Her şeyin inceliğini bilen, lütufkâr olan"),
        "El-Habîr" to ("الْخَبِير" to "Her şeyin iç yüzünden haberdar olan"),
        "El-Halîm" to ("الْحَلِيم" to "Cezalandırmada acele etmeyen, yumuşak davranan"),
        "El-Azîm" to ("الْعَظِيم" to "Büyüklükte benzeri olmayan"),
        "El-Gafûr" to ("الْغَفُور" to "Affı ve bağışlaması çok olan"),
        "Eş-Şekûr" to ("الشَّكُور" to "Az amele çok sevap veren"),
        "El-Aliyy" to ("الْعَلِيّ" to "Yüceler yücesi"),
        "El-Kebîr" to ("الْكَبِير" to "Büyüklükte benzeri olmayan, pek büyük"),
        "El-Hafîz" to ("الْحَفِيظ" to "Her şeyi koruyup gözeten"),
        "El-Mukît" to ("الْمُقِيت" to "Her yaratılmışın azığını veren"),
        "El-Hasîb" to ("الْحَسِيب" to "Kullarının hesabını en iyi gören"),
        "El-Celîl" to ("الْجَلِيل" to "Celal ve azamet sahibi"),
        "El-Kerîm" to ("الْكَرِيم" to "Keremi, ikramı ve iyiliği bol olan"),
        "Er-Rakîb" to ("الرَّقِيب" to "Her şeyi her an gözetleyen"),
        "El-Mücîb" to ("الْمُجِيب" to "Duaları kabul eden"),
        "El-Vâsi'" to ("الْوَاسِع" to "Rahmeti ve ilmi her şeyi kuşatan"),
        "El-Hakîm" to ("الْحَكِيم" to "Her işi hikmetli olan"),
        "El-Vedûd" to ("الْوَدُود" to "Kullarını çok seven ve sevilmeye layık olan"),
        "El-Mecîd" to ("الْمَجِيد" to "Şanı yüce ve şerefi üstün olan"),
        "El-Bâis" to ("الْبَاعِث" to "Ölüleri dirilten, peygamber gönderen"),
        "Eş-Şehîd" to ("الشَّهِيد" to "Her zaman her yerde hazır ve nazır olan"),
        "El-Hakk" to ("الْحَقّ" to "Varlığı hiç değişmeden duran, gerçek olan"),
        "El-Vekîl" to ("الْوَكِيل" to "Kendisine tevekkül edenlerin işlerini en iyi neticeye ulaştıran"),
        "El-Kaviyy" to ("الْقَوِيّ" to "Kudreti en üstün ve hiç azalmaz olan"),
        "El-Metîn" to ("الْمَتِين" to "Kuvvet ve kudret kaynağı, sarsılmaz olan"),
        "El-Veliyy" to ("الْوَلِيّ" to "İnananların dostu, onları sevip yardım eden"),
        "El-Hamîd" to ("الْحَمِيد" to "Her türlü övgüye layık olan"),
        "El-Muhsî" to ("الْمُحْصِي" to "Her şeyin sayısını bilen"),
        "El-Mübdi'" to ("الْمُبْدِئ" to "Maddesiz ve örneksiz ilk defa yaratan"),
        "El-Muîd" to ("الْمُعِيد" to "Yarattıklarını yok ettikten sonra yeniden yaratan"),
        "El-Muhyî" to ("الْمُحْيِي" to "İhya eden, can veren"),
        "El-Mümît" to ("الْمُمِيت" to "Her canlıya ölümü tattıran"),
        "El-Hayy" to ("الْحَيّ" to "Ezelî ve ebedî hayat sahibi"),
        "El-Kayyûm" to ("الْقَيُّوم" to "Varlıkları ayakta tutan, her şeyi idare eden"),
        "El-Vâcid" to ("الْوَاجِد" to "İstediğini istediği vakit bulan"),
        "El-Mâcid" to ("الْمَاجِد" to "Kadri ve şanı büyük, keremi bol olan"),
        "El-Vâhid" to ("الْوَاحِد" to "Zatında, sıfatlarında ve fiillerinde tek olan"),
        "Es-Samed" to ("الصَّمَد" to "Hiçbir şeye ihtiyacı olmayan, herkesin muhtaç olduğu"),
        "El-Kâdir" to ("الْقَادِر" to "Dilediğini dilediği gibi yaratmaya muktedir olan"),
        "El-Muktedir" to ("الْمُقْتَدِر" to "Dilediği gibi tasarruf eden, kudret sahibi"),
        "El-Mukaddim" to ("الْمُقَدِّم" to "Dilediğini öne alan"),
        "El-Muahhir" to ("الْمُؤَخِّر" to "Dilediğini geriye bırakan"),
        "El-Evvel" to ("الْأَوَّل" to "Başlangıcı olmayan, ezelî"),
        "El-Âhir" to ("الْآخِر" to "Sonu olmayan, ebedî"),
        "Ez-Zâhir" to ("الظَّاهِر" to "Varlığı açık delillerle bilinen"),
        "El-Bâtın" to ("الْبَاطِن" to "Akılların idrak edemeyeceği, gizli olan"),
        "El-Vâlî" to ("الْوَالِي" to "Bütün kâinatı idare eden"),
        "El-Müteâlî" to ("الْمُتَعَالِي" to "Yarattıklarının hiçbirine benzemeyen, son derece yüce"),
        "El-Berr" to ("الْبَرّ" to "İyiliği ve ihsanı bol olan"),
        "Et-Tevvâb" to ("التَّوَّاب" to "Tövbeleri kabul eden"),
        "El-Müntekım" to ("الْمُنْتَقِم" to "Suçluları adaletiyle cezalandıran"),
        "El-Afüvv" to ("الْعَفُوّ" to "Affı çok olan, günahları silen"),
        "Er-Raûf" to ("الرَّءُوف" to "Çok şefkatli olan"),
        "Mâlikü'l-Mülk" to ("مَالِكُ الْمُلْك" to "Mülkün ebedî sahibi"),
        "Zü'l-Celâli ve'l-İkrâm" to ("ذُو الْجَلَالِ وَالْإِكْرَام" to "Celal, azamet ve ikram sahibi"),
        "El-Muksit" to ("الْمُقْسِط" to "Her işi birbirine uygun, adaletle yapan"),
        "El-Câmi'" to ("الْجَامِع" to "İstediğini istediği yerde toplayan"),
        "El-Ganiyy" to ("الْغَنِيّ" to "Her türlü ihtiyaçtan uzak, zengin olan"),
        "El-Muğnî" to ("الْمُغْنِي" to "İstediğini zengin eden"),
        "El-Mâni'" to ("الْمَانِع" to "Dilemediği şeye engel olan"),
        "Ed-Dârr" to ("الضَّارّ" to "Elem ve zarar verici şeyleri yaratan"),
        "En-Nâfi'" to ("النَّافِع" to "Fayda veren şeyleri yaratan"),
        "En-Nûr" to ("النُّور" to "Âlemleri nurlandıran, gönüllere nur veren"),
        "El-Hâdî" to ("الْهَادِي" to "Hidayet veren, doğru yolu gösteren"),
        "El-Bedî'" to ("الْبَدِيع" to "Eşi ve benzeri olmayan, örneksiz yaratan"),
        "El-Bâkî" to ("الْبَاقِي" to "Varlığının sonu olmayan"),
        "El-Vâris" to ("الْوَارِث" to "Her şeyin asıl sahibi, her şey yok olduktan sonra kalan"),
        "Er-Reşîd" to ("الرَّشِيد" to "Bütün işleri doğru ve yerinde olan, doğru yolu gösteren"),
        "Es-Sabûr" to ("الصَّبُور" to "Cezalandırmada acele etmeyen, çok sabırlı"),
    ).mapIndexed { i, (name, p) -> Esma(i + 1, name, p.first, p.second) }

    fun forDate(date: LocalDate = LocalDate.now()): Esma = list[Math.floorMod(date.toEpochDay(), list.size.toLong()).toInt()]
}
