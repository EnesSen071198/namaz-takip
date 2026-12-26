package app.namaztakip.content

/** Oruç, zekât, hac ve umre, sahabeler ve İslam tarihi. Kaynak: Diyanet İşleri Başkanlığı İlmihali ve DİA. */
object Oruc {
    val sections = listOf(
        FikihSection("Orucun farzları ve niyet", "🌙",
            "Ramazan orucu, akıllı ve ergenlik çağına girmiş her Müslümana farzdır. İmsak vaktinden güneş batıncaya kadar yemek, içmek ve cinsel ilişkiden uzak durmaktır.",
            listOf(
                "Niyet" to "Kalben niyet etmek yeterlidir. Ramazan orucuna akşamdan ertesi gün öğle vaktinden önceye (dahve-i kübrâ) kadar niyet edilebilir.",
                "Sahur" to "Sahura kalkmak sünnettir; geciktirmek müstehaptır. Peygamberimiz \"Sahur yapın, sahurda bereket vardır\" buyurmuştur.",
                "İftar" to "Güneş batınca orucu hemen açmak sünnettir. Hurma veya su ile açmak güzeldir.",
            )),
        FikihSection("Orucu bozan durumlar", "⛔",
            "Bazı durumlar orucu bozar ve yalnız kaza gerektirir; bazıları ise kaza ile birlikte kefaret de gerektirir.",
            listOf(
                "Kaza ve kefaret" to "Ramazan orucunu bilerek ve özürsüz olarak yiyip içerek veya cinsel ilişkiyle bozmak. Kefaret, aralıksız 60 gün oruç tutmaktır.",
                "Yalnız kaza" to "Ağız dolusu kasten kusmak, abdest alırken boğaza su kaçması, yenmeyecek bir şeyi yutmak, imsak geçtikten sonra vakit var sanarak yemek.",
                "Unutarak yemek" to "Oruçlu olduğunu unutarak yiyip içmek orucu bozmaz; hatırlayınca hemen bırakılır.",
                "Bozmayanlar" to "Diş fırçalamak (yutmadan), göze damla, kan vermek, iğne (besleyici olmayan), banyo yapmak, misvak kullanmak orucu bozmaz.",
            )),
        FikihSection("Oruç tutamayanlar", "🩺",
            "İslam kolaylık dinidir. Bazı durumlarda oruç ertelenebilir veya yerine fidye verilebilir.",
            listOf(
                "Hasta ve yolcu" to "Oruç tutmayabilir, sonra kaza eder.",
                "Hamile ve emziren" to "Kendisine veya çocuğuna zarar gelmesinden korkarsa tutmaz, sonra kaza eder.",
                "Yaşlı ve kronik hasta" to "İyileşme ümidi yoksa her gün için bir fidye (bir fakiri doyuracak miktar) verir.",
                "Hayız ve lohusalık" to "Bu dönemde oruç tutulmaz, tutulamayan günler sonra kaza edilir.",
            )),
        FikihSection("Nafile oruçlar", "✨",
            "Farz oruç dışında, sevabı çok olan ve Peygamberimizin tuttuğu oruçlar.",
            listOf(
                "Pazartesi ve perşembe" to "Peygamberimiz bu günlerde amellerin Allah'a arz edildiğini söyleyerek oruç tutardı.",
                "Eyyâm-ı bîz" to "Her kamerî ayın 13, 14 ve 15. günleri.",
                "Şevval'in altı günü" to "Ramazan'dan sonra Şevval'de tutulan altı gün oruç, bütün yılı oruçlu geçirmiş gibi sevap kazandırır.",
                "Arefe ve Aşure" to "Arefe günü (hacı olmayanlar için) ve Muharrem'in 9-10 veya 10-11. günleri.",
                "Mekruh oruçlar" to "Bayram günleri oruç tutmak haramdır. Yalnız cuma veya yalnız cumartesi günü oruç tutmak mekruhtur.",
            )),
    )
}

