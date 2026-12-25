package app.namaztakip.content

import java.time.LocalDate

/** Namazda okunan dualar: okunuş ve Diyanet meali. */
data class Dua(val title: String, val emoji: String, val where: String, val okunus: String, val meal: String, val arabic: String = "") {
    val arabicText: String get() = arabic.ifEmpty { DuaArabic.map[title].orEmpty() }
}

/** Duaların Arapça metinleri. */
object DuaArabic {
    val map = mapOf(
        "Sübhâneke" to "سُبْحَانَكَ اللّٰهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالٰى جَدُّكَ (وَجَلَّ ثَنَاؤُكَ) وَلَا إِلٰهَ غَيْرُكَ",
        "Ettehiyyâtü" to "اَلتَّحِيَّاتُ لِلّٰهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، اَلسَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ، اَلسَّلَامُ عَلَيْنَا وَعَلٰى عِبَادِ اللّٰهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "Allâhümme Salli" to "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ وَعَلٰى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلٰى إِبْرَاهِيمَ وَعَلٰى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
        "Allâhümme Bârik" to "اَللّٰهُمَّ بَارِكْ عَلٰى مُحَمَّدٍ وَعَلٰى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلٰى إِبْرَاهِيمَ وَعَلٰى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
        "Rabbenâ Âtinâ" to "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        "Rabbenağfirlî" to "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
        "Kunut Duası 1" to "اَللّٰهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنَسْتَهْدِيكَ، وَنُؤْمِنُ بِكَ وَنَتُوبُ إِلَيْكَ، وَنَتَوَكَّلُ عَلَيْكَ، وَنُثْنِي عَلَيْكَ الْخَيْرَ كُلَّهُ، نَشْكُرُكَ وَلَا نَكْفُرُكَ، وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ",
        "Kunut Duası 2" to "اَللّٰهُمَّ إِيَّاكَ نَعْبُدُ، وَلَكَ نُصَلِّي وَنَسْجُدُ، وَإِلَيْكَ نَسْعٰى وَنَحْفِدُ، نَرْجُو رَحْمَتَكَ وَنَخْشٰى عَذَابَكَ، إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحِقٌ",
        "Selam sonrası" to "اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        "Âyetü'l-Kürsî" to "اَللّٰهُ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ، لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ، لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ، يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ، وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ، وَلَا يَئُودُهُ حِفْظُهُمَا، وَهُوَ الْعَلِيُّ الْعَظِيمُ",
    )
}

