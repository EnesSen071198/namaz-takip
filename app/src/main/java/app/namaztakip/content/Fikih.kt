package app.namaztakip.content

/** Hanefî mezhebine göre temel namaz ilmihali. Kaynak: Diyanet İşleri Başkanlığı, İlmihal ve namaz rehberi. */
data class FikihSection(val title: String, val emoji: String, val intro: String, val items: List<Pair<String, String>>)

object Fikih {
    val sections = listOf(
        FikihSection(
            "Abdest nasıl alınır", "💧",
            "Abdestin 4 farzı vardır: yüzü yıkamak, kolları dirseklerle birlikte yıkamak, başın dörtte birini meshetmek, ayakları topuklarla birlikte yıkamak. Aşağıdaki sıra sünnete uygun alınışıdır.",
            listOf(
                "Niyet ve besmele" to "Kalben abdest almaya niyet edilir, \"Bismillâhirrahmânirrahîm\" denir.",
                "Eller" to "Eller bileklere kadar üç kez yıkanır, parmak araları ovulur.",
                "Ağız" to "Sağ elle ağza üç kez su alınıp çalkalanır.",
                "Burun" to "Sağ elle buruna üç kez su çekilir, sol elle temizlenir.",
                "Yüz" to "Alından çene altına, iki kulak yumuşağına kadar yüz üç kez yıkanır. (Farz)",
                "Kollar" to "Önce sağ, sonra sol kol dirseklerle birlikte üç kez yıkanır. (Farz)",
                "Baş" to "Islak sağ elin içiyle başın en az dörtte biri meshedilir. (Farz)",
                "Kulaklar ve boyun" to "Serçe parmaklarla kulak içleri, başparmaklarla kulak arkası, ellerin dış yüzüyle boyun meshedilir.",
                "Ayaklar" to "Önce sağ, sonra sol ayak topuklarla birlikte üç kez yıkanır, parmak araları hilallenir. (Farz)",
            ),
        ),
        FikihSection(
            "Abdesti bozan durumlar", "⚠️",
            "Bu durumlardan biri olduğunda namaz için yeniden abdest almak gerekir.",
            listOf(
                "Tuvalet ihtiyacı" to "Ön veya arka yoldan herhangi bir şeyin çıkması.",
                "Kan, irin" to "Vücudun bir yerinden kan veya irin çıkıp akması.",
                "Kusmak" to "Ağız dolusu kusmak.",
                "Uyumak" to "Yaslanarak veya uzanarak uyumak.",
                "Bayılmak" to "Aklın gitmesi, bayılmak, sarhoş olmak.",
                "Namazda gülmek" to "Rükû ve secdeli bir namazda yanındakinin duyacağı kadar gülmek (hem abdesti hem namazı bozar).",
            ),
        ),
        FikihSection(
            "Namazın farzları", "📋",
            "Namazın 12 farzı vardır. Bunlardan biri eksik olursa namaz sahih olmaz.",
            listOf(
                "Dışındakiler (şartlar)" to "1) Hadesten taharet (abdest/gusül)  2) Necasetten taharet (beden, elbise, yer temizliği)  3) Setr-i avret (örtünmek)  4) İstikbal-i kıble (kıbleye dönmek)  5) Vakit  6) Niyet",
                "İçindekiler (rükünler)" to "1) İftitah tekbiri  2) Kıyam (ayakta durmak)  3) Kıraat (Kur'an okumak)  4) Rükû  5) Secde  6) Ka'de-i ahîre (son oturuş)",
            ),
        ),
        FikihSection(
            "İki rekâtlı namaz nasıl kılınır", "🧎",
            "Sabah namazının sünneti örnek alınmıştır. Farzlarda ve diğer namazlarda yalnızca niyet ve rekât sayısı değişir.",
            listOf(
                "1. Niyet" to "Kıbleye dönülür, ayaklar arasında dört parmak kadar açıklık bırakılır. \"Niyet ettim Allah rızası için bugünkü sabah namazının sünnetini kılmaya\" diye kalben niyet edilir.",
                "2. İftitah tekbiri" to "Erkekler ellerini kulak hizasına, kadınlar omuz hizasına kaldırıp \"Allâhu Ekber\" der. Eller bağlanır.",
                "3. Kıyam" to "Sübhâneke, Eûzü-Besmele, Fâtiha ve bir sure (örneğin Kevser) okunur.",
                "4. Rükû" to "\"Allâhu Ekber\" diyerek eğilinir, üç kez \"Sübhâne Rabbiye'l-Azîm\" denir. \"Semiallâhu limen hamideh\" diyerek doğrulunur, \"Rabbenâ leke'l-hamd\" denir.",
                "5. Secdeler" to "\"Allâhu Ekber\" diyerek secdeye varılır, üç kez \"Sübhâne Rabbiye'l-A'lâ\" denir. Kısa bir oturuştan sonra ikinci secde yapılır.",
                "6. İkinci rekât" to "Ayağa kalkılır. Besmele, Fâtiha ve bir sure okunur; rükû ve iki secde aynı şekilde yapılır.",
                "7. Son oturuş" to "Oturulur; Tahiyyât (Ettehiyyâtü), Salli-Barik ve Rabbenâ duaları okunur.",
                "8. Selam" to "Önce sağa, sonra sola \"Esselâmü aleyküm ve rahmetullâh\" diyerek selam verilir.",
            ),
        ),
        FikihSection(
            "Dört rekâtlı namaz", "4️⃣",
            "İkinci rekâttan sonra oturulur (ilk oturuş), yalnızca Tahiyyât okunup üçüncü rekâta kalkılır.",
            listOf(
                "Sünnetlerde" to "3. ve 4. rekâtlarda Fâtiha'dan sonra zamm-ı sure okunur. Gayr-i müekked sünnetlerde (ikindi ve yatsının ilk sünneti) ilk oturuşta Salli-Barik de okunur.",
                "Farzlarda" to "3. ve 4. rekâtlarda yalnızca Fâtiha okunur, sure eklenmez.",
                "Son oturuş" to "4. rekâttan sonra Tahiyyât, Salli-Barik, Rabbenâ okunup selam verilir.",
            ),
        ),
        FikihSection(
            "Vakitlere göre rekât sayıları", "🕰️",
            "Toplam günlük 40 rekât (vitir dahil).",
            listOf(
                "Sabah" to "2 sünnet + 2 farz",
                "Öğle" to "4 ilk sünnet + 4 farz + 2 son sünnet",
                "İkindi" to "4 sünnet (gayr-i müekked) + 4 farz",
                "Akşam" to "3 farz + 2 sünnet",
                "Yatsı" to "4 ilk sünnet (gayr-i müekked) + 4 farz + 2 son sünnet + 3 vitir (vacip)",
                "Cuma" to "4 ilk sünnet + 2 farz + 4 son sünnet (öğle namazının yerine)",
            ),
        ),
        FikihSection(
            "Vitir namazı", "🌌",
            "Yatsıdan sonra kılınan, Hanefî mezhebine göre vacip olan 3 rekâtlı namaz.",
            listOf(
                "İlk iki rekât" to "Normal kılınır, ikinci rekâttan sonra oturulup Tahiyyât okunur.",
                "Üçüncü rekât" to "Fâtiha ve sureden sonra eller kulaklara kaldırılıp \"Allâhu Ekber\" denir, eller bağlanır ve Kunut duaları okunur. Ardından rükû, secdeler ve son oturuş yapılır.",
            ),
        ),
        FikihSection(
            "Sehiv secdesi", "🔁",
            "Namazda bir vacip unutulur veya geciktirilirse namazın sonunda yapılır.",
            listOf(
                "Ne zaman" to "Örneğin ilk oturuşu unutmak, Fâtiha'yı okumayı unutmak, rekât sayısında şüpheye düşüp fazla rekât kılmak.",
                "Nasıl" to "Son oturuşta yalnızca Tahiyyât okunur, sağa selam verilir ve iki secde yapılır. Sonra tekrar oturulup Tahiyyât, Salli-Barik, Rabbenâ okunarak selam verilir.",
                "Farz unutulursa" to "Farzlardan biri terk edilirse sehiv secdesi yetmez, namaz yeniden kılınır.",
            ),
        ),
        FikihSection(
            "Namazı bozan durumlar", "⛔",
            "Bu durumlardan biri olursa namaz yeniden kılınır.",
            listOf(
                "Konuşmak" to "Az veya çok, bilerek veya unutarak konuşmak.",
                "Yemek, içmek" to "Namaz içinde bir şey yemek veya içmek.",
                "Göğsü kıbleden çevirmek" to "Özürsüz olarak göğsü kıble yönünden çevirmek.",
                "Amel-i kesîr" to "Dışarıdan bakanın namazda olmadığını düşüneceği kadar çok hareket etmek.",
                "Abdestin bozulması" to "Namaz sırasında abdesti bozan bir şeyin olması.",
            ),
        ),
    )
}
