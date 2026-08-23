package com.example.data.model

data class City(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double = 3.0,
    val isGps: Boolean = false
) {
    val displayName: String get() = if (isGps) "📍 $name (GPS)" else "$name, $country"

    companion object {
        val DEFAULT_CITY = City("İstanbul", "Türkiye", 41.0082, 28.9784, 3.0)

        val PRESET_CITIES = listOf(
            // Türkiye
            City("İstanbul", "Türkiye", 41.0082, 28.9784, 3.0),
            City("Ankara", "Türkiye", 39.9334, 32.8597, 3.0),
            City("İzmir", "Türkiye", 38.4237, 27.1428, 3.0),
            City("Bursa", "Türkiye", 40.1885, 29.0610, 3.0),
            City("Antalya", "Türkiye", 36.8969, 30.7133, 3.0),
            City("Adana", "Türkiye", 37.0000, 35.3213, 3.0),
            City("Konya", "Türkiye", 37.8746, 32.4932, 3.0),
            City("Gaziantep", "Türkiye", 37.0662, 37.3833, 3.0),
            City("Şanlıurfa", "Türkiye", 37.1674, 38.7955, 3.0),
            City("Diyarbakır", "Türkiye", 37.9144, 40.2306, 3.0),
            City("Samsun", "Türkiye", 41.2867, 36.3300, 3.0),
            City("Trabzon", "Türkiye", 41.0027, 39.7168, 3.0),
            City("Erzurum", "Türkiye", 39.9055, 41.2658, 3.0),
            City("Kayseri", "Türkiye", 38.7312, 35.4787, 3.0),
            City("Eskişehir", "Türkiye", 39.7767, 30.5206, 3.0),
            City("Malatya", "Türkiye", 38.3552, 38.3095, 3.0),
            City("Van", "Türkiye", 38.4891, 43.4089, 3.0),
            City("Kahramanmaraş", "Türkiye", 37.5858, 36.9371, 3.0),
            City("Sakarya", "Türkiye", 40.7569, 30.3783, 3.0),
            City("Kocaeli", "Türkiye", 40.8533, 29.8815, 3.0),
            City("Mersin", "Türkiye", 36.8121, 34.6415, 3.0),
            City("Hatay", "Türkiye", 36.2023, 36.1613, 3.0),
            City("Denizli", "Türkiye", 37.7765, 29.0864, 3.0),
            City("Sivas", "Türkiye", 39.7477, 37.0179, 3.0),
            City("Manisa", "Türkiye", 38.6191, 27.4289, 3.0),
            City("Balıkesir", "Türkiye", 39.6484, 27.8826, 3.0),
            City("Çanakkale", "Türkiye", 40.1553, 26.4142, 3.0),
            City("Edirne", "Türkiye", 41.6771, 26.5557, 3.0),
            City("Kütahya", "Türkiye", 39.4167, 29.9833, 3.0),
            City("Rize", "Türkiye", 41.0201, 40.5234, 3.0),
            City("Mardin", "Türkiye", 37.3212, 40.7245, 3.0),

            // Kutsal & Önemli İslam Şehirleri
            City("Mekke-i Mükerreme", "Suudi Arabistan", 21.4225, 39.8262, 3.0),
            City("Medine-i Münevvere", "Suudi Arabistan", 24.4672, 39.6111, 3.0),
            City("Kudüs-ü Şerif", "Filistin", 31.7683, 35.2137, 2.0),
            City("Kahire", "Mısır", 30.0444, 31.2357, 2.0),
            City("Şam", "Suriye", 33.5138, 36.2765, 3.0),
            City("Bağdat", "Irak", 33.3152, 44.3661, 3.0),
            City("Taşkent", "Özbekistan", 41.2995, 69.2401, 5.0),
            City("Semerkand", "Özbekistan", 39.6270, 66.9749, 5.0),
            City("Buhara", "Özbekistan", 39.7747, 64.4286, 5.0),
            City("Bakü", "Azerbaycan", 40.4093, 49.8671, 4.0),
            City("Saraybosna", "Bosna-Hersek", 43.8563, 18.4131, 1.0),
            City("Üsküp", "Kuzey Makedonya", 41.9981, 21.4254, 1.0),
            City("Lefkoşa", "KKTC", 35.1856, 33.3823, 3.0),

            // Dünya Metropolleri
            City("Berlin", "Almanya", 52.5200, 13.4050, 1.0),
            City("Köln", "Almanya", 50.9375, 6.9603, 1.0),
            City("Frankfurt", "Almanya", 50.1109, 8.6821, 1.0),
            City("Londra", "Birleşik Krallık", 51.5074, -0.1278, 0.0),
            City("Paris", "Fransa", 48.8566, 2.3522, 1.0),
            City("Amsterdam", "Hollanda", 52.3676, 4.9041, 1.0),
            City("Viyana", "Avusturya", 48.2082, 16.3738, 1.0),
            City("New York", "ABD", 40.7128, -74.0060, -5.0),
            City("Chicago", "ABD", 41.8781, -87.6298, -6.0),
            City("Toronto", "Kanada", 43.6532, -79.3832, -5.0),
            City("Tokyo", "Japonya", 35.6762, 139.6503, 9.0),
            City("Sydney", "Avustralya", -33.8688, 151.2093, 10.0),
            City("Cakarta", "Endonezya", -6.2088, 106.8456, 7.0),
            City("Kuala Lumpur", "Malezya", 3.1390, 101.6869, 8.0),
            City("Dubai", "BAE", 25.2048, 55.2708, 4.0),
            City("Doha", "Katar", 25.2854, 51.5310, 3.0)
        )
    }
}