object Zekat {
    val sections = listOf(
        FikihSection("Zekât kimlere farzdır", "💰",
            "Zekât, belirli bir zenginlik ölçüsüne (nisap) sahip Müslümanın, malının belli bir kısmını ihtiyaç sahiplerine vermesidir. İslam'ın beş şartından biridir.",
            listOf(
                "Nisap" to "Temel ihtiyaçlar ve borçlar dışında 80,18 gram altın veya bunun değerinde para, ticaret malı vb. varlık.",
                "Bir yıl" to "Nisap miktarı mal üzerinden bir kamerî yıl geçmiş olmalıdır.",
                "Oran" to "Para, altın ve ticaret mallarında kırkta bir (%2,5).",
            )),
        FikihSection("Zekât kimlere verilir", "🤝",
            "Tevbe sûresi 60. ayette zekâtın verileceği sekiz sınıf sayılır.",
            listOf(
                "Fakirler ve yoksullar" to "Nisap miktarı malı olmayanlar ve hiçbir şeyi olmayanlar.",
                "Borçlular" to "Borcunu ödeyemeyecek durumda olanlar.",
                "Yolda kalmış" to "Memleketinde malı olsa da yolda parasız kalanlar.",
                "Allah yolunda" to "İlim, hayır ve Allah rızası için çalışanlar.",
                "Verilmeyenler" to "Anne baba, dedeler, çocuklar, torunlar ve eşe zekât verilmez. Diğer akrabalara verilebilir, hatta önceliklidir.",
            )),
        FikihSection("Fitre (fıtır sadakası)", "🌾",
            "Ramazan Bayramı'na yetişen ve ihtiyaçlarından fazla nisap miktarı malı olan her Müslümanın kendisi ve bakmakla yükümlü olduğu küçük çocukları için verdiği sadakadır.",
            listOf(
                "Miktar" to "Diyanet her yıl bir kişinin bir günlük gıda ihtiyacı üzerinden asgari miktarı ilan eder.",
                "Zamanı" to "Ramazan içinde verilebilir; en geç bayram namazından önce verilmesi faziletlidir.",
            )),
    )
}

object HacUmre {
    val sections = listOf(
        FikihSection("Hac nedir", "🕋",
            "Hac, gücü yeten her Müslümana ömründe bir kez farz olan, belirli günlerde Kâbe'yi ve Arafat, Müzdelife, Mina gibi kutsal mekânları ziyaret ibadetidir.",
            listOf(
                "Farzları" to "İhrama girmek, Arafat'ta vakfe yapmak ve ziyaret tavafı.",
                "Vacipleri" to "Sa'y, Müzdelife vakfesi, şeytan taşlama, saç tıraşı (tıraş veya kısaltma), veda tavafı.",
                "Zamanı" to "Zilhicce ayının 8-13. günleri arasında yapılır.",
            )),
        FikihSection("Haccın yapılışı", "🗺️",
            "Hacc-ı temettu yapan biri için günlerin özeti:",
            listOf(
                "İhram" to "Mikat sınırında gusül alınır, ihram giyilir, iki rekât namaz kılınıp niyet edilir ve telbiye getirilir: \"Lebbeyk Allâhümme lebbeyk...\"",
                "Tavaf ve sa'y" to "Kâbe yedi kez tavaf edilir, Safâ ile Merve arasında yedi şavt sa'y yapılır.",
                "Arafat (9 Zilhicce)" to "Arefe günü öğleden sonra Arafat'ta dua ve ibadetle vakfe yapılır. Haccın en önemli rüknüdür.",
                "Müzdelife ve Mina" to "Gece Müzdelife'ye geçilir, bayram günü Mina'da Akabe cemresi taşlanır, kurban kesilir, tıraş olunur.",
                "Ziyaret tavafı" to "Bayram günlerinde Kâbe'ye dönülüp ziyaret tavafı yapılır.",
                "Veda tavafı" to "Mekke'den ayrılırken son tavaf yapılır.",
            )),
        FikihSection("Umre", "🌙",
            "Umre, yılın her zamanında yapılabilen, ihram, tavaf, sa'y ve tıraştan oluşan bir ibadettir. Hanefîlere göre sünnettir.",
            listOf(
                "İhram" to "Mikatta ihrama girilir, umreye niyet edilir, telbiye getirilir.",
                "Tavaf" to "Kâbe yedi kez tavaf edilir, ardından iki rekât tavaf namazı kılınır.",
                "Sa'y" to "Safâ ile Merve arasında yedi şavt sa'y yapılır.",
                "Tıraş" to "Saç tıraş edilir veya kısaltılır; böylece ihramdan çıkılır.",
            )),
        FikihSection("Kurban", "🐑",
            "Kurban Bayramı'nda, zekât nisabı kadar malı olan, akıllı, ergen ve mukim Müslümanların kesmesi vacip olan ibadettir.",
            listOf(
                "Hayvanlar" to "Koyun ve keçi bir kişi; sığır ve deve yedi kişiye kadar ortak kesilebilir.",
                "Yaş" to "Koyun ve keçi 1, sığır 2, deve 5 yaşını doldurmuş olmalıdır (6 aylık iri koyun da olur).",
                "Zamanı" to "Bayram namazından sonra başlar, bayramın üçüncü günü güneş batana kadar sürer.",
                "Eti" to "Üçe bölünüp biri ihtiyaç sahiplerine, biri akrabalara verilip biri eve ayrılması müstehaptır.",
            )),
    )
}

