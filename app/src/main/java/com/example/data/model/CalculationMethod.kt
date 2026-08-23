package com.example.data.model

enum class CalculationMethod(
    val id: Int,
    val title: String,
    val description: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutes: Int? = null,
    val maghribAngle: Double = 0.833
) {
    DIYANET(
        id = 13,
        title = "T.C. Diyanet İşleri Başkanlığı",
        description = "Türkiye ve Avrupa için Diyanet hesaplama kriterleri (İmsak 18°, Yatsı 17°)",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    MWL(
        id = 3,
        title = "Muslim World League (MWL)",
        description = "Avrupa, Uzak Doğu ve Amerika (İmsak 18°, Yatsı 17°)",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    ISNA(
        id = 2,
        title = "ISNA (Islamic Society of North America)",
        description = "Kuzey Amerika (ABD & Kanada) (İmsak 15°, Yatsı 15°)",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    ),
    MAKKAH(
        id = 4,
        title = "Ümmü'l-Kurâ Üniversitesi (Mekke)",
        description = "Suudi Arabistan ve Körfez (İmsak 18.5°, Yatsı Akşamdan 90 dk sonra)",
        fajrAngle = 18.5,
        ishaAngle = 0.0,
        ishaFixedMinutes = 90
    ),
    EGYPT(
        id = 5,
        title = "Mısır Genel Araştırma Kurumu (EGAS)",
        description = "Afrika, Suriye, Lübnan, Malezya (İmsak 19.5°, Yatsı 17.5°)",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    KARACHI(
        id = 1,
        title = "Karaçi İslam İlimleri Üniversitesi",
        description = "Pakistan, Hindistan, Bangladeş, Afganistan (İmsak 18°, Yatsı 18°)",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    TEHRAN(
        id = 7,
        title = "Tahran Üniversitesi Jeofizik Enstitüsü",
        description = "İran ve Şii fıkıh kriterleri (İmsak 17.7°, Yatsı 14°)",
        fajrAngle = 17.7,
        ishaAngle = 14.0,
        maghribAngle = 4.5
    ),
    GULF(
        id = 8,
        title = "Körfez Bölgesi (Dubai & BAE)",
        description = "BAE, Kuveyt, Katar (İmsak 19.5°, Yatsı 90 dk)",
        fajrAngle = 19.5,
        ishaAngle = 0.0,
        ishaFixedMinutes = 90
    )
}

enum class JuristicMethod(val title: String, val description: String, val shadowFactor: Double) {
    STANDARD("Cumhur (Şafii, Maliki, Hanbeli)", "Gölge boyu nesnenin kendi boyu kadar olduğunda ikindi vakti girer", 1.0),
    HANAFI("Hanefi Mezhebi", "Gölge boyu nesnenin kendi boyunun iki katı olduğunda ikindi vakti girer", 2.0)
}

enum class HighLatitudeRule(val title: String) {
    MIDDLE_OF_THE_NIGHT("Gecenin Ortası"),
    ONE_SEVENTH("Gecenin Yedide Biri"),
    ANGLE_BASED("Açı Esaslı Hesaplama")
}
