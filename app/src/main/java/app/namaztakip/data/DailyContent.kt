package app.namaztakip.data

import java.time.LocalDate

enum class DailyKind(val title: String) { AYET("Günün Ayeti"), HADIS("Günün Hadisi"), DUA("Günün Duası") }

data class DailyText(val text: String, val source: String)

/**
 * Çevrimdışı günlük içerik. Ayet mealleri Diyanet İşleri Başkanlığı Kur'an Yolu mealine,
 * hadisler Kütüb-i Sitte'deki bilinen rivayetlere dayanır; kaynak her metnin altında verilir.
 * Her gün yılın gününe göre sırayla bir metin seçilir.
 */
object DailyContent {
    val ayetler = listOf(
        DailyText("Öyleyse yalnız beni anın ki ben de sizi anayım. Bana şükredin, sakın nankörlük etmeyin.", "Bakara 2/152"),
        DailyText("Ey iman edenler! Sabır ve namaz ile Allah'tan yardım isteyin. Şüphesiz Allah sabredenlerle beraberdir.", "Bakara 2/153"),
        DailyText("Kullarım sana beni sorduklarında, bilsinler ki ben çok yakınım. Bana dua ettiğinde dua edenin dileğine karşılık veririm.", "Bakara 2/186"),
        DailyText("Allah hiç kimseye gücünün yeteceğinden fazlasını yüklemez.", "Bakara 2/286"),
        DailyText("Namazı dosdoğru kıl. Çünkü namaz, hayâsızlıktan ve kötülükten alıkoyar. Allah'ı anmak elbette en büyük ibadettir.", "Ankebût 29/45"),
        DailyText("Bunlar, iman edenler ve kalpleri Allah'ı anmakla huzura kavuşanlardır. Bilin ki kalpler ancak Allah'ı anmakla huzur bulur.", "Ra'd 13/28"),
        DailyText("Şüphesiz güçlükle beraber bir kolaylık vardır. Gerçekten, güçlükle beraber bir kolaylık vardır.", "İnşirâh 94/5-6"),
        DailyText("Şüphesiz ben Allah'ım. Benden başka hiçbir ilah yoktur. Bana ibadet et ve beni anmak için namaz kıl.", "Tâhâ 20/14"),
        DailyText("Şüphesiz namaz, müminlere belirli vakitlerde farz kılınmıştır.", "Nisâ 4/103"),
        DailyText("Müminler gerçekten kurtuluşa ermiştir. Onlar namazlarında huşû içindedirler.", "Mü'minûn 23/1-2"),
        DailyText("De ki: Ey kendilerinin aleyhine olarak haddi aşan kullarım! Allah'ın rahmetinden ümidinizi kesmeyin. Şüphesiz Allah bütün günahları bağışlar.", "Zümer 39/53"),
        DailyText("Kim Allah'a tevekkül ederse, Allah ona yeter.", "Talâk 65/3"),
        DailyText("Gevşemeyin, üzülmeyin. Eğer gerçekten iman etmişseniz üstün gelecek olan sizsiniz.", "Âl-i İmrân 3/139"),
        DailyText("Allah katında en değerli olanınız, O'na karşı gelmekten en çok sakınanınızdır.", "Hucurât 49/13"),
        DailyText("Sabrederek ve namaz kılarak Allah'tan yardım isteyin. Şüphesiz namaz, Allah'a saygıyla boyun eğenlerden başkasına ağır gelir.", "Bakara 2/45"),
        DailyText("Andolsun, insanı biz yarattık ve nefsinin ona ne fısıldadığını biliriz. Biz ona şah damarından daha yakınız.", "Kâf 50/16"),
        DailyText("Rabbin sana verecek, sen de razı olacaksın.", "Duhâ 93/5"),
        DailyText("Güneşin batıya kaymasından gecenin karanlığına kadar namazı kıl; bir de sabah namazını kıl.", "İsrâ 17/78"),
        DailyText("İyilik ile kötülük bir olmaz. Sen kötülüğü en güzel olan davranışla sav.", "Fussilet 41/34"),
        DailyText("Şüphesiz Allah, adaleti, iyilik yapmayı, yakınlara yardım etmeyi emreder.", "Nahl 16/90"),
    )

