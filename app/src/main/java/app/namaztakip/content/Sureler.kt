package app.namaztakip.content

/** Uygulamadaki sureler: Türkçe ad, anlam ve Türkçe okunuş. Arapça metin ve meal assets/quran/surahs.json'dan gelir. */
data class SureInfo(val no: Int, val name: String, val meaning: String, val okunus: List<String>)

object Sureler {
    const val BESMELE = "Bismillâhirrahmânirrahîm."

    val list = listOf(
        SureInfo(1, "Fâtiha", "Açılış", listOf(
            "Bismillâhirrahmânirrahîm.", "Elhamdü lillâhi rabbil'âlemîn.", "Errahmânirrahîm.", "Mâliki yevmiddîn.",
            "İyyâke na'büdü ve iyyâke nesta'în.", "İhdinas-sırâtal müstakîm.",
            "Sırâtallezîne en'amte aleyhim ğayril mağdûbi aleyhim ve leddâllîn.")),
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