object NamazDualari {
    val list = listOf(
        Dua("Sübhâneke", "🌿", "Her namazın ilk rekâtında, iftitah tekbirinden sonra",
            "Sübhânekellâhümme ve bi hamdik ve tebârekesmük ve teâlâ ceddük (ve celle senâük) ve lâ ilâhe ğayrük.",
            "Allah'ım! Sen eksik sıfatlardan pak ve uzaksın. Seni daima böyle tenzih eder ve överim. Senin adın mübarektir. Varlığın her şeyden üstündür. Senden başka ilah yoktur."),
        Dua("Ettehiyyâtü", "🤲", "Her oturuşta",
            "Ettehiyyâtü lillâhi vessalevâtü vettayyibât. Esselâmü aleyke eyyühennebiyyü ve rahmetullâhi ve berakâtüh. Esselâmü aleynâ ve alâ ibâdillâhis-sâlihîn. Eşhedü en lâ ilâhe illallâh ve eşhedü enne Muhammeden abdühû ve rasûlüh.",
            "Dil ile, beden ve mal ile yapılan bütün ibadetler Allah'adır. Ey Peygamber! Allah'ın selamı, rahmeti ve bereketleri senin üzerine olsun. Selam bizim üzerimize ve Allah'ın salih kulları üzerine olsun. Şahitlik ederim ki Allah'tan başka ilah yoktur. Yine şahitlik ederim ki Muhammed O'nun kulu ve elçisidir."),
        Dua("Allâhümme Salli", "🌙", "Son oturuşta, Ettehiyyâtü'den sonra",
            "Allâhümme salli alâ Muhammedin ve alâ âli Muhammed. Kemâ salleyte alâ İbrâhîme ve alâ âli İbrâhîm. İnneke hamîdün mecîd.",
            "Allah'ım! Muhammed'e ve Muhammed'in ailesine rahmet eyle; İbrahim'e ve İbrahim'in ailesine rahmet ettiğin gibi. Şüphesiz sen övülmeye layıksın, şanı yücesin."),
        Dua("Allâhümme Bârik", "✨", "Son oturuşta, Salli'den sonra",
            "Allâhümme bârik alâ Muhammedin ve alâ âli Muhammed. Kemâ bârekte alâ İbrâhîme ve alâ âli İbrâhîm. İnneke hamîdün mecîd.",
            "Allah'ım! Muhammed'e ve Muhammed'in ailesine bereket ver; İbrahim'e ve İbrahim'in ailesine bereket verdiğin gibi. Şüphesiz sen övülmeye layıksın, şanı yücesin."),
        Dua("Rabbenâ Âtinâ", "🕊️", "Son oturuşta, Bârik'ten sonra",
            "Rabbenâ âtinâ fiddünyâ haseneten ve fil'âhirati haseneten ve kınâ azâbennâr.",
            "Rabbimiz! Bize dünyada iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru."),
        Dua("Rabbenağfirlî", "💚", "Son oturuşta, Rabbenâ Âtinâ'dan sonra",
            "Rabbenağfirlî ve li-vâlideyye ve lil-mü'minîne yevme yekûmül-hisâb.",
            "Rabbimiz! Hesap gününde beni, anamı, babamı ve bütün müminleri bağışla."),
        Dua("Kunut Duası 1", "🌌", "Vitir namazının üçüncü rekâtında",
            "Allâhümme innâ nesteînüke ve nestağfirüke ve nestehdîk. Ve nü'minü bike ve netûbü ileyk. Ve netevekkelü aleyke ve nüsnî aleykel-hayra küllehû neşkürüke ve lâ nekfürüke ve nahleu ve netrükü men yefcürük.",
            "Allah'ım! Senden yardım isteriz, günahlarımızı bağışlamanı isteriz, razı olduğun şeylere hidayet etmeni isteriz. Sana inanırız, sana tövbe ederiz. Sana güveniriz. Bize verdiğin bütün nimetleri bilerek seni hayır ile överiz. Sana şükrederiz, hiçbir nimetini inkâr etmeyiz. Nimetlerini inkâr eden ve sana karşı geleni bırakırız."),
        Dua("Kunut Duası 2", "🌠", "Vitir namazında, Kunut 1'den sonra",
            "Allâhümme iyyâke na'büdü ve leke nüsallî ve nescüdü ve ileyke nes'â ve nahfidü nercû rahmeteke ve nahşâ azâbeke inne azâbeke bil-küffâri mülhık.",
            "Allah'ım! Biz yalnız sana kulluk ederiz. Namazı yalnız senin için kılarız, yalnız sana secde ederiz. Yalnız sana koşar, yalnız sana yaklaşmaya çalışırız. Rahmetini umarız, azabından korkarız. Şüphesiz senin azabın kâfirlere ulaşır."),
        Dua("Selam sonrası", "☀️", "Namazdan selam verdikten sonra",
            "Allâhümme entesselâmü ve minkesselâm. Tebârekte yâ zel-celâli vel-ikrâm.",
            "Allah'ım! Sen selamsın, esenlik sendendir. Ey celal ve ikram sahibi! Sen ne yücesin."),
        Dua("Âyetü'l-Kürsî", "👑", "Namazdan sonra tesbihattan önce (Bakara 255)",
            "Allâhü lâ ilâhe illâ hüvel hayyül kayyûm. Lâ te'huzühû sinetün ve lâ nevm. Lehû mâ fis-semâvâti ve mâ fil-ard. Men zellezî yeşfeu indehû illâ bi-iznih. Ya'lemü mâ beyne eydîhim ve mâ halfehüm ve lâ yuhîtûne bi-şey'in min ilmihî illâ bimâ şâ'. Vesia kürsiyyühüs-semâvâti vel-ard. Ve lâ yeûdühû hıfzuhumâ ve hüvel aliyyül azîm.",
            "Allah, kendisinden başka hiçbir ilah olmayandır. Diridir, kayyûmdur. O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerdeki her şey, yerdeki her şey O'nundur. İzni olmaksızın O'nun katında kim şefaat edebilir? O, kulların önlerindekileri ve arkalarındakileri bilir. Onlar O'nun ilminden, kendisinin dilediği kadarından başka bir şey kavrayamazlar. O'nun kürsüsü gökleri ve yeri kaplayıp kuşatmıştır. Onları koruyup gözetmek O'na ağır gelmez. O, yücedir, büyüktür."),
        Dua("Rükû tesbihi", "🙇", "Rükûda en az üç kez",
            "Sübhâne rabbiye'l-azîm.",
            "Yüce Rabbimi bütün noksanlıklardan tenzih ederim.",
            "سُبْحَانَ رَبِّيَ الْعَظِيمِ"),
        Dua("Rükûdan doğrulurken", "🧍", "Rükûdan kalkarken ve ayakta",
            "Semiallâhü limen hamideh. Rabbenâ leke'l-hamd.",
            "Allah kendisine hamd edeni işitir. Rabbimiz! Hamd yalnız sanadır.",
            "سَمِعَ اللّٰهُ لِمَنْ حَمِدَهُ، رَبَّنَا لَكَ الْحَمْدُ"),
        Dua("Secde tesbihi", "🧎", "Secdede en az üç kez",
            "Sübhâne rabbiye'l-a'lâ.",
            "En yüce olan Rabbimi bütün noksanlıklardan tenzih ederim.",
            "سُبْحَانَ رَبِّيَ الْأَعْلٰى"),
        Dua("Ezan duası", "📢", "Ezan bittikten sonra (Buhârî, Ezan 8)",
            "Allâhümme rabbe hâzihi'd-da'veti't-tâmmeti ve's-salâti'l-kâimeti âti Muhammedeni'l-vesîlete ve'l-fadîlete ve'b'ashü makâmen mahmûdeni'llezî veadteh.",
            "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Muhammed'e vesileyi ve fazileti ver. Onu vaat ettiğin makam-ı mahmûda ulaştır.",
            "اَللّٰهُمَّ رَبَّ هٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ"),
        Dua("Tesbihatın sonu", "📿", "33'er tesbihten sonra, yüze tamamlamak için (Müslim, Mesâcid 146)",
            "Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr.",
            "Allah'tan başka ilah yoktur. O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na aittir. O her şeye gücü yetendir.",
            "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيرٌ"),
    )
}

