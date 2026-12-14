// file: Content.kt — kurikulum fondasi QuranAnak v0.1
// Teks ayat memakai tulisan mushaf standar. Makna ayat disederhanakan untuk anak
// dan dirujuk dari terjemahan Kemenag RI; WAJIB diverifikasi guru/ustaz dan
// proofreading mushaf penuh sebelum rilis publik. Lihat docs/IDE-QURAN-ANAK.md.
package id.niumination.qurananak.data

data class Letter(
    val glyph: String,
    val name: String,
    val latin: String,
    val exampleArabic: String,
    val exampleLatin: String,
    val exampleMeaning: String,
    val emoji: String,
)

data class WordItem(
    val arabic: String,
    val latin: String,
    val meaning: String,
    val fromSurah: String,
)

data class Quiz(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
)

data class Ayah(
    val number: Int,
    val text: String,
    val latin: String,
    val meaningKid: String,
    val chunks: List<String>,
    val visualEmoji: String,
    val amal: String,
    val quiz: Quiz? = null,
) {
    val id: String get() = "surah-$number"
}

data class Surah(
    val number: Int,
    val nameLatin: String,
    val nameArabic: String,
    val nameMeaning: String,
    val ayahs: List<Ayah>,
) {
    val bismillah: String = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
}

val LETTERS: List<Letter> = listOf(
    Letter("ا", "Alif", "a", "أَسَد", "Asad", "Singa", "🦁"),
    Letter("ب", "Ba", "b", "بَطَّة", "Baththah", "Bebek", "🦆"),
    Letter("ت", "Ta", "t", "تَمْر", "Tamr", "Kurma", "🌴"),
    Letter("ث", "Tsa", "ts", "ثَعْلَب", "Tsa'lab", "Rubah", "🦊"),
    Letter("ج", "Jim", "j", "جَمَل", "Jamal", "Unta", "🐪"),
    Letter("ح", "Ha", "h", "حِصَان", "Hishaan", "Kuda", "🐴"),
    Letter("خ", "Kha", "kh", "خُبْز", "Khubz", "Roti", "🍞"),
    Letter("د", "Dal", "d", "دَجَاجَة", "Dajaajah", "Ayam", "🐔"),
    Letter("ذ", "Dzal", "dz", "ذِئْب", "Dzi'b", "Serigala", "🐺"),
    Letter("ر", "Ra", "r", "رِيشَة", "Riisyah", "Bulu", "🪶"),
    Letter("ز", "Zai", "z", "زَرَافَة", "Zaraafah", "Jerapah", "🦒"),
    Letter("س", "Sin", "s", "سَمَاء", "Sama'", "Langit", "🌤️"),
    Letter("ش", "Syin", "sy", "شَمْس", "Syams", "Matahari", "☀️"),
    Letter("ص", "Shad", "sh", "صَقْر", "Shaqr", "Elang", "🦅"),
    Letter("ض", "Dhad", "dh", "ضِفْدَع", "Difda'", "Katak", "🐸"),
    Letter("ط", "Tha", "th", "طَائِر", "Thaa'ir", "Burung", "🐦"),
    Letter("ظ", "Zha", "zh", "ظِلّ", "Zhill", "Bayangan", "🌳"),
    Letter("ع", "Ain", "'ain", "عِنَب", "'Inab", "Anggur", "🍇"),
    Letter("غ", "Ghain", "ghain", "غَيْمَة", "Ghaimah", "Awan", "☁️"),
    Letter("ف", "Fa", "f", "فِيل", "Fiil", "Gajah", "🐘"),
    Letter("ق", "Qaf", "qaf", "قَمَر", "Qamar", "Bulan", "🌙"),
    Letter("ك", "Kaf", "k", "كِتَاب", "Kitaab", "Buku", "📖"),
    Letter("ل", "Lam", "l", "لَيْمُون", "Laimuun", "Lemon", "🍋"),
    Letter("م", "Mim", "m", "مَاء", "Maa'", "Air", "💧"),
    Letter("ن", "Nun", "n", "نَجْم", "Najm", "Bintang", "⭐"),
    Letter("ه", "Ha", "h", "هِلَال", "Hilaal", "Bulan sabit", "🌙"),
    Letter("و", "Wau", "w", "وَرْدَة", "Wardah", "Bunga", "🌸"),
    Letter("ي", "Ya", "y", "يَد", "Yad", "Tangan", "✋"),
)

