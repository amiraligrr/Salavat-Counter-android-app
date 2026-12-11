package ir.amiraligrr.salavatcounter.data.local.seed

import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity

/**
 * The built-in dhikr library. These are content records, not UI strings: they are stored once
 * in Room so every screen (and the widget) reads from one source of truth.
 */
object DefaultDhikrs {
    const val SALAWAT_ID = "salawat"

    val all: List<DhikrEntity> = listOf(
        DhikrEntity(
            id = SALAWAT_ID,
            arabicName = "صلوات",
            persianName = "صلوات",
            englishName = "Salawat",
            descriptionFa = "درود و صلوات بر پیامبر اسلام و خاندان پاک او.",
            descriptionEn = "Blessings upon the Prophet Muhammad and his family.",
            defaultTarget = 100,
            sortOrder = 0,
        ),
        DhikrEntity(
            id = "subhanallah",
            arabicName = "سُبْحَانَ الله",
            persianName = "سبحان‌الله",
            englishName = "Subhan Allah",
            descriptionFa = "پاک و منزه دانستن خداوند.",
            descriptionEn = "Glory and praise to God.",
            defaultTarget = 33,
            sortOrder = 1,
        ),
        DhikrEntity(
            id = "alhamdulillah",
            arabicName = "الْحَمْدُ لِلَّه",
            persianName = "الحمدلله",
            englishName = "Alhamdulillah",
            descriptionFa = "سپاس و ستایش برای پروردگار.",
            descriptionEn = "All praise belongs to God.",
            defaultTarget = 33,
            sortOrder = 2,
        ),
        DhikrEntity(
            id = "allahuakbar",
            arabicName = "اللهُ أَكْبَر",
            persianName = "الله اکبر",
            englishName = "Allahu Akbar",
            descriptionFa = "بزرگ‌تر دانستن خداوند از هر چیز.",
            descriptionEn = "God is greater than all.",
            defaultTarget = 33,
            sortOrder = 3,
        ),
        DhikrEntity(
            id = "astaghfirullah",
            arabicName = "أَسْتَغْفِرُ الله",
            persianName = "استغفرالله",
            englishName = "Astaghfirullah",
            descriptionFa = "طلب بخشایش از خداوند.",
            descriptionEn = "Seeking forgiveness from God.",
            defaultTarget = 33,
            sortOrder = 4,
        ),
        DhikrEntity(
            id = "lailahaillallah",
            arabicName = "لَا إِلَٰهَ إِلَّا الله",
            persianName = "لا اله الا الله",
            englishName = "La ilaha illa Allah",
            descriptionFa = "یگانگی خداوند.",
            descriptionEn = "There is no deity but God.",
            defaultTarget = 33,
            sortOrder = 5,
        ),
    )
}