data class Peygamber(val no: Int, val name: String, val info: String)

/** Kur'an'da adı geçen 25 peygamber. */
object Peygamberler {
    val list = listOf(
        "Hz. Âdem" to "İlk insan ve ilk peygamber. Bütün insanlığın atasıdır.",
        "Hz. İdrîs" to "Yazıyı ve dikişi ilk kullanan peygamber olarak bilinir.",
        "Hz. Nûh" to "Kavmini yüzyıllarca tevhide çağırdı; tufandan gemiyle kurtuldu.",
        "Hz. Hûd" to "Âd kavmine gönderildi. Güçleriyle böbürlenen kavmini uyardı.",
        "Hz. Sâlih" to "Semûd kavmine gönderildi. Mucizesi kayadan çıkan dişi devedir.",
        "Hz. Lût" to "Hz. İbrâhim'in yeğeni. Sodom halkını ahlaksızlıktan uyardı.",
        "Hz. İbrâhim" to "Halîlullah (Allah'ın dostu). Ateşe atıldı, ateş ona serin oldu. Kâbe'yi inşa etti.",
        "Hz. İsmâil" to "Hz. İbrâhim'in oğlu. Babasıyla Kâbe'yi yükseltti; kurban ibadeti onun kıssasına dayanır.",
        "Hz. İshak" to "Hz. İbrâhim'in oğlu. İsrâiloğulları peygamberleri onun soyundandır.",
        "Hz. Yakûb" to "Hz. İshak'ın oğlu, İsrâil lakabıyla bilinir. Oğlu Yûsuf'un ayrılığına sabretti.",
        "Hz. Yûsuf" to "Kardeşlerince kuyuya atıldı, Mısır'a vezir oldu. Kur'an'da kıssası 'en güzel kıssa' diye anılır.",
        "Hz. Eyyûb" to "Malını, evlatlarını ve sağlığını kaybetti; sabrıyla örnek gösterilir.",
        "Hz. Zülkifl" to "Sabırlı ve salih kullardan olarak Kur'an'da anılır.",
        "Hz. Şuayb" to "Medyen halkına gönderildi. Ölçü ve tartıda hileyi yasakladı.",
        "Hz. Mûsâ" to "Kelîmullah. Firavun'a karşı İsrâiloğullarını kurtardı; kendisine Tevrat verildi.",
        "Hz. Hârûn" to "Hz. Mûsâ'nın kardeşi ve yardımcısı.",
        "Hz. Dâvûd" to "Kendisine Zebur verildi. Hem peygamber hem hükümdardı, demiri işlerdi.",
        "Hz. Süleyman" to "Hz. Dâvûd'un oğlu. Rüzgâra, cinlere hükmeder, kuşların dilini bilirdi.",
        "Hz. İlyas" to "Baal putuna tapan kavmini tevhide çağırdı.",
        "Hz. Elyesa" to "Hz. İlyas'tan sonra İsrâiloğullarına gönderildi.",
        "Hz. Yûnus" to "Zünnûn (balık sahibi). Balığın karnında 'Lâ ilâhe illâ ente sübhâneke' diye dua etti.",
        "Hz. Zekeriyyâ" to "Hz. Meryem'in bakımını üstlendi. İleri yaşında Yahyâ ile müjdelendi.",
        "Hz. Yahyâ" to "Hz. Zekeriyyâ'nın oğlu. Hz. Îsâ'yı tasdik etti.",
        "Hz. Îsâ" to "Babasız dünyaya geldi, beşikte konuştu. Kendisine İncil verildi.",
        "Hz. Muhammed (s.a.v.)" to "Son peygamber, âlemlere rahmet. Kendisine Kur'an-ı Kerim indirildi.",
    ).mapIndexed { i, (n, info) -> Peygamber(i + 1, n, info) }
}

