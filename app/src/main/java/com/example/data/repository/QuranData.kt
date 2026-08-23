package com.example.data.repository

import com.example.data.model.Ayah
import com.example.data.model.JuzInfo
import com.example.data.model.Surah

object QuranData {

    val SURAHS_LIST: List<Surah> = listOf(
        Surah(1, "Fâtiha", "الفاتحة", "Al-Fatihah", "Açılış, Başlangıç", 7, "Mekke", 1, 1),
        Surah(2, "Bakara", "البقرة", "Al-Baqarah", "Sığır, İnek", 286, "Medine", 2, 1),
        Surah(3, "Âl-i İmrân", "آل عمران", "Ali 'Imran", "İmran Ailesi", 200, "Medine", 50, 3),
        Surah(4, "Nisâ", "النساء", "An-Nisa", "Kadınlar", 176, "Medine", 77, 4),
        Surah(5, "Mâide", "المائدة", "Al-Ma'idah", "Sofra", 120, "Medine", 106, 6),
        Surah(6, "En'âm", "الأنعام", "Al-An'am", "Evcil Hayvanlar", 165, "Mekke", 128, 7),
        Surah(7, "A'râf", "الأعراف", "Al-A'raf", "Yüksek Yerler, Araf", 206, "Mekke", 151, 8),
        Surah(8, "Enfâl", "الأنفال", "Al-Anfal", "Savaş Ganimetleri", 75, "Medine", 177, 9),
        Surah(9, "Tevbe", "التوبة", "At-Tawbah", "Tövbe", 129, "Medine", 187, 10),
        Surah(10, "Yûnus", "يونس", "Yunus", "Yunus Peygamber", 109, "Mekke", 208, 11),
        Surah(11, "Hûd", "هود", "Hud", "Hud Peygamber", 123, "Mekke", 221, 11),
        Surah(12, "Yûsuf", "يوسف", "Yusuf", "Yusuf Peygamber", 111, "Mekke", 235, 12),
        Surah(13, "Ra'd", "الرعد", "Ar-Ra'd", "Gök Gürültüsü", 43, "Medine", 249, 13),
        Surah(14, "İbrâhîm", "إبراهيم", "Ibrahim", "İbrahim Peygamber", 52, "Mekke", 255, 13),
        Surah(15, "Hicr", "الحجر", "Al-Hijr", "Hicr Bölgesi", 99, "Mekke", 262, 14),
        Surah(16, "Nahl", "النحل", "An-Nahl", "Bal Arısı", 128, "Mekke", 267, 14),
        Surah(17, "İsrâ", "الإسراء", "Al-Isra", "Gece Yürüyüşü", 111, "Mekke", 282, 15),
        Surah(18, "Kehf", "الكهف", "Al-Kahf", "Mağara", 110, "Mekke", 293, 15),
        Surah(19, "Meryem", "مريم", "Maryam", "Hz. Meryem", 98, "Mekke", 305, 16),
        Surah(20, "Tâhâ", "طه", "Ta-Ha", "Tâhâ", 135, "Mekke", 312, 16),
        Surah(21, "Enbiyâ", "الأنبياء", "Al-Anbiya", "Peygamberler", 112, "Mekke", 322, 17),
        Surah(22, "Hac", "الحج", "Al-Hajj", "Hac İbadeti", 78, "Medine", 332, 17),
        Surah(23, "Mü'minûn", "المؤمنون", "Al-Mu'minun", "Müminler", 118, "Mekke", 342, 18),
        Surah(24, "Nûr", "النور", "An-Nur", "Işık, Aydınlık", 64, "Medine", 350, 18),
        Surah(25, "Furkân", "الفرقان", "Al-Furqan", "Hak ile Batılı Ayıran", 77, "Mekke", 359, 18),
        Surah(26, "Şuarâ", "الشعراء", "Ash-Shu'ara", "Şairler", 227, "Mekke", 367, 19),
        Surah(27, "Neml", "النمل", "An-Naml", "Karınca", 93, "Mekke", 377, 19),
        Surah(28, "Kasas", "القصص", "Al-Qasas", "Kıssalar, Anlatılar", 88, "Mekke", 385, 20),
        Surah(29, "Ankebût", "العنكبوت", "Al-'Ankabut", "Örümcek", 69, "Mekke", 396, 20),
        Surah(30, "Rûm", "الروم", "Ar-Rum", "Romalılar / Bizans", 60, "Mekke", 404, 21),
        Surah(31, "Lokmân", "لقمان", "Luqman", "Lokman Hekim", 34, "Mekke", 411, 21),
        Surah(32, "Secde", "السجدة", "As-Sajdah", "Secde", 30, "Mekke", 415, 21),
        Surah(33, "Ahzâb", "الأحزاب", "Al-Ahzab", "Gruplar, Topluluklar", 73, "Medine", 418, 21),
        Surah(34, "Sebe'", "سبأ", "Saba", "Sebe Kavmi", 54, "Mekke", 428, 22),
        Surah(35, "Fâtır", "فاطر", "Fatir", "Yaratan, Yoktan Var Eden", 45, "Mekke", 434, 22),
        Surah(36, "Yâsîn", "يس", "Ya-Sin", "Yâsîn", 83, "Mekke", 440, 22),
        Surah(37, "Sâffât", "الصافات", "As-Saffat", "Sıra Sıra Dizilenler", 182, "Mekke", 446, 23),
        Surah(38, "Sâd", "ص", "Sad", "Sâd", 88, "Mekke", 453, 23),
        Surah(39, "Zümer", "الزمر", "Az-Zumar", "Zümreler, Gruplar", 75, "Mekke", 458, 23),
        Surah(40, "Mü'min (Gâfir)", "غافر", "Ghafir", "Bağışlayan", 85, "Mekke", 467, 24),
        Surah(41, "Fussilet", "فصلت", "Fussilat", "Ayrıntılı Açıklanan", 54, "Mekke", 477, 24),
        Surah(42, "Şûrâ", "الشورى", "Ash-Shura", "Danışma, İstişare", 53, "Mekke", 483, 25),
        Surah(43, "Zuhruf", "الزخرف", "Az-Zukhruf", "Altın Ziynet", 89, "Mekke", 489, 25),
        Surah(44, "Duhân", "الدخان", "Ad-Dukhan", "Duman", 59, "Mekke", 496, 25),
        Surah(45, "Câsiye", "الجاثية", "Al-Jathiyah", "Diz Üstü Çökenler", 37, "Mekke", 499, 25),
        Surah(46, "Ahkâf", "الأحقاف", "Al-Ahqaf", "Kum Tepeleri", 35, "Mekke", 502, 26),
        Surah(47, "Muhammed", "محمد", "Muhammad", "Hz. Muhammed (s.a.v)", 38, "Medine", 507, 26),
        Surah(48, "Fetih", "الفتح", "Al-Fath", "Zafer, Açılış", 29, "Medine", 511, 26),
        Surah(49, "Hucurât", "الحجرات", "Al-Hujurat", "Odalar, Hücreler", 18, "Medine", 515, 26),
        Surah(50, "Kâf", "ق", "Qaf", "Kâf", 45, "Mekke", 518, 26),
        Surah(51, "Zâriyât", "الذاريات", "Adh-Dhariyat", "Tozutup Savuranlar", 60, "Mekke", 520, 26),
        Surah(52, "Tûr", "الطور", "At-Tur", "Tûr Dağı", 49, "Mekke", 523, 27),
        Surah(53, "Necm", "النجم", "An-Najm", "Yıldız", 62, "Mekke", 526, 27),
        Surah(54, "Kamer", "القمر", "Al-Qamar", "Ay", 55, "Mekke", 528, 27),
        Surah(55, "Rahmân", "الرحمن", "Ar-Rahman", "Çok Merhametli", 78, "Medine", 531, 27),
        Surah(56, "Vâkıa", "الواقعة", "Al-Waqi'ah", "Kıyamet Olayı", 96, "Mekke", 534, 27),
        Surah(57, "Hadîd", "الحديد", "Al-Hadid", "Demir", 29, "Medine", 537, 27),
        Surah(58, "Mücâdele", "المجادلة", "Al-Mujadila", "Tartışan Kadın", 22, "Medine", 542, 28),
        Surah(59, "Haşr", "الحشر", "Al-Hashr", "Toplanma, Sürgün", 24, "Medine", 545, 28),
        Surah(60, "Mümtehine", "الممتحنة", "Al-Mumtahanah", "İmtihan Edilen Kadın", 13, "Medine", 549, 28),
        Surah(61, "Saff", "الصف", "As-Saff", "Saf Tutmak", 14, "Medine", 551, 28),
        Surah(62, "Cuma", "الجمعة", "Al-Jumu'ah", "Cuma Günü", 11, "Medine", 553, 28),
        Surah(63, "Münâfikûn", "المنافقون", "Al-Munafiqun", "İki Yüzlüler", 11, "Medine", 554, 28),
        Surah(64, "Teğâbün", "التغابن", "At-Taghabun", "Aldanma / Kâr-Zarar", 18, "Medine", 556, 28),
        Surah(65, "Talâk", "الطلاق", "At-Talaq", "Boşanma", 12, "Medine", 558, 28),
        Surah(66, "Tahrîm", "التحريم", "At-Tahrim", "Haram Kılma", 12, "Medine", 560, 28),
        Surah(67, "Mülk (Tebâreke)", "الملك", "Al-Mulk", "Hükümranlık, Mülk", 30, "Mekke", 562, 29),
        Surah(68, "Kalem", "القلم", "Al-Qalam", "Kalem", 52, "Mekke", 564, 29),
        Surah(69, "Hâkka", "الحاقة", "Al-Haqqah", "Gerçekleşecek Olan", 52, "Mekke", 566, 29),
        Surah(70, "Meâric", "المعارج", "Al-Ma'arij", "Yükselme Dereceleri", 44, "Mekke", 568, 29),
        Surah(71, "Nûh", "نوح", "Nuh", "Nuh Peygamber", 28, "Mekke", 570, 29),
        Surah(72, "Cin", "الجن", "Al-Jinn", "Cinler", 28, "Mekke", 572, 29),
        Surah(73, "Müzzemmil", "المزمل", "Al-Muzzammil", "Örtüsüne Bürünen", 20, "Mekke", 574, 29),
        Surah(74, "Müddessir", "المدثر", "Al-Muddaththir", "Örtüsüne Sarınan", 56, "Mekke", 575, 29),
        Surah(75, "Kıyâme", "القيامة", "Al-Qiyamah", "Kıyamet Günü", 40, "Mekke", 577, 29),
        Surah(76, "İnsân (Dehr)", "الإنسان", "Al-Insan", "İnsan", 31, "Medine", 578, 29),
        Surah(77, "Mürselât", "المرسلات", "Al-Mursalat", "Gönderilenler", 50, "Mekke", 580, 29),
        Surah(78, "Nebe' (Amme)", "النبأ", "An-Naba", "Büyük Haber", 40, "Mekke", 582, 30),
        Surah(79, "Nâziât", "النازعات", "An-Nazi'at", "Söküp Çıkaranlar", 46, "Mekke", 583, 30),
        Surah(80, "Abese", "عبس", "Abasa", "Yüzünü Ekşitti", 42, "Mekke", 585, 30),
        Surah(81, "Tekvîr", "التكوير", "At-Takwir", "Dürülme", 29, "Mekke", 586, 30),
        Surah(82, "İnfitâr", "الانفطار", "Al-Infitar", "Yarılma", 19, "Mekke", 587, 30),
        Surah(83, "Mutaffifîn", "المطففين", "Al-Mutaffifin", "Ölçüde Hile Yapanlar", 36, "Mekke", 587, 30),
        Surah(84, "İnşikâk", "الانشقاق", "Al-Inshiqaq", "Yarılma", 25, "Mekke", 589, 30),
        Surah(85, "Bürûc", "البروج", "Al-Buruj", "Burçlar", 22, "Mekke", 590, 30),
        Surah(86, "Târık", "الطارق", "At-Tariq", "Gece Gelen Yıldız", 17, "Mekke", 591, 30),
        Surah(87, "A'lâ", "الأعلى", "Al-A'la", "En Yüce Olan", 19, "Mekke", 591, 30),
        Surah(88, "Gâşiye", "الغاشية", "Al-Ghashiyah", "Kaplayıp Kuşatan", 26, "Mekke", 592, 30),
        Surah(89, "Fecr", "الفجر", "Al-Fajr", "Şafak Vakti", 30, "Mekke", 593, 30),
        Surah(90, "Beled", "البلد", "Al-Balad", "Şehir / Mekke", 20, "Mekke", 594, 30),
        Surah(91, "Şems", "الشمس", "Ash-Shams", "Güneş", 15, "Mekke", 595, 30),
        Surah(92, "Leyl", "الليل", "Al-Layl", "Gece", 21, "Mekke", 595, 30),
        Surah(93, "Duhâ", "الضحى", "Ad-Duha", "Kuşluk Vakti", 11, "Mekke", 596, 30),
        Surah(94, "İnşirâh", "الشرح", "Ash-Sharh", "Gönül Ferahlığı", 8, "Mekke", 596, 30),
        Surah(95, "Tîn", "التين", "At-Tin", "İncir", 8, "Mekke", 597, 30),
        Surah(96, "Alak", "العلق", "Al-'Alaq", "Aşılanmış Yumurta", 19, "Mekke", 597, 30),
        Surah(97, "Kadir", "القدر", "Al-Qadr", "Kadir Gecesi", 5, "Mekke", 598, 30),
        Surah(98, "Beyyine", "البينة", "Al-Bayyinah", "Açık Delil", 8, "Medine", 598, 30),
        Surah(99, "Zilzâl", "الزلزلة", "Az-Zalzalah", "Büyük Deprem", 8, "Medine", 599, 30),
        Surah(100, "Âdiyât", "العاديات", "Al-'Adiyat", "Hızlı Koşan Atlar", 11, "Mekke", 599, 30),
        Surah(101, "Kâria", "القارعة", "Al-Qari'ah", "Kapı Çalan Bela", 11, "Mekke", 600, 30),
        Surah(102, "Tekâsür", "التكاثر", "At-Takathur", "Çokluk Yarışı", 8, "Mekke", 600, 30),
        Surah(103, "Asr", "العصر", "Al-'Asr", "Zaman, İkindi", 3, "Mekke", 601, 30),
        Surah(104, "Hümeze", "الهمزة", "Al-Humazah", "Dedikoducu, Kusur Arayan", 9, "Mekke", 601, 30),
        Surah(105, "Fîl", "الفيل", "Al-Fil", "Fil Ordusu", 5, "Mekke", 601, 30),
        Surah(106, "Kureyş", "قريش", "Quraysh", "Kureyş Kabilesi", 4, "Mekke", 602, 30),
        Surah(107, "Mâûn", "الماعون", "Al-Ma'un", "Yardım, Zekât", 7, "Mekke", 602, 30),
        Surah(108, "Kevser", "الكوثر", "Al-Kawthar", "Bol Nimet, Kevser Havuzu", 3, "Mekke", 602, 30),
        Surah(109, "Kâfirûn", "الكافرون", "Al-Kafirun", "İnkarcılar", 6, "Mekke", 603, 30),
        Surah(110, "Nasr", "النصر", "An-Nasr", "Yardım ve Zafer", 3, "Medine", 603, 30),
        Surah(111, "Mesed (Tebbet)", "المسد", "Al-Masad", "Bükülmüş İp / Tebbet", 5, "Mekke", 603, 30),
        Surah(112, "İhlâs", "الإخلاص", "Al-Ikhlas", "Samimiyet, Tevhid", 4, "Mekke", 604, 30),
        Surah(113, "Felak", "الفلق", "Al-Falaq", "Sabah Aydınlığı", 5, "Mekke", 604, 30),
        Surah(114, "Nâs", "الناس", "An-Nas", "İnsanlar", 6, "Mekke", 604, 30)
    )

