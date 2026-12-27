package app.namaztakip.content

/** Uygulamadaki sureler: Türkçe ad, anlam ve Türkçe okunuş. Arapça metin ve meal assets/quran/surahs.json'dan gelir. */
data class SureInfo(val no: Int, val name: String, val meaning: String, val okunus: List<String>, val surah: Int = no, val from: Int = 1) {
    /** Kur'an'daki gerçek sûre numarası ve ayet aralığı (Âyete'l-Kürsî gibi bölümler için). */
    val range get() = from until from + okunus.size
}

object Sureler {
    const val BESMELE = "Bismillâhirrahmânirrahîm."

    val list = listOf(
        SureInfo(1, "Fâtiha", "Açılış", listOf(
            "Bismillâhirrahmânirrahîm.", "Elhamdü lillâhi rabbil'âlemîn.", "Errahmânirrahîm.", "Mâliki yevmiddîn.",
            "İyyâke na'büdü ve iyyâke nesta'în.", "İhdinas-sırâtal müstakîm.",
            "Sırâtallezîne en'amte aleyhim ğayril mağdûbi aleyhim ve leddâllîn.")),
        SureInfo(2255, "Âyete'l-Kürsî", "Bakara 255", listOf(
            "Allâhü lâ ilâhe illâ hüvel hayyül kayyûm, lâ te'huzühû sinetün ve lâ nevm, lehû mâ fis-semâvâti ve mâ fil ard, men zellezî yeşfeu indehû illâ bi iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi şey'in min ilmihî illâ bimâ şâ', vesia kürsiyyühüs-semâvâti vel ard, ve lâ yeûdühû hıfzuhümâ ve hüvel aliyyül azîm."),
            surah = 2, from = 255),
        SureInfo(2285, "Âmenerrasûlü", "Bakara 285-286", listOf(
            "Âmenerrasûlü bimâ ünzile ileyhi min rabbihî vel mü'minûn, küllün âmene billâhi ve melâiketihî ve kütübihî ve rusülih, lâ nüferriku beyne ehadin min rusülih, ve kâlû semi'nâ ve ata'nâ ğufrâneke rabbenâ ve ileykel masîr.",
            "Lâ yükellifullâhü nefsen illâ vüs'ahâ, lehâ mâ kesebet ve aleyhâ mektesebet, rabbenâ lâ tüâhiznâ in nesînâ ev ahta'nâ, rabbenâ ve lâ tahmil aleynâ isran kemâ hameltehû alellezîne min kablinâ, rabbenâ ve lâ tühammilnâ mâ lâ tâkate lenâ bih, va'fü annâ, vağfir lenâ, verhamnâ, ente mevlânâ fensurnâ alel kavmil kâfirîn."),
            surah = 2, from = 285),
        SureInfo(93, "Duhâ", "Kuşluk vakti", listOf(
            "Ved-duhâ.", "Vel leyli izâ secâ.", "Mâ vedde'ake rabbüke ve mâ kalâ.", "Ve lel âhiratü hayrun leke minel ûlâ.",
            "Ve lesevfe yu'tîke rabbüke fe terdâ.", "Elem yecidke yetîmen fe âvâ.", "Ve vecedeke dâllen fe hedâ.",
            "Ve vecedeke âilen fe ağnâ.", "Fe emmel yetîme felâ takhar.", "Ve emmes-sâile felâ tenhar.", "Ve emmâ bi ni'meti rabbike fe haddis.")),
        SureInfo(94, "İnşirâh", "Göğsün açılması", listOf(
            "Elem neşrah leke sadrak.", "Ve vada'nâ anke vizrak.", "Ellezî enkada zahrak.", "Ve rafa'nâ leke zikrak.",
            "Fe inne me'al usri yüsrâ.", "İnne me'al usri yüsrâ.", "Fe izâ ferağte fensab.", "Ve ilâ rabbike ferğab.")),
        SureInfo(95, "Tîn", "İncir", listOf(
            "Vet-tîni vez-zeytûn.", "Ve tûri sînîn.", "Ve hâzel beledil emîn.", "Lekad halaknel insâne fî ahseni takvîm.",
            "Sümme radednâhü esfele sâfilîn.", "İllellezîne âmenû ve amilus-sâlihâti fe lehüm ecrun ğayru memnûn.",
            "Fe mâ yükezzibüke ba'dü bid-dîn.", "E leysallâhü bi ahkemil hâkimîn.")),
        SureInfo(97, "Kadr", "Kadir gecesi", listOf(
            "İnnâ enzelnâhü fî leyletil kadr.", "Ve mâ edrâke mâ leyletül kadr.", "Leyletül kadri hayrun min elfi şehr.",
            "Tenezzelül melâiketü ver-rûhu fîhâ bi izni rabbihim min külli emr.", "Selâmün hiye hattâ matla'il fecr.")),
        SureInfo(99, "Zilzâl", "Deprem", listOf(
            "İzâ zülziletil ardu zilzâlehâ.", "Ve ahrecetil ardu eskâlehâ.", "Ve kâlel insânü mâ lehâ.", "Yevmeizin tühaddisü ahbârahâ.",
            "Bi enne rabbeke evhâ lehâ.", "Yevmeizin yasdürun-nâsü eştâten li yürav a'mâlehüm.",
            "Fe men ya'mel miskâle zerratin hayran yerah.", "Ve men ya'mel miskâle zerratin şerran yerah.")),
        SureInfo(100, "Âdiyât", "Koşanlar", listOf(
            "Vel âdiyâti dabhâ.", "Fel mûriyâti kadhâ.", "Fel muğîrâti subhâ.", "Fe eserne bihî nak'â.", "Fe vesatne bihî cem'â.",
            "İnnel insâne li rabbihî le kenûd.", "Ve innehû alâ zâlike le şehîd.", "Ve innehû li hubbil hayri le şedîd.",
            "E fe lâ ya'lemü izâ bu'sira mâ fil kubûr.", "Ve hussıla mâ fis-sudûr.", "İnne rabbehüm bihim yevmeizin le habîr.")),
        SureInfo(101, "Kâria", "Kapı çalan", listOf(
            "El kâria.", "Mel kâria.", "Ve mâ edrâke mel kâria.", "Yevme yekûnün-nâsü kel ferâşil mebsûs.",
            "Ve tekûnül cibâlü kel ıhnil menfûş.", "Fe emmâ men sekulet mevâzînüh.", "Fe hüve fî îşetin râdıyeh.",
            "Ve emmâ men haffet mevâzînüh.", "Fe ümmühû hâviyeh.", "Ve mâ edrâke mâ hiyeh.", "Nârun hâmiyeh.")),
        SureInfo(102, "Tekâsür", "Çokluk yarışı", listOf(
            "Elhâkümüt-tekâsür.", "Hattâ zürtümül mekâbir.", "Kellâ sevfe ta'lemûn.", "Sümme kellâ sevfe ta'lemûn.",
            "Kellâ lev ta'lemûne ilmel yakîn.", "Le teravünnel cahîm.", "Sümme le teravünnehâ aynel yakîn.",
            "Sümme le tüs'elünne yevmeizin anin-naîm.")),
        SureInfo(104, "Hümeze", "Arkadan çekiştiren", listOf(
            "Veylün li külli hümezetin lümezeh.", "Ellezî ceme'a mâlen ve addedeh.", "Yahsebü enne mâlehû ahledeh.",
            "Kellâ le yünbezenne fil hutameh.", "Ve mâ edrâke mel hutameh.", "Nârullâhil mûkadeh.",
            "Elletî tettali'u alel ef'ideh.", "İnnehâ aleyhim mü'sadeh.", "Fî amedin mümeddedeh.")),
        SureInfo(103, "Asr", "Zaman", listOf(
            "Vel'asr.", "İnnel insâne lefî husr.",
            "İllellezîne âmenû ve amilüs-sâlihâti ve tevâsav bil hakkı ve tevâsav bis-sabr.")),
        SureInfo(105, "Fîl", "Fil", listOf(
            "Elem tera keyfe fe'ale rabbüke bi ashâbil fîl.", "Elem yec'al keydehüm fî tadlîl.",
            "Ve ersele aleyhim tayran ebâbîl.", "Termîhim bi hıcâratin min siccîl.", "Fece'alehüm ke'asfin me'kûl.")),
        SureInfo(106, "Kureyş", "Kureyş kabilesi", listOf(
            "Li îlâfi kureyş.", "Îlâfihim rihleteş-şitâi ves-sayf.", "Felya'büdû rabbe hâzel beyt.",
            "Ellezî et'amehüm min cû'in ve âmenehüm min havf.")),
        SureInfo(107, "Mâûn", "Yardım", listOf(
            "Era'eytellezî yükezzibü bid-dîn.", "Fezâlikellezî yedü'ul yetîm.", "Ve lâ yehuddu alâ ta'âmil miskîn.",
            "Feveylün lil musallîn.", "Ellezîne hüm an salâtihim sâhûn.", "Ellezîne hüm yürâûn.", "Ve yemne'ûnel mâ'ûn.")),
        SureInfo(108, "Kevser", "Bol nimet", listOf(
            "İnnâ a'taynâkel kevser.", "Fesalli li rabbike venhar.", "İnne şânieke hüvel ebter.")),
        SureInfo(109, "Kâfirûn", "İnkâr edenler", listOf(
            "Kul yâ eyyühel kâfirûn.", "Lâ a'büdü mâ ta'büdûn.", "Ve lâ entüm âbidûne mâ a'büd.",
            "Ve lâ ene âbidün mâ abedtüm.", "Ve lâ entüm âbidûne mâ a'büd.", "Leküm dînüküm ve liye dîn.")),
        SureInfo(110, "Nasr", "Yardım ve zafer", listOf(
            "İzâ câe nasrullâhi vel feth.", "Ve raeyten-nâse yedhulûne fî dînillâhi efvâcâ.",
            "Fesebbih bi hamdi rabbike vestağfirh, innehû kâne tevvâbâ.")),
        SureInfo(111, "Tebbet", "Kurusun", listOf(
            "Tebbet yedâ ebî lehebin ve tebb.", "Mâ ağnâ anhü mâlühû ve mâ keseb.", "Seyaslâ nâran zâte leheb.",
            "Vemraetühû, hammâletel hatab.", "Fî cîdihâ hablün min mesed.")),
        SureInfo(112, "İhlâs", "Samimiyet, tevhid", listOf(
            "Kul hüvallâhü ehad.", "Allâhüs-samed.", "Lem yelid ve lem yûled.", "Ve lem yekün lehû küfüven ehad.")),
        SureInfo(113, "Felak", "Sabah aydınlığı", listOf(
            "Kul e'ûzü bi rabbil felak.", "Min şerri mâ halak.", "Ve min şerri ğâsikın izâ vekab.",
            "Ve min şerrin-neffâsâti fil'ukad.", "Ve min şerri hâsidin izâ hased.")),
        SureInfo(114, "Nâs", "İnsanlar", listOf(
            "Kul e'ûzü bi rabbin-nâs.", "Melikin-nâs.", "İlâhin-nâs.", "Min şerril vesvâsil hannâs.",
            "Ellezî yüvesvisü fî sudûrin-nâs.", "Minel cinneti ven-nâs.")),
    )
}