data class Hadis(val text: String, val source: String)

object Hadisler {
    val list = listOf(
        Hadis("Ameller ancak niyetlere göredir. Herkese niyet ettiği şey vardır.", "Buhârî, Müslim"),
        Hadis("Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.", "Buhârî, Müslim"),
        Hadis("Sizin en hayırlınız Kur'an'ı öğrenen ve öğretendir.", "Buhârî"),
        Hadis("Müslüman, elinden ve dilinden Müslümanların emin olduğu kimsedir.", "Buhârî, Müslim"),
        Hadis("Sizden biriniz, kendisi için istediğini kardeşi için de istemedikçe gerçek anlamda iman etmiş olmaz.", "Buhârî, Müslim"),
        Hadis("Temizlik imanın yarısıdır.", "Müslim"),
        Hadis("Allah'a ve ahiret gününe iman eden ya hayır söylesin ya da sussun.", "Buhârî, Müslim"),
        Hadis("Merhamet etmeyene merhamet olunmaz.", "Buhârî, Müslim"),
        Hadis("Kardeşine tebessüm etmen sadakadır.", "Tirmizî"),
        Hadis("Kişinin, kendisini ilgilendirmeyen şeyi terk etmesi, onun Müslümanlığının güzelliğindendir.", "Tirmizî"),
        Hadis("Güçlü kişi güreşte rakibini yenen değil, öfkelendiği zaman kendine hâkim olandır.", "Buhârî, Müslim"),
        Hadis("Allah sizin suretlerinize ve mallarınıza bakmaz; kalplerinize ve amellerinize bakar.", "Müslim"),
        Hadis("Amellerin Allah katında en sevimlisi, az da olsa devamlı olanıdır.", "Buhârî, Müslim"),
        Hadis("Mümin mümin için, parçaları birbirini tutan bir bina gibidir.", "Buhârî, Müslim"),
        Hadis("Hayra vesile olan, onu yapan gibidir.", "Tirmizî"),
        Hadis("İki nimet vardır ki insanların çoğu onlarda aldanmıştır: sağlık ve boş vakit.", "Buhârî"),
        Hadis("Bizi aldatan bizden değildir.", "Müslim"),
        Hadis("Dua ibadetin özüdür.", "Tirmizî"),
        Hadis("Birbirinize hediye verin ki aranızda sevgi artsın.", "Buhârî, el-Edebü'l-Müfred"),
        Hadis("İnsanlara teşekkür etmeyen Allah'a da şükretmez.", "Tirmizî, Ebû Dâvûd"),
    )
}