object Sahabeler {
    val sections = listOf(
        FikihSection("Hz. Ebû Bekir", "🤍",
            "İlk Müslüman olan hür erkek, ilk halife (632-634). Peygamberimizin hicret yolculuğundaki arkadaşıdır; \"Sıddîk\" lakabıyla bilinir.",
            listOf("Öne çıkanlar" to "Miraç haberini hiç tereddüt etmeden tasdik etti. Kur'an'ın bir mushafta toplanmasını sağladı.", "Ahlakı" to "Malını İslam yolunda harcadı, köleleri satın alıp azat etti.")),
        FikihSection("Hz. Ömer", "⚖️",
            "İkinci halife (634-644). Adaletiyle meşhurdur; \"Fârûk\" (hakkı batıldan ayıran) lakabıyla anılır.",
            listOf("Öne çıkanlar" to "Hicrî takvimi başlattı, divan teşkilatını kurdu, Kudüs'ün fethini gerçekleştirdi.", "Ahlakı" to "Geceleri halkın arasında dolaşıp ihtiyaç sahiplerini bizzat gözetirdi.")),
        FikihSection("Hz. Osman", "📖",
            "Üçüncü halife (644-656). Peygamberimizin iki kızıyla evlendiği için \"Zinnûreyn\" (iki nur sahibi) denir.",
            listOf("Öne çıkanlar" to "Kur'an'ı çoğaltarak İslam beldelerine gönderdi.", "Ahlakı" to "Cömertliği ve hayâsıyla tanınır; Rûme kuyusunu satın alıp Müslümanlara vakfetti.")),
        FikihSection("Hz. Ali", "🗡️",
            "Dördüncü halife (656-661). Peygamberimizin amcasının oğlu ve damadıdır. İlk Müslüman olan çocuktur.",
            listOf("Öne çıkanlar" to "Hicret gecesi Peygamberimizin yatağında yattı. Hayber'in fethinde sancağı taşıdı.", "Ahlakı" to "İlmi, cesareti ve hitabetiyle tanınır; \"ilim şehrinin kapısı\" diye anılır.")),
        FikihSection("Hz. Hatice", "🌹",
            "Peygamberimizin ilk eşi ve ilk Müslüman. İlk vahiy geldiğinde onu teselli eden ve destekleyen kişidir.",
            listOf("Öne çıkanlar" to "Servetini İslam'ın yayılması için harcadı. Peygamberimiz onu her zaman vefayla andı.")),
        FikihSection("Hz. Âişe", "📚",
            "Peygamberimizin eşi. Hadis ve fıkıh ilminde en çok bilgi sahibi sahabelerdendir.",
            listOf("Öne çıkanlar" to "2000'den fazla hadis rivayet etti; sahabeler fıkhi meselelerde ona danışırdı.")),
        FikihSection("Hz. Fâtıma", "🌸",
            "Peygamberimizin kızı, Hz. Ali'nin eşi, Hz. Hasan ve Hz. Hüseyin'in annesi.",
            listOf("Öne çıkanlar" to "Peygamberimiz \"Fâtıma benden bir parçadır\" buyurmuştur. Sade hayatı ve sabrıyla örnektir.")),
        FikihSection("Hz. Bilâl-i Habeşî", "📢",
            "İlk müezzin. Köleyken Müslüman oldu, ağır işkencelere rağmen \"Ehad, Ehad\" (Allah birdir) demekten vazgeçmedi.",
            listOf("Öne çıkanlar" to "Hz. Ebû Bekir onu satın alıp azat etti. Medine'de ilk ezanı o okudu.")),
        FikihSection("Hz. Hamza", "🦁",
            "Peygamberimizin amcası, \"Seyyidü'ş-şühedâ\" (şehitlerin efendisi). Uhud'da şehit oldu.",
            listOf("Öne çıkanlar" to "Cesaretiyle \"Allah'ın aslanı\" diye anıldı. Müslüman olması Mekke'deki Müslümanlara büyük güç verdi.")),
        FikihSection("Hz. Halid bin Velid", "🛡️",
            "\"Seyfullah\" (Allah'ın kılıcı) lakaplı büyük komutan.",
            listOf("Öne çıkanlar" to "Mûte savaşında orduyu kurtardı; Yermük'te büyük zafer kazandı.")),
        FikihSection("Ebû Hureyre", "🐈",
            "En çok hadis rivayet eden sahabedir (5000'den fazla).",
            listOf("Öne çıkanlar" to "Ashâb-ı Suffe'dendi; Peygamberimizin yanından ayrılmayarak sözlerini ezberledi.")),
        FikihSection("Hz. Mus'ab bin Umeyr", "🌟",
            "İlk İslam öğretmeni olarak Medine'ye gönderildi. Onun tebliğiyle Medine'de pek çok kişi Müslüman oldu.",
            listOf("Öne çıkanlar" to "Uhud'da sancaktardı ve şehit oldu.")),
    )
}