val WORDS: List<WordItem> = listOf(
    WordItem("اللَّه", "Allaah", "Allah", "Al-Fatihah"),
    WordItem("الرَّحْمَٰنِ", "Ar-Rahmaani", "Maha Pengasih", "Al-Fatihah"),
    WordItem("الرَّحِيمِ", "Ar-Rahiimi", "Maha Penyayang", "Al-Fatihah"),
    WordItem("الْحَمْدُ", "Al-Hamdu", "Segala puji", "Al-Fatihah"),
    WordItem("رَبِّ", "Rabbi", "Tuhan, Pemilik", "Al-Fatihah"),
    WordItem("الْعَالَمِينَ", "Al-'aalamiin", "Seluruh alam", "Al-Fatihah"),
    WordItem("قُلْ", "Qul", "Katakanlah", "Al-Ikhlas"),
    WordItem("هُوَ", "Huwa", "Dia", "Al-Ikhlas"),
    WordItem("أَحَدٌ", "Ahadun", "Maha Esa (Satu)", "Al-Ikhlas"),
    WordItem("الصَّمَدُ", "Ash-Shamad", "Tempat bergantung semua makhluk", "Al-Ikhlas"),
)

val SURAH_ALFATIHAH = Surah(
    number = 1,
    nameLatin = "Al-Fatihah",
    nameArabic = "الفاتحة",
    nameMeaning = "Pembuka",
    ayahs = listOf(
        Ayah(
            number = 1,
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            latin = "Bismillaahir-rahmaanir-rahiim.",
            meaningKid = "Dengan nama Allah, Yang Maha Pengasih lagi Maha Penyayang. Kita mulai belajar dengan menyebut nama Allah.",
            chunks = listOf("بِسْمِ اللَّهِ", "الرَّحْمَٰنِ الرَّحِيمِ"),
            visualEmoji = "📖",
            amal = "Ucapkan bismillah sebelum mulai hal yang baik.",
            quiz = Quiz("Apa yang kita ucapkan sebelum mulai belajar?", listOf("Bismillah", "Terima kasih, Bu", "Selamat pagi"), 0),
        ),
        Ayah(
            number = 2,
            text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            latin = "Al-hamdu lillaahi rabbil-'aalamiin.",
            meaningKid = "Segala puji untuk Allah, Tuhan seluruh alam: bumi, langit, manusia, hewan, dan semuanya ciptaan Allah.",
            chunks = listOf("الْحَمْدُ لِلَّهِ", "رَبِّ الْعَالَمِينَ"),
            visualEmoji = "🌍",
            amal = "Bersyukur kepada Allah atas makanan dan hari yang baik.",
            quiz = Quiz("Siapa Tuhan seluruh alam?", listOf("Allah", "Matahari", "Pohon besar"), 0),
        ),
        Ayah(
            number = 3,
            text = "الرَّحْمَٰنِ الرَّحِيمِ",
            latin = "Ar-rahmaanir-rahiim.",
            meaningKid = "Allah Maha Pengasih dan Maha Penyayang. Kasih sayang Allah sangat besar untuk semua makhluk-Nya.",
            chunks = listOf("الرَّحْمَٰنِ", "الرَّحِيمِ"),
            visualEmoji = "❤️",
            amal = "Sayangi teman dan makhluk ciptaan Allah.",
            quiz = Quiz("Allah itu Maha Pengasih dan Maha...?", listOf("Penyayang", "Cepat", "Besar"), 0),
        ),
        Ayah(
            number = 4,
            text = "مَٰلِكِ يَوْمِ الدِّينِ",
            latin = "Maaliki yaumid-diin.",
            meaningKid = "Allah Pemilik hari pembalasan. Semua perbuatan kita kelak akan diperhitungkan Allah dengan adil.",
            chunks = listOf("مَٰلِكِ", "يَوْمِ الدِّينِ"),
            visualEmoji = "⚖️",
            amal = "Berbuat baik dan jujur setiap hari.",
        ),
        Ayah(
            number = 5,
            text = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            latin = "Iyyaaka na'budu wa iyyaaka nasta'iin.",
            meaningKid = "Hanya kepada Allah kami menyembah, dan hanya kepada Allah kami memohon pertolongan.",
            chunks = listOf("إِيَّاكَ نَعْبُدُ", "وَإِيَّاكَ نَسْتَعِينُ"),
            visualEmoji = "🤲",
            amal = "Berdoa kepada Allah saat ingin melakukan sesuatu.",
            quiz = Quiz("Kepada siapa kita memohon pertolongan?", listOf("Allah", "Teman", "Ibu guru"), 0),
        ),
        Ayah(
            number = 6,
            text = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            latin = "Ihdinash-shiraatal-mustaqiim.",
            meaningKid = "Tunjukilah kami jalan yang lurus — jalan yang baik dan benar menuju surga.",
            chunks = listOf("اهْدِنَا", "الصِّرَاطَ الْمُسْتَقِيمَ"),
            visualEmoji = "🛤️",
            amal = "Ikuti jalan kebaikan: jujur, sopan, dan rajin belajar.",
        ),
        Ayah(
            number = 7,
            text = "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            latin = "Shiraathal-ladziina an'amta 'alaihim, ghairil-maghdhuubi 'alaihim wa ladh-dhaalliin.",
            meaningKid = "Jalan orang-orang yang Allah beri nikmat, bukan jalan orang-orang yang dimurkai, dan bukan pula jalan orang-orang yang sesat.",
            chunks = listOf(
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ",
                "غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ",
                "وَلَا الضَّالِّينَ",
            ),
            visualEmoji = "🌟",
            amal = "Bersyukur atas nikmat Allah dan berdoa agar selalu di jalan yang benar.",
            quiz = Quiz("Kita memohon ditunjukkan jalan siapa?", listOf("Orang yang diberi nikmat Allah", "Orang yang sombong", "Orang yang malas"), 0),
        ),
    ),
)