data class DiniGun(val name: String, val date: LocalDate, val emoji: String, val days: Int = 1) {
    val info: String get() = DiniGunler.info.entries.firstOrNull { name.startsWith(it.key) }?.value.orEmpty()
}

/** Diyanet İşleri Başkanlığı 2027 dinî günler takvimi. */
object DiniGunler {
    val list = listOf(
        DiniGun("Miraç Kandili", LocalDate.of(2027, 1, 4), "🌌"),
        DiniGun("Berat Kandili", LocalDate.of(2027, 1, 22), "🕯️"),
        DiniGun("Ramazan başlangıcı", LocalDate.of(2027, 2, 8), "🌙"),
        DiniGun("Kadir Gecesi", LocalDate.of(2027, 3, 5), "✨"),
        DiniGun("Ramazan Bayramı Arefesi", LocalDate.of(2027, 3, 8), "🌇"),
        DiniGun("Ramazan Bayramı", LocalDate.of(2027, 3, 9), "🎉", 3),
        DiniGun("Kurban Bayramı Arefesi", LocalDate.of(2027, 5, 15), "🌇"),
        DiniGun("Kurban Bayramı", LocalDate.of(2027, 5, 16), "🐑", 4),
        DiniGun("Hicrî Yılbaşı (1449)", LocalDate.of(2027, 6, 6), "📅"),
        DiniGun("Aşure Günü", LocalDate.of(2027, 6, 15), "🍲"),
        DiniGun("Mevlid Kandili", LocalDate.of(2027, 8, 13), "🌹"),
        DiniGun("Üç Aylar başlangıcı", LocalDate.of(2027, 11, 29), "🌙"),
        DiniGun("Regâib Kandili", LocalDate.of(2027, 12, 2), "🕯️"),
        DiniGun("Miraç Kandili", LocalDate.of(2027, 12, 24), "🌌"),
    )