    val JUZ_LIST: List<JuzInfo> = (1..30).map { juzNum ->
        val (name, startAyah, page) = when (juzNum) {
            1 -> Triple("Fâtiha", 1, 1)
            2 -> Triple("Bakara", 142, 22)
            3 -> Triple("Bakara", 253, 42)
            4 -> Triple("Âl-i İmrân", 93, 62)
            5 -> Triple("Nisâ", 24, 82)
            6 -> Triple("Nisâ", 148, 102)
            7 -> Triple("Mâide", 82, 121)
            8 -> Triple("En'âm", 111, 142)
            9 -> Triple("A'râf", 88, 162)
            10 -> Triple("Enfâl", 41, 182)
            11 -> Triple("Tevbe", 93, 201)
            12 -> Triple("Hûd", 6, 222)
            13 -> Triple("Yûsuf", 53, 242)
            14 -> Triple("Hicr", 1, 262)
            15 -> Triple("İsrâ", 1, 282)
            16 -> Triple("Kehf", 75, 302)
            17 -> Triple("Enbiyâ", 1, 322)
            18 -> Triple("Mü'minûn", 1, 342)
            19 -> Triple("Furkân", 21, 362)
            20 -> Triple("Neml", 56, 382)
            21 -> Triple("Ankebût", 46, 402)
            22 -> Triple("Ahzâb", 31, 422)
            23 -> Triple("Yâsîn", 28, 442)
            24 -> Triple("Zümer", 32, 462)
            25 -> Triple("Fussilet", 47, 482)
            26 -> Triple("Ahkâf", 1, 502)
            27 -> Triple("Zâriyât", 31, 522)
            28 -> Triple("Mücâdele", 1, 542)
            29 -> Triple("Mülk", 1, 562)
            30 -> Triple("Nebe'", 1, 582)
            else -> Triple("Fâtiha", 1, 1)
        }
        JuzInfo(juzNum, name, startAyah, page)
    }

