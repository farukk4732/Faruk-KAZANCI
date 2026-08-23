package com.example.data.model

data class DhikrItem(
    val id: Long = 0,
    val arabicText: String,
    val turkishTitle: String,
    val meaning: String,
    val virtue: String = "",
    val count: Int = 0,
    val target: Int = 33,
    val lap: Int = 0,
    val isPreset: Boolean = true
) {
    val progress: Float get() = if (target > 0) (count % target).toFloat() / target.toFloat() else 0f

    companion object {
        val PRESETS = listOf(
            DhikrItem(1, "سُبْحَانَ اللَّهِ", "Sübhanallah", "Allah her türlü eksiklikten münezzehtir", "Günde 100 defa söyleyenin günahları deniz köpüğü kadar da olsa bağışlanır.", 0, 33),
            DhikrItem(2, "الْحَمْدُ لِلَّهِ", "Elhamdülillah", "Hamd ve övgü yalnız Allah'adır", "Mizanı dolduran en faziletli zikirlerdendir.", 0, 33),
            DhikrItem(3, "اللَّهُ أَكْبَرُ", "Allahu Ekber", "Allah en büyüktür", "Yeri ve göğü dolduran yüce tekbir.", 0, 33),
            DhikrItem(4, "لَا إِلٰهَ إِلَّا اللَّهُ", "Lâ ilâhe illallâh", "Allah'tan başka ilah yoktur", "Zikrin en faziletlisi Lâ ilâhe illallâh'tır.", 0, 100),
            DhikrItem(5, "أَسْتَغْفِرُ اللَّهَ", "Estağfirullah el-Azîm", "Yüce Allah'tan bağışlanma dilerim", "Sıkıntılardan kurtuluş ve rızık genişliği vesilesidir.", 0, 100),
            DhikrItem(6, "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ", "Salavat-ı Şerife", "Allah'ım Efendimiz Muhammed'e salat ve selam eyle", "Peygamber Efendimiz'in (s.a.v) şefaatine nail olma vesilesi.", 0, 100),
            DhikrItem(7, "يَا لَطِيفُ", "Yâ Latîf", "Lütuf ve ihsanı bol olan", "Gönül ferahlığı ve murat için okunur.", 0, 129),
            DhikrItem(8, "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Hasbünallahu ve ni'mel vekîl", "Allah bize yeter, O ne güzel vekildir", "Zor zamanlarda sığınılacak en güçlü kale.", 0, 100),
            DhikrItem(9, "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "Lâ havle velâ kuvvete illâ billâh", "Güç ve kuvvet ancak yüce Allah'ındır", "Cennet hazinelerinden bir hazinedir.", 0, 100)
        )
    }
}
