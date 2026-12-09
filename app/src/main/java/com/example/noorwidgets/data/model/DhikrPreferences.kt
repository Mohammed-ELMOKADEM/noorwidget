package com.example.noorwidgets.data.model

enum class DhikrCategory(val displayName: String) {
    TASBIH("Tasbih"),
    SALAWAT("Salawat"),
    ISTIGHFAR("Istighfar"),
    HAWQALA("Hawqala"),
    CUSTOM("Custom")
}

enum class QuietHoursMode(val displayName: String) {
    ISHA_TO_FAJR("Isha to Fajr"),
    CUSTOM_WINDOW("Custom Window")
}

enum class DhikrAlertStyle(val displayName: String) {
    SILENT("Silent"),
    VIBRATE("Vibrate"),
    GENTLE_CHIME("Gentle Chime"),
    VOICE_CLIP("Voice Clip")
}

data class DhikrPhrase(
    val category: DhikrCategory,
    val arabic: String,
    val transliteration: String,
    val meaning: String = ""
)

data class DhikrPreferences(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 30,
    val enabledCategories: Set<DhikrCategory> = setOf(
        DhikrCategory.TASBIH,
        DhikrCategory.SALAWAT,
        DhikrCategory.ISTIGHFAR,
        DhikrCategory.HAWQALA
    ),
    val customPhrases: List<DhikrPhrase> = emptyList(),
    val fridaySalawatBoost: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietMode: QuietHoursMode = QuietHoursMode.ISHA_TO_FAJR,
    val customQuietStartMinutes: Int = 22 * 60 + 30,
    val customQuietEndMinutes: Int = 6 * 60 + 30,
    val alertStyle: DhikrAlertStyle = DhikrAlertStyle.GENTLE_CHIME,
    val showOnLargeWidgets: Boolean = true,
    val dailyCount: Int = 0,
    val lastCountResetEpochDay: Long = 0L,
    val activePhraseText: String? = null
)

object DhikrPhraseBank {
    val BUILT_IN = listOf(
        DhikrPhrase(
            category = DhikrCategory.TASBIH,
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllah wa bihamdihi, SubhanAllah al-Adhim",
            meaning = "Glory be to Allah and praise Him; Glory be to Allah the Almighty"
        ),
        DhikrPhrase(
            category = DhikrCategory.TASBIH,
            arabic = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ",
            transliteration = "SubhanAllah, Alhamdulillah, La ilaha illAllah, Allahu Akbar",
            meaning = "Glory to Allah, Praise to Allah, None worthy of worship but Allah, Allah is Greatest"
        ),
        DhikrPhrase(
            category = DhikrCategory.SALAWAT,
            arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            transliteration = "Allahumma salli wa sallim 'ala Nabiyyina Muhammad",
            meaning = "O Allah, send peace and blessings upon our Prophet Muhammad"
        ),
        DhikrPhrase(
            category = DhikrCategory.SALAWAT,
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ",
            transliteration = "Allahumma salli 'ala Muhammad wa 'ala ali Muhammad",
            meaning = "O Allah, send blessings upon Muhammad and the family of Muhammad"
        ),
        DhikrPhrase(
            category = DhikrCategory.ISTIGHFAR,
            arabic = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullah wa atubu ilayh",
            meaning = "I seek forgiveness from Allah and repent to Him"
        ),
        DhikrPhrase(
            category = DhikrCategory.HAWQALA,
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            meaning = "There is no power nor strength except through Allah"
        )
    )
}