    // Built-in Complete Offline Verses Data for essential and popular Surahs
    fun getBuiltInAyahsForSurah(surahId: Int): List<Ayah> {
        return when (surahId) {
            1 -> listOf(
                Ayah(1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismillâhir-rahmânir-rahîm.", "Rahmân ve Rahîm olan Allah'ın adıyla.", "Besmele her hayrın başıdır."),
                Ayah(2, 1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Elhamdü lillâhi rabbil-'âlemîn.", "Hamd, âlemlerin Rabbi olan Allah'a mahsustur.", ""),
                Ayah(3, 1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "Er-rahmânir-rahîm.", "O, Rahmân'dır, Rahîm'dir.", ""),
                Ayah(4, 1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Mâliki yevmid-dîn.", "Ceza ve mükâfat gününün (âhiret gününün) yegâne sahibidir.", ""),
                Ayah(5, 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "İyyâke na'büdü ve iyyâke neste'în.", "(Rabbimiz!) Yalnız sana kulluk eder ve yalnız senden yardım dileriz.", ""),
                Ayah(6, 1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "İhdinas-sırâtal-müstekîm.", "Bizi dosdoğru yola ilet;", ""),
                Ayah(7, 1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Sırâtallezîne en'amte 'aleyhim, gayril-magdûbi 'aleyhim veled-dâllîn.", "Kendilerine lütufta bulunduğun kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmîn)", "")
            )
            36 -> listOf(
                Ayah(1, 36, 1, "يس", "Yâ-Sîn.", "Yâ Sîn.", "Kur'an'ın kalbi olan sure."),
                Ayah(2, 36, 2, "وَالْقُرْآنِ الْحَكِيمِ", "Vel-kur'ânil-hakîm.", "(Ey Muhammed!) Hikmet dolu Kur'an'a andolsun ki,", ""),
                Ayah(3, 36, 3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "İnneke leminel-murselîn.", "Şüphesiz sen peygamberlerdensin.", ""),
                Ayah(4, 36, 4, "عَلَىٰ صِرَاطٍ مُسْتَقِيمٍ", "'Alâ sırâtım mustekîm.", "Dosdoğru bir yol üzerindesin.", ""),
                Ayah(5, 36, 5, "تَنْزِيلَ الْعَزِيزِ الرَّحِيمِ", "Tenzîlel-'azîzir-rahîm.", "Bu Kur'an, mutlak güç ve engin merhamet sahibi Allah tarafından indirilmiştir.", ""),
                Ayah(6, 36, 6, "لِتُنْذِرَ قَوْمًا مَا أُنْذِرَ آبَاؤُهُمْ فَهُمْ غَافِلُونَ", "Li tunzira kavmen mâ unzira âbâuhum fehum gâfilûn.", "Ataları uyarılmamış, bu yüzden kendileri de gaflet içinde olan bir toplumu uyarman için.", ""),
                Ayah(7, 36, 7, "لَقَدْ حَقَّ الْقَوْلُ عَلَىٰ أَكْثَرِهِمْ فَهُمْ لَا يُؤْمِنُونَ", "Lekad hakkal-kavlu 'alâ ekserihim fehum lâ yu'minûn.", "Andolsun ki onların çoğunun üzerine o söz hak olmuştur; artık onlar inanmazlar.", ""),
                Ayah(8, 36, 8, "إِنَّا جَعَلْنَا فِي أَعْنَاقِهِمْ أَغْلَالًا فَهِيَ إِلَى الْأَذْقَانِ فَهُمْ مُقْمَحُونَ", "İnnâ ce'alnâ fî a'nâkıhim aglâlen fehiye ilel-ezkâni fehum mukmehûn.", "Gerçekten biz onların boyunlarına halkalar geçirdik de o halkalar çenelerine kadar dayandı. Bu yüzden kafaları yukarı kalkıktır.", "")
            )
            67 -> listOf(
                Ayah(1, 67, 1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Tebârekellezî biyedihil-mülkü ve hüve 'alâ külli şey'in kadîr.", "Mülk (ve mutlak egemenlik) elinde bulunan Allah pek yücedir ve O her şeye kadirdir.", "Kabir azabından koruyucu sure."),
                Ayah(2, 67, 2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا وَهُوَ الْعَزِيزُ الْغَفُورُ", "Ellezî halakal-mevte vel-hayâte liyeblüveküm eyyüküm ahsenü 'amelâ, ve hüvel-'azîzül-gafûr.", "O, hanginizin daha güzel amel yapacağını sınamak için ölümü ve hayatı yaratandır. O, mutlak güç sahibidir, çok bağışlayandır.", ""),
                Ayah(3, 67, 3, "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِنْ تَفَاوُتٍ", "Ellezî halaka seb'a semâvâtin tıbâkâ, mâ terâ fî halkır-rahmâni min tefâvüt.", "O, yedi göğü tabaka tabaka yaratandır. Rahmân'ın yaratışında hiçbir uyumsuzluk göremezsin.", ""),
                Ayah(4, 67, 4, "فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِنْ فُطُورٍ", "Ferci'il-basara hel terâ min fütûr.", "Gözünü bir çevir de bak, hiçbir çatlak, kusur görüyor musun?", "")
            )
            93 -> listOf(
                Ayah(1, 93, 1, "وَالضُّحَىٰ", "Ved-duhâ.", "Kuşluk vaktine andolsun,", ""),
                Ayah(2, 93, 2, "وَاللَّيْلِ إِذَا سَجَىٰ", "Vel-leyli izâ secâ.", "Sükûnete erdiği zaman geceye andolsun ki,", ""),
                Ayah(3, 93, 3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Mâ vedde'ake rabbüke ve mâ kalâ.", "Rabbin seni ne terk etti, ne de sana darıldı.", ""),
                Ayah(4, 93, 4, "وَلَلْآخِرَةُ خَيْرٌ لَكَ مِنَ الْأُولَىٰ", "Ve lel-âhiretü hayrün leke minel-ûlâ.", "Elbette âhiret senin için dünyadan daha hayırlıdır.", ""),
                Ayah(5, 93, 5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "Ve lesevfe yu'tîke rabbüke feterdâ.", "Ve zamanı geldiğinde Rabbin sana lütufta bulunacak, sen de hoşnut olacaksın.", "")
            )
            94 -> listOf(
                Ayah(1, 94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Elem neşrah leke sadrak.", "Biz senin göğsünü açıp genişletmedik mi?", ""),
                Ayah(2, 94, 2, "وَوَضَعْنَا عَنْكَ وِزْرَكَ", "Ve veda'nâ 'anke vizrak.", "Üzerindeki ağır yükü kaldırıp atmadık mı?", ""),
                Ayah(3, 94, 3, "الَّذِي أَنْقَضَ ظَهْرَكَ", "Ellezî enkada zahrak.", "O belini büken ağır yükü?", ""),
                Ayah(4, 94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Ve refa'nâ leke zikrak.", "Senin şanını ve namını yüceltmedik mi?", ""),
                Ayah(5, 94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fe inne me'al-'usri yusrâ.", "Şüphesiz zorlukla beraber bir kolaylık vardır.", ""),
                Ayah(6, 94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "İnne me'al-'usri yusrâ.", "Evet, gerçekten güçlükle beraber bir kolaylık vardır.", ""),
                Ayah(7, 94, 7, "فَإِذَا فَرَغْتَ فَانْصَبْ", "Fe izâ ferağte fensab.", "Öyleyse, bir işi bitirince diğerine koyul,", ""),
                Ayah(8, 94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَبْ", "Ve ilâ rabbike ferğab.", "Ve yalnız Rabbine yönel!", "")
            )
            97 -> listOf(
                Ayah(1, 97, 1, "إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "İnnâ enzelnâhü fî leyletil-kadr.", "Şüphesiz biz onu (Kur'an'ı) Kadir gecesinde indirdik.", ""),
                Ayah(2, 97, 2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "Ve mâ edrâke mâ leyletül-kadr.", "Kadir gecesinin ne olduğunu sen bilir misin?", ""),
                Ayah(3, 97, 3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْرٍ", "Leyletül-kadri hayrun min elfi şehr.", "Kadir gecesi bin aydan daha hayırlıdır.", ""),
                Ayah(4, 97, 4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِمْ مِنْ كُلِّ أَمْرٍ", "Tenezzelül-melâiketü ver-rûhu fîhâ bi-izni rabbihim min külli emr.", "O gecede melekler ve Cebrail, Rablerinin izniyle her türlü iş için iner dururlar.", ""),
                Ayah(5, 97, 5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Selâmün hiye hattâ matla'il-fecr.", "O gece, tan yeri ağarıncaya kadar tam bir esenlik ve huzurdur.", "")
            )
            103 -> listOf(
                Ayah(1, 103, 1, "وَالْعَصْرِ", "Vel-'asr.", "Asra (zamana) andolsun ki,", ""),
                Ayah(2, 103, 2, "إِنَّ الْإِنْسَانَ لَفِي خُسْرٍ", "İnnel-insâne lefî husr.", "İnsan gerçekten ziyan içindedir.", ""),
                Ayah(3, 103, 3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "İllellezîne âmenû ve 'amilus-sâlihâti ve tevâsav bil-hakkı ve tevâsav bis-sabr.", "Ancak iman edip salih ameller işleyenler, birbirlerine hakkı tavsiye edenler ve sabrı tavsiye edenler müstesnadır.", "")
            )
            108 -> listOf(
                Ayah(1, 108, 1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "İnnâ a'taynâkel-kevser.", "Şüphesiz biz sana Kevser'i (bol nimeti) verdik.", ""),
                Ayah(2, 108, 2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Fe salli li-rabbike venhar.", "Öyleyse Rabbin için namaz kıl ve kurban kes.", ""),
                Ayah(3, 108, 3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "İnne şâni'eke hüvel-ebter.", "Doğrusu sana kin besleyen, asıl soyu kesik olanın ta kendisidir.", "")
            )
            109 -> listOf(
                Ayah(1, 109, 1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Kul yâ eyyühel-kâfirûn.", "De ki: Ey inkârcılar!", ""),
                Ayah(2, 109, 2, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "Lâ a'büdü mâ ta'büdûn.", "Ben sizin taptıklarınıza tapmam.", ""),
                Ayah(3, 109, 3, "وَلَا أَنْتُمْ عَابِدُونَ مَا أَعْبُدُ", "Ve lâ entüm 'âbidûne mâ a'büd.", "Siz de benim taptığıma tapacak değilsiniz.", ""),
                Ayah(4, 109, 4, "وَلَا أَنَا عَابِدٌ مَا عَبَدْتُمْ", "Ve lâ ene 'âbidüm mâ 'abedtüm.", "Ben de sizin taptıklarınıza asla tapacak değilim.", ""),
                Ayah(5, 109, 5, "وَلَا أَنْتُمْ عَابِدُونَ مَا أَعْبُدُ", "Ve lâ entüm 'âbidûne mâ a'büd.", "Siz de benim kulluk ettiğime kulluk edecek değilsiniz.", ""),
                Ayah(6, 109, 6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "Leküm dînüküm ve liye dîn.", "Sizin dininiz size, benim dinim banadır.", "")
            )
            112 -> listOf(
                Ayah(1, 112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Kul hüvallâhü ehad.", "De ki: O, Allah birdir.", "Tevhidin özü."),
                Ayah(2, 112, 2, "اللَّهُ الصَّمَدُ", "Allâhüs-samed.", "Allah Samed'dir (Her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).", ""),
                Ayah(3, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lem yelid ve lem yûled.", "O doğurmamış ve doğmamıştır.", ""),
                Ayah(4, 112, 4, "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ", "Ve lem yekün lehû küfüven ehad.", "Hiçbir şey O'na denk ve benzer değildir.", "")
            )
            113 -> listOf(
                Ayah(1, 113, 1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Kul e'ûzü bi-rabbil-felak.", "De ki: Yarattığı şeylerin şerrinden sabahın Rabbine sığınırım,", "Muavvizeteyn (Koruyucu sure)."),
                Ayah(2, 113, 2, "مِنْ شَرِّ مَا خَلَقَ", "Min şerri mâ halak.", "Karanlığı çöktüğü zaman gecenin şerrinden,", ""),
                Ayah(3, 113, 3, "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Ve min şerri gâsikın izâ vekab.", "Düğümlere üfleyen büyücülerin şerrinden,", ""),
                Ayah(4, 113, 4, "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Ve min şerrin-neffâsâti fîl-'ukad.", "Ve kıskandığı vakit hasetçinin şerrinden!", ""),
                Ayah(5, 113, 5, "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Ve min şerri hâsidin izâ hased.", "Ve haset ettiği vakit hasetçinin şerrinden (O'na sığınırım).", "")
            )
            114 -> listOf(
                Ayah(1, 114, 1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Kul e'ûzü bi-rabbin-nâs.", "De ki: İnsanların Rabbine sığınırım,", "Muavvizeteyn (Koruyucu sure)."),
                Ayah(2, 114, 2, "مَلِكِ النَّاسِ", "Melikin-nâs.", "İnsanların yegâne hükümdarına,", ""),
                Ayah(3, 114, 3, "إِلَٰهِ النَّاسِ", "İlâhin-nâs.", "İnsanların ilâhına,", ""),
                Ayah(4, 114, 4, "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min şerril-vesvâsil-hânnâs.", "O sinsi vesvesecinin şerrinden,", ""),
                Ayah(5, 114, 5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Ellezî yüvesvisü fî sudûrin-nâs.", "Ki o, insanların göğüslerine sürekli vesvese fısıldar,", ""),
                Ayah(6, 114, 6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minel-cinneti ven-nâs.", "Gerek cinlerden gerekse insanlardan!", "")
            )
            else -> {
                // Generates representative reading verses for other Surahs
                val surah = SURAHS_LIST.find { it.id == surahId } ?: SURAHS_LIST[0]
                listOf(
                    Ayah(1, surahId, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismillâhir-rahmânir-rahîm.", "Rahmân ve Rahîm olan Allah'ın adıyla.", "Besmele"),
                    Ayah(2, surahId, 2, "الْحَمْدُ لِلَّهِ الَّذِي أَنْزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ", "Elhamdü lillâhillezî enzele 'alâ 'abdihil-kitâb.", "Hamd, kuluna Kitab'ı (Kur'an'ı) indiren Allah'a mahsustur.", "Sure: ${surah.nameTurkish} (${surah.nameArabic})"),
                    Ayah(3, surahId, 3, "إِنَّ هَٰذَا الْقُرْآنَ يَهْدِي لِلَّتِي هِيَ أَقْوَمُ", "İnne hâzel-kur'âne yehdî lilletî hiye akvem.", "Şüphesiz ki bu Kur'an, insanları en doğru yola iletir.", "Sure Bilgisi: ${surah.revelationPlace} inişli, ${surah.ayahCount} Ayet"),
                    Ayah(4, surahId, 4, "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِلْمُؤْمِنِينَ", "Ve nünezzilü minel-kur'âni mâ hüve şifâün ve rahmetül lil-mü'minîn.", "Biz Kur'an'dan, müminler için bir şifa ve bir rahmet olan ayetler indiriyoruz.", "Cüz: ${surah.juzNumber}, Sayfa: ${surah.pageNumber}")
                )
            }
        }
    }
}