    /** Her günün kısa açıklaması (Diyanet ilmihal ve dinî günler rehberinden özetlenmiştir). */
    val info = linkedMapOf(
        "Miraç" to "Peygamberimizin (s.a.v.) Mescid-i Haram'dan Mescid-i Aksâ'ya götürüldüğü (İsrâ) ve oradan göklere yükseltildiği (Mi'râc) gecedir. Beş vakit namaz bu gece farz kılınmış, Bakara sûresinin son iki ayeti bu gece bildirilmiştir. Recep ayının 27. gecesine denk gelir. Gece namaz, Kur'an, dua ve tövbe ile ihya edilir.",
        "Berat" to "Şaban ayının 15. gecesidir. \"Berat\" kurtuluş ve aklanma demektir. Allah'ın rahmet ve mağfiretinin bol olduğu, tövbe ve duaların kabulünün umulduğu bir gece olarak bilinir. Geceyi ibadetle, ertesi günü oruçla geçirmek güzel karşılanmıştır.",
        "Ramazan başlangıcı" to "Kur'an-ı Kerim'in indirildiği ve orucun farz kılındığı mübarek ayın ilk günüdür. İlk teravih namazı bir önceki akşam kılınır, ilk sahura bu gecenin sonunda kalkılır. Ramazan; oruç, mukabele, sadaka ve paylaşma ayıdır.",
        "Kadir" to "Kur'an'ın indirilmeye başlandığı gecedir. Kadir sûresinde \"bin aydan daha hayırlı\" olduğu bildirilir. Ramazan'ın son on gecesinde aranması tavsiye edilmiş, Türkiye'de 27. gece olarak ihya edilir. Namaz, Kur'an, zikir ve dua ile geçirilir.",
        "Ramazan Bayramı Arefesi" to "Bayramdan önceki gündür. Fıtır sadakası (fitre) en geç bayram namazından önce verilmelidir. Bayram hazırlıkları yapılır, kabir ziyaretleri ve yakınları arama gelenekleri yaşatılır.",
        "Ramazan Bayramı" to "Ramazan orucunu tamamlamanın sevinciyle kutlanan, Şevval ayının ilk üç günüdür. Bayram namazı güneş doğduktan yaklaşık 45 dakika sonra camide cemaatle kılınır. Bayramlaşma, büyükleri ziyaret, küslerin barışması ve çocukları sevindirmek bu günlerin güzel adetlerindendir.",
        "Kurban Bayramı Arefesi" to "Zilhicce ayının 9. günüdür; hacılar bu gün Arafat'ta vakfe yapar. Arefe günü sabah namazından başlayarak bayramın dördüncü günü ikindi namazına kadar 23 vakit farz namazdan sonra teşrik tekbiri getirilir: \"Allâhü ekber Allâhü ekber, lâ ilâhe illallâhü vallâhü ekber, Allâhü ekber ve lillâhi'l-hamd.\"",
        "Kurban Bayramı" to "Hz. İbrahim'in Allah'a teslimiyetini anan, kurban ibadetinin yerine getirildiği dört gündür. Kurban, bayram namazından sonra kesilir ve üçüncü günün akşamına kadar kesilebilir. Etin bir kısmı ihtiyaç sahiplerine dağıtılır.",
        "Hicrî Yılbaşı" to "Peygamberimizin Mekke'den Medine'ye hicretini başlangıç alan Hicrî takvimin ilk günüdür (1 Muharrem). Hz. Ömer döneminde takvimin başlangıcı olarak kabul edilmiştir.",
        "Aşure" to "Muharrem ayının 10. günüdür. Bu günü bir gün öncesi ya da sonrasıyla birlikte oruçla geçirmek sünnettir. Hz. Nuh'un gemisinin karaya oturduğu, Hz. Musa'nın Firavun'dan kurtulduğu gün olarak anılır; Kerbelâ hadisesi de bu güne denk gelir. Aşure tatlısı pişirilip komşularla paylaşılır.",
        "Mevlid" to "Peygamberimiz Hz. Muhammed'in (s.a.v.) dünyaya teşrif ettiği gecedir (Rebîülevvel'in 12. gecesi, 571). Onun hayatını, ahlakını ve sünnetini hatırlamak, salavat getirmek ve mevlid okumak bu gecenin güzel adetlerindendir.",
        "Üç Aylar" to "Recep, Şaban ve Ramazan aylarına \"üç aylar\" denir. Ramazan'a manevi hazırlık mevsimi olarak görülür; tövbe, nafile ibadet ve oruçla değerlendirilir. Peygamberimizin bu aylarda \"Allah'ım! Recep ve Şaban'ı bize mübarek kıl ve bizi Ramazan'a ulaştır\" diye dua ettiği rivayet edilir.",
        "Regâib" to "Recep ayının ilk cuma gecesidir. \"Regâib\" çokça istenen, değerli şeyler demektir. Üç ayların ilk kandili olarak dua, tövbe ve nafile ibadetle ihya edilir.",
    )

    fun next(today: LocalDate = LocalDate.now()) = list.firstOrNull { !it.date.plusDays(it.days - 1L).isBefore(today) }
}