object Tarih {
    val sections = listOf(
        FikihSection("Peygamberimizin hayatı", "🕰️",
            "Hz. Muhammed'in (s.a.v.) hayatından önemli tarihler.",
            listOf(
                "571 · Doğum" to "Mekke'de dünyaya geldi (Fil Yılı).",
                "595 · Evlilik" to "Hz. Hatice ile evlendi.",
                "610 · İlk vahiy" to "Hira Mağarası'nda Alak sûresinin ilk ayetleri indi.",
                "613 · Açık davet" to "İslam'a açıkça davet başladı.",
                "615 · Habeşistan hicreti" to "Müslümanların bir kısmı Habeşistan'a göç etti.",
                "619 · Hüzün yılı" to "Hz. Hatice ve amcası Ebû Tâlib vefat etti.",
                "621 · İsrâ ve Miraç" to "Beş vakit namaz farz kılındı.",
                "622 · Hicret" to "Medine'ye hicret; Hicrî takvimin başlangıcı.",
                "624 · Bedir" to "Bedir Savaşı kazanıldı. Aynı yıl Ramazan orucu ve zekât farz kılındı.",
                "625 · Uhud" to "Uhud Savaşı; Hz. Hamza şehit oldu.",
                "627 · Hendek" to "Medine'nin etrafına hendek kazıldı.",
                "628 · Hudeybiye" to "Hudeybiye Antlaşması imzalandı.",
                "630 · Mekke'nin fethi" to "Mekke kan dökülmeden fethedildi, Kâbe putlardan temizlendi.",
                "632 · Veda Haccı ve vefat" to "Veda Hutbesi okundu; Peygamberimiz Medine'de vefat etti.",
            )),
        FikihSection("Dört Halife dönemi", "📜",
            "632-661 yılları arası Hulefâ-yi Râşidîn dönemi.",
            listOf(
                "632-634 · Hz. Ebû Bekir" to "Kur'an bir mushafta toplandı.",
                "634-644 · Hz. Ömer" to "Kudüs, Suriye, Irak, İran ve Mısır'ın büyük kısmı İslam topraklarına katıldı.",
                "644-656 · Hz. Osman" to "Kur'an çoğaltılarak merkezlere gönderildi.",
                "656-661 · Hz. Ali" to "İç karışıklıklarla geçen dönem.",
            )),
        FikihSection("Türklerin Müslümanlığı", "🌍",
            "Türklerin İslam'la tanışması ve İslam dünyasındaki yeri.",
            listOf(
                "751 · Talas" to "Talas Savaşı'ndan sonra Türkler arasında İslam yayılmaya başladı.",
                "920 · İdil Bulgarları" to "İdil Bulgarları İslam'ı kabul etti.",
                "932 · Karahanlılar" to "Satuk Buğra Han Müslüman oldu; ilk Müslüman Türk devleti.",
                "1071 · Malazgirt" to "Selçuklular Anadolu'nun kapılarını açtı.",
                "1453 · İstanbul'un fethi" to "Fatih Sultan Mehmed İstanbul'u fethetti.",
                "1517 · Hilafet" to "Yavuz Sultan Selim ile hilafet Osmanlı'ya geçti.",
            )),
    )
}

