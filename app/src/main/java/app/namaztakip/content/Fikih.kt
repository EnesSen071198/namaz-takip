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
        FikihSection(
            "Gusül (boy abdesti)", "🚿",
            "Cünüplük, hayız ve lohusalık sona erdiğinde gusül farz olur. Guslün 3 farzı vardır: ağza su vermek, buruna su vermek ve bütün bedeni kuru yer kalmayacak şekilde yıkamak.",
            listOf(
                "Niyet" to "Kalben gusletmeye niyet edilir, besmele çekilir.",
                "Temizlik" to "Eller yıkanır, bedendeki pislik varsa temizlenir.",
                "Abdest" to "Namaz abdesti gibi abdest alınır.",
                "Ağız ve burun" to "Ağza ve buruna üçer kez bolca su verilir. (Farz)",
                "Bütün beden" to "Önce baş, sonra sağ omuz, sonra sol omuz olmak üzere bütün bedene üç kez su dökülür; göbek çukuru, kulak arkası, saç dipleri gibi yerlerin ıslanmasına dikkat edilir. (Farz)",
                "Dikkat" to "Su geçirmeyen oje, yapıştırıcı gibi maddeler varsa önce çıkarılmalıdır; aksi hâlde gusül geçerli olmaz.",
            ),
        ),
        FikihSection(
            "Teyemmüm", "🪨",
            "Su bulunamadığında veya suyu kullanmak hastalık gibi bir sebeple zarar vereceğinde, abdest ve gusül yerine temiz toprakla teyemmüm yapılır. Teyemmümün 2 farzı vardır: niyet ve iki darp (elleri toprağa vurmak).",
            listOf(
                "Niyet" to "Abdest ya da gusül yerine teyemmüm yapmaya niyet edilir.",
                "Birinci darp" to "Eller temiz toprağa veya toprak cinsinden bir şeye vurulur, silkelenir ve bütün yüz meshedilir.",
                "İkinci darp" to "Eller yeniden toprağa vurulur; sol elle sağ kol, sağ elle sol kol dirseklerle birlikte meshedilir.",
                "Bozan durumlar" to "Abdesti bozan her şey teyemmümü de bozar. Ayrıca suyun bulunması veya özrün ortadan kalkmasıyla teyemmüm biter.",
            ),
        ),
        FikihSection(
            "Namazın vacipleri", "📌",
            "Vacipler farz kadar kesin olmasa da terk edilmemesi gereken görevlerdir. Unutularak terk edilirse sehiv secdesi yapılır, bilerek terk edilirse namazın yeniden kılınması gerekir.",
            listOf(
                "Fâtiha" to "Farzların ilk iki rekâtında, vitir ve nafilelerin her rekâtında Fâtiha okumak.",
                "Zamm-ı sûre" to "Fâtiha'dan sonra bir sûre ya da en az üç kısa ayet okumak.",
                "Ta'dîl-i erkân" to "Rükû, secde ve aralarındaki kalkışlarda organlar yatışacak kadar beklemek.",
                "Birinci oturuş" to "Üç ve dört rekâtlı namazlarda ikinci rekâttan sonra oturmak ve Ettehiyyâtü okumak.",
                "Sıraya uymak" to "Namazın rükünlerini sırasıyla yapmak; örneğin secdeleri art arda yapmak.",
                "Selam" to "Namazın sonunda \"Esselâmü aleyküm ve rahmetullâh\" diyerek selam vermek.",
                "Kunut ve tekbirler" to "Vitirde kunut duasını okumak, bayram namazlarında zâid tekbirleri almak.",
                "Sesli ve sessiz okuma" to "İmamın sabah, akşam ve yatsının ilk iki rekâtında sesli, öğle ve ikindide sessiz okuması.",
            ),
        ),
        FikihSection(
            "Namazın mekruhları", "🚫",
            "Mekruh, namazı bozmayan ama sevabını azaltan davranışlardır. Bunlardan kaçınmak namazın huşusunu korur.",
            listOf(
                "Elbise ve bedenle oynamak" to "Namazda gereksiz yere elbise, saç veya sakalla oynamak.",
                "Etrafa bakmak" to "Başı çevirerek sağa sola bakmak.",
                "Esnemek ve gerinmek" to "Esnemeyi engellemeye çalışmamak, gerinmek, parmak çıtlatmak.",
                "Gözleri yummak" to "Özürsüz olarak gözleri kapamak. (Huşuya yardımcı olacaksa mekruh değildir.)",
                "Sıkışıkken kılmak" to "Tuvalet ihtiyacı varken veya iştahla beklenen yemek hazırken namaza durmak.",
                "Kerahat vakitleri" to "Güneş doğarken, tam tepedeyken ve batarken namaz kılmak tahrîmen mekruhtur. Ayrıntısı için Keşfet → Kerahat Vakitleri.",
            ),
        ),
        FikihSection(
            "Cuma namazı", "🕌",
            "Cuma namazı; hür, mukim, sağlıklı ve akıllı erkeklere farzdır. Öğle vaktinde cemaatle kılınır ve o günün öğle namazının yerine geçer. Toplam 10 rekâttır.",
            listOf(
                "İlk sünnet" to "4 rekât, öğlenin ilk sünneti gibi kılınır.",
                "Hutbe" to "İmam iki hutbe okur. Hutbe dinlemek vaciptir; bu sırada konuşulmaz ve namaz kılınmaz.",
                "Farz" to "İmamla birlikte 2 rekât, cemaatle kılınır.",
                "Son sünnet" to "4 rekât, öğlenin ilk sünneti gibi kılınır.",
                "Zuhr-i âhir ve vaktin sünneti" to "Diyanet'in uygulamasında ardından 4 rekât zuhr-i âhir ve 2 rekât vaktin sünneti de kılınır.",
                "Kadınlar ve yolcular" to "Cuma namazı farz değildir; kılarlarsa öğle namazının yerine geçer.",
            ),
        ),
        FikihSection(
            "Bayram namazı", "🎉",
            "Ramazan ve Kurban bayramlarında, güneş doğup kerahat vakti çıktıktan sonra (yaklaşık 45 dakika) cemaatle 2 rekât kılınır. Hanefî mezhebine göre vaciptir. Ezan ve kamet yoktur, hutbe namazdan sonra okunur.",
            listOf(
                "Birinci rekât" to "İftitah tekbiri, Sübhâneke; sonra eller kaldırılarak üç zâid tekbir alınır (ilk ikisinde eller yana salınır, üçüncüde bağlanır). İmam Fâtiha ve sûre okur, rükû ve secdeler yapılır.",
                "İkinci rekât" to "İmam Fâtiha ve sûre okur; rükûdan önce üç zâid tekbir alınır, dördüncü tekbirle rükûya gidilir.",
                "Son" to "Oturuşta Ettehiyyâtü, salavatlar ve dualar okunup selam verilir.",
                "Teşrik tekbiri" to "Kurban Bayramı'nda arefe sabahından bayramın 4. günü ikindisine kadar her farzdan sonra okunur.",
            ),
        ),
        FikihSection(
            "Cenaze namazı", "🤍",
            "Ölen Müslüman için kılınan, farz-ı kifâye olan namazdır. Rükû ve secdesi yoktur; ayakta dört tekbirle kılınır.",
            listOf(
                "Niyet" to "\"Allah rızası için hazır olan cenaze namazını kılmaya, (erkekse) bu erkek, (kadınsa) bu kadın için duaya\" diye niyet edilir.",
                "1. tekbir" to "Eller kaldırılıp bağlanır, Sübhâneke okunur (\"ve celle senâük\" ile).",
                "2. tekbir" to "Eller kaldırılmadan tekbir alınır, Allâhümme salli ve bârik okunur.",
                "3. tekbir" to "Tekbir alınır, cenaze duası okunur; bilmeyen Rabbenâ âtinâ ya da Fâtiha'yı dua niyetiyle okur.",
                "4. tekbir" to "Tekbir alınır, önce sağa sonra sola selam verilir.",
            ),
        ),
        FikihSection(
            "Kaza namazı", "📝",
            "Vaktinde kılınamayan farz ve vitir namazları kaza edilir. Sünnetlerin kazası yoktur (sabah namazı aynı gün öğleye kadar sünnetiyle kaza edilebilir). Kaza namazı kerahat vakitleri dışında her zaman kılınabilir.",
            listOf(
                "Niyet" to "\"Niyet ettim Allah rızası için kılamadığım ilk (veya son) sabah namazının farzını kaza etmeye\" gibi belirlenerek niyet edilir.",
                "Kılınışı" to "Kaza namazları vaktinde kılınan farzlar gibi kılınır. Günlük kaza: sabah 2, öğle 4, ikindi 4, akşam 3, yatsı 4 ve vitir 3 rekât, toplam 20 rekât.",
                "Sıra" to "Altı vakitten az kazası olan (sahib-i tertip) kişi önce kazasını, sonra vaktin namazını kılar.",
                "Takip" to "Takip sekmesindeki Kaza borcu bölümünden borcunu ekleyip her kıldığında düşebilirsin.",
            ),
        ),
        FikihSection(
            "Yolculukta namaz", "🧳",
            "Yaklaşık 90 km ve daha uzak bir yere, orada 15 günden az kalmak niyetiyle giden kişi yolcu (misafir) sayılır.",
            listOf(
                "Kısaltma" to "Dört rekâtlı farzlar (öğle, ikindi, yatsı) iki rekât kılınır. Sabah ve akşam farzları ile vitir değişmez.",
                "Sünnetler" to "Yolculukta vakit darsa sünnetler terk edilebilir, imkân varsa kılınır.",
                "Mukim imam" to "Yolcu, mukim bir imama uyarsa namazı tam (dört rekât) kılar.",
                "15 gün" to "Gidilen yerde 15 gün veya daha fazla kalmaya niyet edilirse kişi mukim olur ve namazları tam kılar.",
            ),
        ),
        FikihSection(
            "Teravih namazı", "🌙",
            "Ramazan gecelerinde yatsı namazından sonra, vitirden önce kılınan 20 rekâtlık sünnet namazdır. Cemaatle kılınması sünnet-i kifâyedir.",
            listOf(
                "Kılınışı" to "İkişer veya dörder rekât olarak kılınır; her dört rekâttan sonra kısa bir dinlenme (terviha) yapılıp tesbih ve salavat okunur.",
                "Vakti" to "Yatsının farzından sonra başlar, imsak vaktine kadar devam eder.",
                "Vitir" to "Ramazan'da vitir namazı cemaatle kılınabilir.",
            ),
        ),
    )
}