    val hadisler = listOf(
        DailyText("Ameller ancak niyetlere göredir. Herkese ancak niyet ettiği şey vardır.", "Buhârî, Bed'ü'l-vahy 1; Müslim, İmâre 155"),
        DailyText("Kıyamet gününde kulun ilk hesaba çekileceği ameli namazdır. Namazı düzgün olursa kurtuluşa erer.", "Tirmizî, Salât 188"),
        DailyText("Birinizin kapısının önünden bir nehir aksa ve o her gün beş defa yıkansa, üzerinde kir kalır mı? İşte beş vakit namaz da böyledir; Allah onlarla günahları siler.", "Buhârî, Mevâkît 6; Müslim, Mesâcid 283"),
        DailyText("Cemaatle kılınan namaz, tek başına kılınan namazdan yirmi yedi derece daha faziletlidir.", "Buhârî, Ezân 30; Müslim, Mesâcid 249"),
        DailyText("Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.", "Buhârî, İlim 11; Müslim, Cihâd 8"),
        DailyText("Sizin en hayırlınız Kur'an'ı öğrenen ve öğretendir.", "Buhârî, Fezâilü'l-Kur'ân 21"),
        DailyText("Sizden biri, kendisi için istediğini kardeşi için de istemedikçe gerçek anlamda iman etmiş olmaz.", "Buhârî, Îmân 7; Müslim, Îmân 71"),
        DailyText("Allah katında amellerin en sevimlisi, az da olsa devamlı olanıdır.", "Buhârî, Rikâk 18; Müslim, Müsâfirîn 218"),
        DailyText("Güçlü kimse, güreşte rakibini yenen değil, öfkelendiği zaman kendine hâkim olandır.", "Buhârî, Edeb 76; Müslim, Birr 107"),
        DailyText("Müslüman, elinden ve dilinden Müslümanların emin olduğu kimsedir.", "Buhârî, Îmân 4; Müslim, Îmân 64"),
        DailyText("Allah'a ve ahiret gününe iman eden ya hayır söylesin ya da sussun.", "Buhârî, Edeb 31; Müslim, Îmân 74"),
        DailyText("Kulun Rabbine en yakın olduğu an secde hâlidir. Öyleyse secdede çokça dua edin.", "Müslim, Salât 215"),
        DailyText("Temizlik imanın yarısıdır.", "Müslim, Tahâret 1"),
        DailyText("Kim sabah namazını kılarsa Allah'ın himayesindedir.", "Müslim, Mesâcid 261"),
        DailyText("Kardeşini güler yüzle karşılaman sadakadır.", "Tirmizî, Birr 36"),
        DailyText("Nerede olursan ol Allah'a karşı gelmekten sakın. Kötülüğün ardından bir iyilik yap ki onu silsin. İnsanlara güzel ahlakla davran.", "Tirmizî, Birr 55"),
        DailyText("Merhamet etmeyene merhamet olunmaz.", "Buhârî, Edeb 18; Müslim, Fezâil 65"),
        DailyText("İki nimet vardır ki insanların çoğu onlar hakkında aldanmıştır: Sağlık ve boş vakit.", "Buhârî, Rikâk 1"),
    )

    val dualar = listOf(
        DailyText("Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.", "Bakara 2/201"),
        DailyText("Rabbim! İlmimi artır.", "Tâhâ 20/114"),
        DailyText("Rabbimiz! Hesap gününde beni, anne babamı ve bütün müminleri bağışla.", "İbrâhîm 14/41"),
        DailyText("Rabbim! Beni ve neslimden gelecekleri namazı dosdoğru kılanlardan eyle. Rabbimiz! Duamı kabul et.", "İbrâhîm 14/40"),
        DailyText("Rabbim! Göğsümü genişlet, işimi kolaylaştır, dilimdeki düğümü çöz ki sözümü anlasınlar.", "Tâhâ 20/25-28"),
        DailyText("Rabbimiz! Bizi doğru yola ilettikten sonra kalplerimizi eğriltme. Bize katından bir rahmet bağışla. Şüphesiz sen çok bağışlayansın.", "Âl-i İmrân 3/8"),
        DailyText("Rabbimiz! Unutur veya yanılırsak bizi sorumlu tutma. Bizi affet, bizi bağışla, bize merhamet et.", "Bakara 2/286"),
        DailyText("Allah'ım! Senden hidayet, takva, iffet ve gönül zenginliği isterim.", "Müslim, Zikir 72"),
        DailyText("Allah'ım! Seni anmak, sana şükretmek ve sana güzelce ibadet etmek için bana yardım et.", "Ebû Dâvûd, Vitir 26"),
        DailyText("Ey kalpleri evirip çeviren Allah'ım! Kalbimi dinin üzere sabit kıl.", "Tirmizî, Kader 7"),
        DailyText("Rabbimiz! Bize gözümüzü aydınlatacak eşler ve nesiller bağışla ve bizi takva sahiplerine önder kıl.", "Furkân 25/74"),
        DailyText("Allah'ım! Sen affedicisin, affetmeyi seversin; beni de affet.", "Tirmizî, Deavât 84"),
        DailyText("Allah bize yeter; O ne güzel vekildir.", "Âl-i İmrân 3/173"),
        DailyText("Rabbimiz! Bize tarafından bir rahmet ver ve içinde bulunduğumuz durumdan bize bir kurtuluş yolu hazırla.", "Kehf 18/10"),
        DailyText("Rabbim! Bana ve anne babama verdiğin nimetlere şükretmemi ve razı olacağın salih amel işlememi sağla.", "Ahkâf 46/15"),
    )

    fun forDate(kind: DailyKind, date: LocalDate = LocalDate.now()): DailyText {
        val list = when (kind) {
            DailyKind.AYET -> ayetler
            DailyKind.HADIS -> hadisler
            DailyKind.DUA -> dualar
        }
        val index = (date.toEpochDay() % list.size).toInt().let { if (it < 0) it + list.size else it }
        return list[index]
    }
}