object Kabe {
    val sections = listOf(
        FikihSection("Kâbe nedir", "🕋",
            "Kâbe, Mekke'de Mescid-i Harâm'ın ortasında bulunan, yeryüzünde Allah'a ibadet için kurulan ilk mabettir (Âl-i İmrân 96). Müslümanların kıblesidir; dünyanın her yerinde namaz ona yönelerek kılınır.",
            listOf(
                "Adı" to "\"Kâbe\" küp biçiminde, dört köşeli yapı demektir. Kur'an'da \"Beytullah\" (Allah'ın evi), \"el-Beytü'l-Harâm\" ve \"el-Beytü'l-Atîk\" (eski ev) diye de anılır.",
                "Ölçüleri" to "Yüksekliği yaklaşık 15 metre, kenarları yaklaşık 12 ve 10 metredir. Taştan yapılmıştır.",
                "Kıble oluşu" to "Hicretten yaklaşık 16-17 ay sonra Bakara 144. ayetle kıble Kudüs'teki Mescid-i Aksâ'dan Kâbe'ye çevrildi.",
            )),
        FikihSection("Kâbe'nin tarihi", "📜",
            "Kâbe'nin temelleri çok eskiye dayanır ve tarih boyunca birkaç kez yeniden inşa edilmiştir.",
            listOf(
                "Hz. İbrâhim ve Hz. İsmâil" to "Kur'an, Hz. İbrâhim ile oğlu Hz. İsmâil'in Kâbe'nin temellerini yükselttiğini bildirir (Bakara 127).",
                "Kureyş'in inşası" to "Peygamberimiz 35 yaşındayken Kureyş Kâbe'yi yeniden yaptı. Hacerülesved'i yerine koyma anlaşmazlığını Peygamberimiz, taşı bir örtüye koyup kabile reislerine birlikte taşıtarak çözdü.",
                "Mekke'nin fethi (630)" to "Peygamberimiz Kâbe'deki 360 putu kırdırdı ve Kâbe'yi yeniden tevhidin merkezi yaptı.",
                "Osmanlı dönemi" to "1630'daki selde zarar gören Kâbe, Sultan IV. Murad döneminde yeniden inşa edildi. Bugünkü yapı büyük ölçüde bu dönemden kalmadır.",
            )),
        FikihSection("Kâbe'nin bölümleri", "🧭",
            "Kâbe'nin ve çevresinin her bölümünün ayrı bir adı ve önemi vardır.",
            listOf(
                "Hacerülesved" to "Kâbe'nin doğu köşesindeki siyah taş. Tavaf buradan başlar ve burada biter. Selamlanır veya mümkünse öpülür.",
                "Rüknü Yemânî" to "Yemen tarafındaki köşe. Tavafta mümkünse elle dokunulur.",
                "Mültezem" to "Hacerülesved ile Kâbe kapısı arasındaki duvar. Duaların kabul edildiği yerlerdendir.",
                "Hatîm (Hicr-i İsmâil)" to "Kâbe'nin kuzeyindeki yarım daire şeklindeki alçak duvarla çevrili bölüm. Aslında Kâbe'ye dahildir; tavaf onun dışından yapılır.",
                "Altın oluk (Mîzâb)" to "Kâbe'nin damındaki yağmur suyunu Hatîm'e akıtan oluk.",
                "Makâm-ı İbrâhim" to "Hz. İbrâhim'in Kâbe'yi inşa ederken üzerine çıktığı taş. Tavaftan sonraki iki rekât namazın mümkünse arkasında kılınması sünnettir.",
                "Kiswe (Örtü)" to "Kâbe'yi örten, üzerinde ayetler altın sırmayla işlenmiş siyah örtü. Her yıl hac mevsiminde yenilenir.",
            )),
        FikihSection("Mescid-i Harâm ve Zemzem", "💧",
            "Kâbe'yi çevreleyen Mescid-i Harâm, dünyanın en büyük camisidir. Peygamberimiz burada kılınan bir namazın başka mescitlerde kılınan yüz bin namazdan daha faziletli olduğunu bildirmiştir.",
            listOf(
                "Zemzem" to "Hz. Hâcer ile bebek Hz. İsmâil susuz kaldığında Allah'ın lütfuyla çıkan sudur. Bugün de akmaya devam eder; ayakta, kıbleye dönerek ve dua ederek içilmesi müstehaptır.",
                "Safâ ve Merve" to "Hz. Hâcer'in su ararken yedi kez gidip geldiği iki tepe. Hac ve umrede sa'y burada yapılır; bugün mescidin içindedir.",
                "Üç mescit" to "Peygamberimiz yalnızca üç mescide ibadet niyetiyle yolculuk yapılabileceğini bildirmiştir: Mescid-i Harâm, Mescid-i Nebevî ve Mescid-i Aksâ.",
            )),
    )
}