val SURAH_ALIKHLAS = Surah(
    number = 112,
    nameLatin = "Al-Ikhlas",
    nameArabic = "الإخلاص",
    nameMeaning = "Ikhlas (Murni)",
    ayahs = listOf(
        Ayah(
            number = 1,
            text = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            latin = "Qul huwallaahu ahad.",
            meaningKid = "Katakanlah: Dialah Allah, Yang Maha Esa. Allah itu satu, tidak ada yang sama seperti-Nya.",
            chunks = listOf("قُلْ هُوَ", "اللَّهُ أَحَدٌ"),
            visualEmoji = "⭐",
            amal = "Ingat: hanya Allah yang patut kita sembah.",
            quiz = Quiz("Allah itu...?", listOf("Maha Esa", "Banyak", "Tidur"), 0),
        ),
        Ayah(
            number = 2,
            text = "اللَّهُ الصَّمَدُ",
            latin = "Allaahush-shamad.",
            meaningKid = "Allah adalah tempat semua makhluk bergantung dan memohon pertolongan.",
            chunks = listOf("اللَّهُ", "الصَّمَدُ"),
            visualEmoji = "🤲",
            amal = "Berdoa memohon kepada Allah saat membutuhkan sesuatu.",
        ),
        Ayah(
            number = 3,
            text = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            latin = "Lam yalid wa lam yuulad.",
            meaningKid = "Allah tidak beranak dan tidak diperanakkan.",
            chunks = listOf("لَمْ يَلِدْ", "وَلَمْ يُولَدْ"),
            visualEmoji = "💡",
            amal = "Bersyukur Allah selalu ada untuk kita.",
        ),
        Ayah(
            number = 4,
            text = "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            latin = "Wa lam yakullahu kufuwan ahad.",
            meaningKid = "Tidak ada satu pun yang setara dengan Allah.",
            chunks = listOf("وَلَمْ يَكُن لَّهُ", "كُفُوًا أَحَدٌ"),
            visualEmoji = "🌟",
            amal = "Besarkan Allah dengan mengucapkan kalimat thayyibah.",
        ),
    ),
)

val SURAHS: List<Surah> = listOf(SURAH_ALFATIHAH, SURAH_ALIKHLAS)

/** Sembunyikan sebagian kata untuk mode hafalan. Level 1: sembunyikan kata terakhir. */
fun hiddenText(ayahText: String, level: Int): String {
    val words = ayahText.split(" ").filter { it.isNotBlank() }
    if (words.size <= 1) return ayahText
    val hideCount = when (level) {
        1 -> 1
        else -> (words.size / 2).coerceAtLeast(1)
    }
    return words.mapIndexed { idx, w ->
        if (idx >= words.size - hideCount) "•••" else w
    }.joinToString(" ")
}
