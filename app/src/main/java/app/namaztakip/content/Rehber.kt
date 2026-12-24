package app.namaztakip.content

import java.time.LocalDate

/** Namazda okunan dualar: okunuş ve Diyanet meali. */
data class Dua(val title: String, val emoji: String, val where: String, val okunus: String, val meal: String)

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

data class DiniGun(val name: String, val date: LocalDate, val emoji: String, val days: Int = 1)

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

    fun next(today: LocalDate = LocalDate.now()) = list.firstOrNull { !it.date.plusDays(it.days - 1L).isBefore(today) }
}
