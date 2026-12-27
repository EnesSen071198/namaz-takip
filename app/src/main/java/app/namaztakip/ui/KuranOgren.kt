package app.namaztakip.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Yetişkinler için "Kur'an Öğreniyorum": harflerden tecvide adım adım.
 * Kurallar Diyanet'in "Kur'an-ı Kerim'i Güzel Okuma Rehberi"ndeki sıralamayı izler.
 * Kur'an'dan alınan satırlar hâfız Mişârî Râşid el-Afâsî'nin kaydıyla çalınır.
 */
object KuranOgren {
    private fun h(ar: String, tr: String, say: String? = null) = Okuma(ar, tr, say = say)

    val dersler = listOf(
        // 1. Bölüm · Harfler ve mahreçler
        ElifDers("Harfleri tanı", "✍️",
            "Kur'an alfabesinde 28 harf vardır ve sağdan sola okunur. Her harfin bir adı ve bir çıkış yeri (mahreci) vardır. Karta dokununca harfin adı Arapça okunur.",
            listOf(
                h("ا", "elif", "أَلِفْ"), h("ب", "be", "بَاءْ"), h("ت", "te", "تَاءْ"), h("ث", "se", "ثَاءْ"),
                h("ج", "cim", "جِيمْ"), h("ح", "ha", "حَاءْ"), h("خ", "hı", "خَاءْ"), h("د", "dal", "دَالْ"),
                h("ذ", "zel", "ذَالْ"), h("ر", "ra", "رَاءْ"), h("ز", "ze", "زَايْ"), h("س", "sin", "سِينْ"),
                h("ش", "şın", "شِينْ"), h("ص", "sad", "صَادْ"), h("ض", "dad", "ضَادْ"), h("ط", "tı", "طَاءْ"),
                h("ظ", "zı", "ظَاءْ"), h("ع", "ayn", "عَيْنْ"), h("غ", "ğayn", "غَيْنْ"), h("ف", "fe", "فَاءْ"),
                h("ق", "kaf", "قَافْ"), h("ك", "kef", "كَافْ"), h("ل", "lam", "لَامْ"), h("م", "mim", "مِيمْ"),
                h("ن", "nun", "نُونْ"), h("و", "vav", "وَاوْ"), h("ه", "he", "هَاءْ"), h("ي", "ye", "يَاءْ"),
            ),
            tip = "Harfleri Türkçedeki en yakın sesle ezberlemek kolaydır ama bazı harflerin Türkçede karşılığı yoktur (ع, ح, ض gibi). Onları dinleyerek öğren."),
        ElifDers("Boğaz harfleri", "🗣️",
            "Altı harf boğazdan çıkar: ء ه (boğazın en dibi), ع ح (boğazın ortası), غ خ (boğazın ağza yakın kısmı). Bu harfleri ağızdan değil, boğazdan çıkarmaya çalış.",
            listOf(
                h("ءَ", "e"), h("هَ", "he"), h("عَ", "a"), h("حَ", "ha"), h("غَ", "ğa"), h("خَ", "ha"),
                h("اَحَدٌ", "ehadün"), h("عَلِيمٌ", "alîmün"), h("غَفُورٌ", "ğafûrun"), h("خَلَقَ", "halaka"),
                h("هُدًى", "hüden"), h("اَلْحَمْدُ", "elhamdü"),
            ),
            tip = "ح (ha) ile ه (he) en çok karıştırılan çifttir: ح boğazı sıkarak, ه ise nefes verir gibi yumuşak okunur."),
        ElifDers("Kalın harfler", "🔊",
            "Yedi harf her zaman kalın okunur: خ ص ض غ ط ق ظ. Kolay ezber için \"hus-sa dağtın kız\" denir. Bu harfler üstün aldığında \"a\", esre aldığında \"ı\", ötre aldığında \"u\" sesi verir.",
            listOf(
                h("خَ", "ha"), h("صَ", "sa"), h("ضَ", "da"), h("غَ", "ğa"), h("طَ", "ta"), h("قَ", "ka"), h("ظَ", "za"),
                h("صِ", "sı"), h("طُ", "tu"), h("قِ", "kı"), h("صَبْرٌ", "sabrun"), h("قَلْبٌ", "kalbün"),
            ),
            tip = "Kalın harfi kendinden sonraki ince harfe bulaştırma: قَلْبٌ'deki ل ince kalır."),
        ElifDers("Karıştırılan harfler", "🔍",
            "Türkçede aynı gibi duyulan harfler Arapçada farklıdır. Çiftleri dinle, farkı kulağına alıştır.",
            listOf(
                h("سَ · صَ", "se · sa"), h("تَ · طَ", "te · ta"), h("ذَ · زَ · ظَ", "ze · ze · za"),
                h("حَ · هَ", "ha · he"), h("كَ · قَ", "ke · ka"), h("دَ · ضَ", "de · da"),
                h("ثَ · سَ", "se · se"), h("ءَ · عَ", "e · a"),
            ), wide = true,
            tip = "ث ve ذ harflerinde dil ucu ön dişlerin ucuna hafifçe değer. Türkçedeki s ve z gibi okumak yaygın bir hatadır."),
        ElifDers("Bitişik yazılış", "🔗",
            "Harfler kelime içinde birbirine bağlanır ve şekli değişir: başta, ortada, sonda. ا د ذ ر ز و harfleri kendinden sonrakine bağlanmaz.",
            listOf(
                h("بـ ـبـ ـب", "be: başta, ortada, sonda", "بَاءْ"), h("عـ ـعـ ـع", "ayn: başta, ortada, sonda", "عَيْنْ"),
                h("هـ ـهـ ـه", "he: başta, ortada, sonda", "هَاءْ"), h("كـ ـكـ ـك", "kef: başta, ortada, sonda", "كَافْ"),
                h("يـ ـيـ ـي", "ye: başta, ortada, sonda", "يَاءْ"), h("دَارٌ", "dârun: د ve ا sonrakine bağlanmaz"),
            ), wide = true),

        // 2. Bölüm · Harekeler ve işaretler
        ElifDers("Üstün, esre, ötre", "✏️",
            "Üstün (fetha) harfin üstünde, esre (kesra) altında, ötre (damme) üstünde küçük vav gibidir. İnce harflerde e-i-ü, kalın harflerde a-ı-u sesi verir.",
            listOf(
                h("بَ بِ بُ", "be bi bü"), h("قَ قِ قُ", "ka kı ku"), h("كَتَبَ", "ketebe"), h("خَلَقَ", "halaka"),
                h("عَلِمَ", "alime"), h("كُتِبَ", "kütibe"),
            ),
            tip = "Kalın harfe ince ses vermek (قَ'yı \"ke\" okumak) anlamı bozabilir; harfin kalın mı ince mi olduğuna dikkat et."),
        ElifDers("Cezm (sükûn)", "⭕",
            "Harfin üstündeki küçük daire cezmdir. Cezmli harf sesli okunmaz, kendinden önceki harfe bağlanır.",
            listOf(
                h("قُلْ", "kul"), h("لَمْ", "lem"), h("مِنْ", "min"), h("اَنْعَمْتَ", "en'amte"),
                h("يَلِدْ", "yelid"), h("اِهْدِنَا", "ihdinâ"),
            )),
        ElifDers("Şedde", "〰️",
            "Harfin üstündeki küçük \"w\" işareti şeddedir. Harf iki kere okunur: önce cezmli, sonra harekeli. Okurken harfi bir an tutarsın.",
            listOf(
                h("رَبِّ", "rabbi"), h("اِنَّ", "inne"), h("ثُمَّ", "sümme"), h("مُحَمَّدٌ", "muhammedün"),
                h("اَللّٰهُ", "Allâhü"), h("اَلرَّحْمٰنِ", "errahmâni"),
            ),
            tip = "Şeddeyi hissettirmeden okumak (rabbi yerine \"rabi\") en sık yapılan hatalardandır."),
        ElifDers("Tenvin", "➰",
            "Çift üstün, çift esre ve çift ötreye tenvin denir. Kelimenin sonuna bir \"n\" sesi ekler: en, in, ün.",
            listOf(
                h("كِتَابًا", "kitâben"), h("قَوْمٍ", "kavmin"), h("عَلِيمٌ", "alîmün"), h("رَحِيمًا", "rahîmen"),
                h("اَحَدٌ", "ehadün"), h("نُورٍ", "nûrin"),
            )),
        ElifDers("Uzatma harfleri", "↔️",
            "Üç harf öncesindeki harfi uzatır: üstünden sonra elif (ا), esreden sonra ye (ي), ötreden sonra vav (و). Buna med-i tabii denir ve bir elif miktarı (iki hareke kadar) uzatılır.",
            listOf(
                h("بَا", "bâ"), h("بِي", "bî"), h("بُو", "bû"), h("قَالَ", "kâle"), h("قِيلَ", "kîle"),
                h("يَقُولُ", "yekûlü"), h("نُوحٌ", "nûhun"), h("كِتَابٌ", "kitâbün"),
            ),
            tip = "Uzatılacak yerleri kısa okumak da kısa yerleri uzatmak da hatadır; ölçü bir elif, yani parmağını bir kez açıp kapama süresi kadardır."),

        // 3. Bölüm · Medler
        ElifDers("Med-i muttasıl", "📏",
            "Med harfinden sonra aynı kelimede hemze (ء) gelirse dört-beş elif miktarı uzatılır. Mushafta med işareti (~) vardır.",
            listOf(
                h("جَٓاءَ", "câââe"), h("اَلسَّمَٓاءِ", "essemâââi"), h("سُٓوءَ", "sûûûe"), h("شَٓاءَ", "şâââe"),
            ), wide = true),
        ElifDers("Med-i munfasıl", "📐",
            "Med harfi bir kelimenin sonunda, hemze sonraki kelimenin başında olursa iki-dört elif miktarı uzatılabilir.",
            listOf(
                h("يَٓا اَيُّهَا", "yââ eyyühâ"), h("اِنَّٓا اَعْطَيْنَاكَ", "innââ a'taynâke"), h("وَمَٓا اَدْرٰيكَ", "ve mââ edrâke"),
            ), wide = true),
        ElifDers("Med-i lâzım", "⏳",
            "Med harfinden sonra şedde ya da cezm gelirse en uzun med budur: dört-beş elif miktarı uzatılır.",
            listOf(
                h("وَلَا الضَّٓالّ۪ينَ", "veleddââllîn"), h("اَلْحَٓاقَّةُ", "elhââkkatü"), h("الٓمٓ", "elif lââm mîîm"),
            ), wide = true),
        ElifDers("Med-i ârız", "⏸️",
            "Ayet sonunda durunca son harf cezmli okunur. Ondan önce med harfi varsa bir-üç elif uzatılabilir.",
            listOf(
                h("اَلْعَالَم۪ينَ", "durunca: el'âlemîîn", "اَلْعَالَمِينْ"), h("اَلرَّح۪يمِ", "durunca: errahîîm", "اَلرَّحِيمْ"),
                h("نَسْتَع۪ينُ", "durunca: neste'îîn", "نَسْتَعِينْ"), h("يُوقِنُونَ", "durunca: yûkinûûn", "يُوقِنُونْ"),
            ), wide = true,
            tip = "Durduğun kelimenin son harekesini okumazsın; \"errahîmi\" diye bitirmek yerine \"errahîm\" dersin."),

        // 4. Bölüm · Tecvid
        ElifDers("İzhar", "🔆",
            "Nun sakin (نْ) ya da tenvinden sonra boğaz harfi (ء ه ع ح غ خ) gelirse \"n\" açıkça okunur.",
            listOf(
                h("مَنْ اٰمَنَ", "men âmene"), h("مِنْ حَيْثُ", "min haysü"), h("عَذَابٌ اَل۪يمٌ", "azâbün elîm"),
                h("اَنْعَمْتَ", "en'amte"), h("مِنْ خَوْفٍ", "min havf"),
            ), wide = true),
        ElifDers("İdgam", "🔀",
            "Nun sakin ya da tenvinden sonra ي ر م ل و ن harflerinden biri gelirse \"n\" sonraki harfe katılır. Kolay ezber: \"yermelûn\". ي م و ن'de genizden ses (ğunne) verilir.",
            listOf(
                h("مَنْ يَقُولُ", "mey yekûlü"), h("مِنْ رَبِّهِمْ", "mir rabbihim"), h("هُدًى لِلْمُتَّق۪ينَ", "hüdel lil müttekîn"),
                h("مِنْ مَاءٍ", "mim mâin"), h("مِنْ وَالٍ", "miv vâl"),
            ), wide = true,
            tip = "Tek kelimenin içinde idgam yapılmaz: دُنْيَا \"dünyâ\" diye okunur, \"düyyâ\" değil."),
        ElifDers("İklâb", "🔁",
            "Nun sakin ya da tenvinden sonra ب gelirse \"n\" sesi \"m\"ye döner ve genizden okunur.",
            listOf(
                h("مِنْ بَعْدِ", "mim ba'di"), h("اَنْبِئْهُمْ", "embi'hüm"), h("سَم۪يعٌ بَص۪يرٌ", "semîum basîr"),
            ), wide = true),
        ElifDers("İhfâ", "🌫️",
            "Nun sakin ya da tenvinden sonra kalan 15 harften biri gelirse \"n\" gizlenir; ses genizden, n ile ng arası çıkar.",
            listOf(
                h("مِنْ قَبْلِ", "min(g) kabli"), h("اَنْتُمْ", "en(g)tüm"), h("عَنْ صَلَاتِهِمْ", "an(g) salâtihim"),
                h("مُنْذِرٌ", "mün(g)zirun"), h("كُنْتُمْ", "kün(g)tüm"),
            ), wide = true),
        ElifDers("Kalkale", "💥",
            "ق ط ب ج د harfleri (\"kutbu cedd\") cezmli olunca sıçratılarak, hafif bir yankıyla okunur.",
            listOf(
                h("اَحَدْ", "ehad(e)", "اَحَدْ"), h("اَلْفَلَقْ", "elfelak(a)", "اَلْفَلَقْ"), h("يَلِدْ", "yelid(e)"),
                h("تَبَّتْ يَدَٓا", "tebbet yedâ"), h("يَجْعَلْ", "yec'al"),
            ), wide = true,
            tip = "Kalkaleyi abartıp harfe ayrı bir hareke vermek hatadır; sadece hafif bir sıçrama olmalı."),
        ElifDers("Şemsî ve kamerî harfler", "☀️",
            "\"El\" takısından (ال) sonra şemsî harf gelirse lam okunmaz, sonraki harf şeddeli okunur. Kamerî harf gelirse lam okunur.",
            listOf(
                h("اَلشَّمْسُ", "eş-şemsü (şemsî)"), h("اَلنَّاسِ", "en-nâsi (şemsî)"), h("اَلرَّحْمٰنِ", "er-rahmâni (şemsî)"),
                h("اَلْقَمَرُ", "el-kamerü (kamerî)"), h("اَلْحَمْدُ", "el-hamdü (kamerî)"), h("اَلْكِتَابُ", "el-kitâbü (kamerî)"),
            ), wide = true),
        ElifDers("Allah lafzı", "✨",
            "Allah lafzından önce üstün ya da ötre varsa kalın (Allah), esre varsa ince (Lillâh) okunur.",
            listOf(
                h("قَالَ اللّٰهُ", "kâlallâhü (kalın)"), h("عَبْدُ اللّٰهِ", "abdullâhi (kalın)"),
                h("بِسْمِ اللّٰهِ", "bismillâhi (ince)", ), h("اَلْحَمْدُ لِلّٰهِ", "elhamdü lillâhi (ince)"),
            ), wide = true),

        // 5. Bölüm · Okumaya geçiş
        ElifDers("Durak işaretleri", "🛑",
            "Mushafta ayet içinde küçük harflerle durak işaretleri bulunur. Nefesin yetmezse uygun yerde dur, anlamı bozacak yerde durma.",
            listOf(
                h("م", "Lâzım: burada mutlaka dur"), h("ط", "Mutlak: durmak iyidir"), h("ج", "Câiz: durmak da geçmek de olur"),
                h("ز", "Mücevvez: geçmek daha iyidir"), h("قلى", "Durmak daha iyidir"), h("صلى", "Geçmek daha iyidir"),
                h("لا", "Durma"), h("۝", "Ayet sonu: durulur"),
            ), wide = true),
        ElifDers("Fâtiha", "📖",
            "Öğrendiklerinle Fâtiha'yı oku. Her satıra dokununca hâfız okuyuşu çalınır; önce sen oku, sonra dinleyip karşılaştır.",
            listOf(
                Okuma("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ", "Bismillâhirrahmânirrahîm", "quran/audio/1_1.mp3"),
                Okuma("اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ", "Elhamdü lillâhi rabbil'âlemîn", "quran/audio/1_2.mp3"),
                Okuma("اَلرَّحْمٰنِ الرَّح۪يمِ", "Errahmânirrahîm", "quran/audio/1_3.mp3"),
                Okuma("مَالِكِ يَوْمِ الدّ۪ينِ", "Mâliki yevmiddîn", "quran/audio/1_4.mp3"),
                Okuma("اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُ", "İyyâke na'büdü ve iyyâke neste'în", "quran/audio/1_5.mp3"),
                Okuma("اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَ", "İhdinas-sırâtal müstakîm", "quran/audio/1_6.mp3"),
                Okuma("صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ", "Sırâtallezîne en'amte aleyhim ğayril mağdûbi aleyhim veleddâllîn", "quran/audio/1_7.mp3"),
            ), wide = true,
            tip = "Fâtiha'nın son kelimesindeki med-i lâzımı (veleddââllîn) uzun okumayı unutma."),
        ElifDers("Felak ve Nâs", "🌅",
            "Felak ve Nâs sûrelerini satır satır oku ve dinle. İhfâ, idgam ve kalkale örneklerini bulmaya çalış.",
            listOf(
                Okuma("قُلْ اَعُوذُ بِرَبِّ الْفَلَقِ", "Kul e'ûzü bi rabbil felak", "quran/audio/113_1.mp3"),
                Okuma("مِنْ شَرِّ مَا خَلَقَ", "Min şerri mâ halak", "quran/audio/113_2.mp3"),
                Okuma("وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَ", "Ve min şerri ğâsikın izâ vekab", "quran/audio/113_3.mp3"),
                Okuma("وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Ve min şerrin-neffâsâti fil'ukad", "quran/audio/113_4.mp3"),
                Okuma("وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ", "Ve min şerri hâsidin izâ hased", "quran/audio/113_5.mp3"),
                Okuma("قُلْ اَعُوذُ بِرَبِّ النَّاسِ", "Kul e'ûzü bi rabbin-nâs", "quran/audio/114_1.mp3"),
                Okuma("مَلِكِ النَّاسِ", "Melikin-nâs", "quran/audio/114_2.mp3"),
                Okuma("اِلٰهِ النَّاسِ", "İlâhin-nâs", "quran/audio/114_3.mp3"),
                Okuma("مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min şerril vesvâsil hannâs", "quran/audio/114_4.mp3"),
                Okuma("اَلَّذ۪ي يُوَسْوِسُ ف۪ي صُدُورِ النَّاسِ", "Ellezî yüvesvisü fî sudûrin-nâs", "quran/audio/114_5.mp3"),
                Okuma("مِنَ الْجِنَّةِ وَالنَّاسِ", "Minel cinneti ven-nâs", "quran/audio/114_6.mp3"),
            ), wide = true),
        ElifDers("Âyete'l-Kürsî", "🏛️",
            "Kur'an'ın en faziletli ayetlerinden biri (Bakara 255). Önce dinle, sonra kendin oku. Artık Kur'an sekmesindeki bütün sûreleri okumaya hazırsın.",
            listOf(
                Okuma("اَللّٰهُ لَٓا اِلٰهَ اِلَّا هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ",
                    "Allâhü lâ ilâhe illâ hüvel hayyül kayyûm, lâ te'huzühû sinetün ve lâ nevm, lehû mâ fis-semâvâti ve mâ fil ard", "quran/audio/2255_1.mp3"),
                Okuma("مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ",
                    "Men zellezî yeşfeu indehû illâ bi iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm", "quran/audio/2255_1.mp3"),
                Okuma("وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضَۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    "Ve lâ yuhîtûne bi şey'in min ilmihî illâ bimâ şâ', vesia kürsiyyühüs-semâvâti vel ard, ve lâ yeûdühû hıfzuhümâ ve hüvel aliyyül azîm", "quran/audio/2255_1.mp3"),
            ), wide = true),
    )

    val kurs get() = Kurs(
        "kuran_ogren", "ders", "Kur'an Öğreniyorum",
        "Harflerden tecvide, bölüm bölüm. Her gün bir ders yeter; acele etme, kulağını alıştır.",
        listOf(Color(0xFF1B6B4F), Color(0xFF0B2E22)), dersler,
        mapOf(0 to "1. Bölüm · Harfler ve mahreçler", 5 to "2. Bölüm · Harekeler ve işaretler", 10 to "3. Bölüm · Uzatmalar (med)",
            14 to "4. Bölüm · Tecvid", 21 to "5. Bölüm · Okumaya geçiş"),
        "🏆 Tebrikler! Kurs bitti. Artık Kur'an sekmesinden bütün sûreleri okuyabilir, hatim planı yapabilirsin.",
        "Kurallar Diyanet İşleri Başkanlığı'nın güzel okuma rehberindeki sıraya göre özetlendi. Kur'an'dan alınan satırlar hâfız Mişârî Râşid el-Afâsî'nin kaydıdır; harf ve kısa örnekler telefonun Arapça ses motoruyla okunur. Okunuşlar yaklaşık Türkçe karşılıklardır. Kur'an'ı doğru okumak için bir hocadan yüz yüze dinleyip okumak en sağlam yoldur; bu bölüm ona hazırlık ve tekrar içindir.",
    )
}

@Composable
fun KuranOgrenScreen() = KursScreen(KuranOgren.kurs)
