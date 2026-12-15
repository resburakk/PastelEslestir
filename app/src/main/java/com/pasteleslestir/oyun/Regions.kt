package com.pasteleslestir.oyun

/** Bir bölge: 15 seviyelik bir harita. symbols boşsa bölge henüz hazırlanıyor ("Yakında"). */
class Region(
    val id: String,
    val name: String,
    val part: Int,              // 1 = Türkiye Turu, 2 = Türk Dünyası Turu
    val info: String,           // bölge açılınca gösterilen bilgi kartı
    val symbols: List<String>,  // bölgeye özel desenler
    val color: Int
) {
    val ready: Boolean get() = symbols.isNotEmpty()
}

object Regions {
    const val LEVELS_PER_REGION = 15

    /** Büyük bölümlerde bölge desenlerine eklenen genel desenler. */
    val common = listOf("kalp", "yaprak", "damla", "cicek", "elmas", "bulut", "gunes", "nota", "yildiz", "cilek")

    val all = listOf(
        Region(
            "istanbul", "İstanbul", 1,
            "İki kıtayı birbirine bağlayan şehir. Vapurla karşıya geçerken simit atılan martılar, " +
                "ince belli bardakta demli çay ve sokak kedileri İstanbul'un vazgeçilmezleridir.",
            listOf("cay", "simit", "marti", "vapur", "galata", "kizkulesi", "kedi", "lale"),
            0xFFF7A8B8.toInt()
        ),
        Region("kapadokya", "Kapadokya", 1,
            "Volkanik tüflerin binlerce yılda aşınmasıyla oluşan peri bacaları ve gün doğumunda gökyüzünü dolduran sıcak hava balonları.",
            listOf("balon", "peribacasi", "testi", "at", "uzum", "kayaev"), 0xFFF9C79A.toInt()),
        Region("ege", "Ege", 1,
            "Zeytin ağaçları, incir bahçeleri ve antik kentleriyle Ege, binlerce yıllık bir medeniyetin kıyısıdır.",
            listOf("zeytin", "efes", "incir", "yelkenli", "denizyildizi", "ahtapot"), 0xFFA7CDF2.toInt()),
        Region("akdeniz", "Akdeniz", 1,
            "Portakal bahçeleri, deniz kaplumbağalarının yuva yaptığı kumsallar ve bembeyaz travertenler.",
            listOf("portakal", "kaplumbaga", "pamukkale", "palmiye", "karpuz", "kabuk"), 0xFFF6E19C.toInt()),
        Region("karadeniz", "Karadeniz", 1,
            "Yeşilin her tonu, çay bahçeleri, fındık, hamsi ve yaylalarda yankılanan kemençe sesi.",
            listOf("findik", "cayyapragi", "hamsi", "yaylaevi", "kemence", "misir"), 0xFFA8E0C2.toInt()),
        Region("icanadolu", "İç Anadolu", 1,
            "Uçsuz bucaksız buğday tarlaları, kilim motifleri ve baharda açan laleler.",
            listOf("kilim", "keci", "bugday", "aycicegi", "ankarakale", "ayva"), 0xFFF4A79D.toInt()),
        Region("dogu", "Doğu", 1,
            "Ağrı Dağı'nın karlı zirvesi, Van kedisinin iki renkli gözleri ve Nemrut'un dev taş başları.",
            listOf("nemrut", "vankedisi", "agri", "ibrik", "kayisi", "kartal"), 0xFFC9B6EC.toInt()),
        Region("gelenekler", "Gelenekler", 1,
            "Nazar boncuğu, köpüklü Türk kahvesi, lokum, baklava, çini desenleri ve tavla.",
            listOf("nazar", "kahve", "cezve", "lokum", "baklava", "cini", "zar"), 0xFFE07A9A.toInt()),
        Region("azerbaycan", "Azerbaycan", 2,
            "Nar bahçeleri, Bakü'nün Kız Kalesi, tarın tınısı ve armudu bardakta içilen çay.",
            listOf("nar", "bakukale", "tar", "armudu", "azhali"), 0xFFF7A8B8.toInt()),
        Region("kazakistan", "Kazakistan", 2,
            "Bozkırın sonsuzluğu, kartalla avcılık geleneği, dombra ve elmanın anavatanı Almatı.",
            listOf("kiyizuy", "dombra", "elma", "bayterek", "kartal"), 0xFFA7CDF2.toInt()),
        Region("ozbekistan", "Özbekistan", 2,
            "İpek Yolu'nun kalbi: mavi çinili kubbeler, ikat kumaşları ve büyük kazanlarda pişen pilav.",
            listOf("kubbe", "pilav", "ikat", "kavun", "tabak"), 0xFF7FC8E8.toInt()),
        Region("kirgizistan", "Kırgızistan", 2,
            "Ak kalpak, komuz, boz üyün tündüğü ve dağların arasındaki Issık Göl.",
            listOf("kalpak", "komuz", "tunduk", "issikgol", "shyrdak"), 0xFFA8E0C2.toInt()),
        Region("turkmenistan", "Türkmenistan", 2,
            "Altın renkli Ahal-Teke atları, el dokuması halıların göl motifleri ve Karakum çölü.",
            listOf("ahalteke", "halgol", "deve", "karakum", "telpek"), 0xFFF9C79A.toInt())
    )

    val count get() = all.size
    val totalLevels get() = all.size * LEVELS_PER_REGION

    fun regionOf(level: Int) = all[level / LEVELS_PER_REGION]

    /** Seviyede kullanılacak desenler: önce bölgeye özel olanlar, gerekirse genel desenler. */
    fun symbolsFor(level: Int, pairs: Int): List<String> {
        val r = regionOf(level)
        val k = level % LEVELS_PER_REGION
        // Erken seviyelerde az çeşit (kolay), sonra çeşit artar.
        val want = (4 + k).coerceAtMost(pairs).coerceAtLeast(2)
        val list = ArrayList<String>()
        list.addAll(r.symbols.take(want))
        var i = (level * 3) % common.size
        while (list.size < want) {
            val s = common[i % common.size]
            if (s !in list) list.add(s)
            i++
            if (i > level * 3 + common.size * 2) break
        }
        return list
    }
}
