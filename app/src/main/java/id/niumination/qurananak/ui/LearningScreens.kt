// file: LearningScreens.kt — layar belajar: huruf, kata, dengar&tiru, hafalan, makna.
package id.niumination.qurananak.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed as rowItemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import id.niumination.qurananak.audio.AudioRepository
import id.niumination.qurananak.audio.QariPlayer
import id.niumination.qurananak.audio.QariSources
import id.niumination.qurananak.audio.TtsHelper
import id.niumination.qurananak.audio.VoiceRecorder
import id.niumination.qurananak.data.Ayah
import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.ProgressStore
import id.niumination.qurananak.data.SURAHS
import id.niumination.qurananak.data.Surah
import id.niumination.qurananak.data.WORDS
import id.niumination.qurananak.data.hiddenText
import java.io.File

@Composable
fun LettersScreen(store: ProgressStore, onOpen: (Int) -> Unit, onBack: () -> Unit) {
    val known = store.knownLetters()
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
        ScreenHeader("Kenal Huruf", onBack)
        Text(
            "Ketuk satu huruf untuk mendengar sebutannya dan melihat contoh kata.",
            color = GraySoft, fontSize = 14.sp, lineHeight = 20.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(LETTERS) { idx, letter ->
                val isKnown = letter.glyph in known
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isKnown) AdventureSage else Color.White)
                        .clickable { onOpen(idx) }
                        .padding(vertical = 16.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(letter.glyph, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Text(letter.name, fontSize = 12.sp, color = GraySoft)
                        if (isKnown) Text("⭐${letter.emoji}", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LetterDetailScreen(
    index: Int,
    store: ProgressStore,
    tts: TtsHelper,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit,
    onProgress: () -> Unit,
) {
    val letter = LETTERS[index.coerceIn(0, LETTERS.lastIndex)]
    var justCelebrated by remember(letter.glyph) { mutableStateOf(false) }
    val isKnown = letter.glyph in store.knownLetters()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenHeader("Huruf ${letter.name}", onBack) }
        item {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(letter.glyph, fontSize = 110.sp, lineHeight = 130.sp, color = Teal, fontWeight = FontWeight.Bold, fontFamily = ArabicFontFamily)
                    Text("${letter.name}  —  bunyi: ${letter.latin}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Spacer(Modifier.height(14.dp))
                    BigButton("🔊 Dengar Sebutan Huruf") { tts.speakLetter(letter.glyph, letter.name) }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = AmberSoft)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(letter.emoji, fontSize = 52.sp)
                    Spacer(Modifier.weight(0.2f))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        ArabicText(letter.exampleArabic, sizeSp = 36)
                        Text("${letter.exampleLatin} = ${letter.exampleMeaning}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
        }
        item {
            when {
                justCelebrated -> CelebrationCard("MasyaAllah! Huruf ${letter.name} sudah kamu kenal ⭐")
                isKnown -> CelebrationCard("Huruf ${letter.name} sudah kamu kenal. Hebat! ⭐")
                else -> BigButton("⭐ Aku Sudah Kenal Huruf Ini") {
                    store.markLetterKnown(letter.glyph)
                    store.awardOnce("letter:${letter.glyph}")
                    justCelebrated = true
                    onProgress()
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (index > 0) {
                    Box(Modifier.weight(1f)) {
                        BigButton("← ${LETTERS[index - 1].name}", bg = GraySoft) { onOpen(index - 1) }
                    }
                } else Spacer(Modifier.weight(1f))
                if (index < LETTERS.lastIndex) {
                    Box(Modifier.weight(1f)) {
                        BigButton("${LETTERS[index + 1].name} →") { onOpen(index + 1) }
                    }
                } else Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Text("Huruf ${index + 1} dari ${LETTERS.size}", color = GraySoft, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun WordsScreen(tts: TtsHelper, onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            ScreenHeader("Baca Kata", onBack)
            Text(
                "Ketuk kartu untuk mendengar kata Arabnya. Baca latinnya, lalu cari artinya bersama Ayah/Bunda.",
                color = GraySoft, fontSize = 14.sp, lineHeight = 20.sp,
            )
        }
        items(WORDS) { word ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { tts.speakArabic(word.arabic) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(word.latin, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text(word.meaning, fontSize = 14.sp, color = GraySoft)
                        Text("dari Surah ${word.fromSurah}", fontSize = 12.sp, color = Teal)
                    }
                    ArabicText(word.arabic, sizeSp = 30, modifier = Modifier.weight(1f))
                    Text("🔊", fontSize = 22.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun SurahSelector(selected: Int, onPick: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        rowItemsIndexed(SURAHS) { idx, surah ->
            val active = idx == selected
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (active) Teal else Color.White)
                    .clickable { onPick(idx) }
                    .padding(vertical = 12.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(surah.nameLatin, color = if (active) Color.White else Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(surah.nameArabic, color = if (active) Color.White else GraySoft, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun CelebrationCard(text: String) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AdventureSage)) {
        Text(
            text, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TealDark,
            modifier = Modifier.fillMaxWidth().padding(18.dp), textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AdventurePracticeRouteCard(surahName: String, repeatMode: Boolean, ayahNumber: Int, totalAyahs: Int) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = AdventureDeep)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (repeatMode) "SEKARANG GILIRANMU" else "MISI 01 · DENGARKAN",
                        color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("$surahName · ayat $ayahNumber dari $totalAyahs", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(if (repeatMode) "02 / 03" else "01 / 03", color = AdventureAmber, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(11.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                AdventurePracticeStep("Dengar", active = !repeatMode, done = repeatMode)
                Text("→", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                AdventurePracticeStep("Tiru", active = repeatMode, done = false)
                Text("→", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                AdventurePracticeStep("Pahami", active = false, done = false)
            }
        }
    }
}

@Composable
private fun AdventurePracticeStep(label: String, active: Boolean, done: Boolean) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(when {
                active -> AdventureAmber
                done -> Color.White.copy(alpha = 0.18f)
                else -> Color.White.copy(alpha = 0.08f)
            })
            .padding(horizontal = 9.dp, vertical = 6.dp),
    ) {
        Text(
            if (done) "✓ $label" else label,
            color = if (active) AdventureDeep else Color.White.copy(alpha = 0.92f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

private fun ayahId(surah: Surah, ayah: Ayah) = "${surah.number}-${ayah.number}"

@Composable
fun ListenRepeatScreen(
    initialSurahIndex: Int,
    store: ProgressStore,
    tts: TtsHelper,
    qari: QariPlayer,
    audioRepo: AudioRepository,
    recorder: VoiceRecorder,
    onBack: () -> Unit,
    onProgress: () -> Unit,
) {
    var surahIdx by remember { mutableIntStateOf(initialSurahIndex.coerceIn(0, SURAHS.lastIndex)) }
    var ayahIdx by remember { mutableIntStateOf(0) }
    var repeatMode by remember(surahIdx, ayahIdx) { mutableStateOf(false) }
    val surah = SURAHS[surahIdx]
    val ayah = surah.ayahs[ayahIdx.coerceIn(0, surah.ayahs.lastIndex)]
    val isDone = ayahId(surah, ayah) in store.completedAyahs()

    val context = LocalContext.current
    var recording by remember(surah.number, ayah.number) { mutableStateOf(false) }
    var recFile by remember(surah.number, ayah.number) { mutableStateOf<File?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) recording = recorder.start() else permissionDenied = true
    }

    val ayahFile: File? = audioRepo.localFile(audioRepo.fileName(surah.number, ayah.number))
    val ayahUrl = QariSources.ayahUrl(surah.number, ayah.number)
    fun playAyah() {
        val f = ayahFile
        if (f != null) { qari.playFile(f); return }
        // Streaming qari gratis (EveryAyah/Quran Foundation); bila gagal, TTS.
        if (!qari.playUrl(ayahUrl, onError = { tts.speakArabic(ayah.text) })) {
            tts.speakArabic(ayah.text)
        }
    }
    fun playChunk(chunkIndex: Int, chunk: String) {
        val f = audioRepo.localFile(audioRepo.fileName(surah.number, ayah.number, chunkIndex))
        if (f != null) qari.playFile(f) else tts.speakArabic(chunk)
    }
    fun startRecording() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) recording = recorder.start() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("Dengar & Tiru", onBack) }
        item { SurahSelector(surahIdx) { surahIdx = it; ayahIdx = 0 } }
        item { AdventurePracticeRouteCard(surahName = surah.nameLatin, repeatMode = repeatMode, ayahNumber = ayah.number, totalAyahs = surah.ayahs.size) }
        item {
            Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = AdventureSurface)) {
                Column(Modifier.padding(20.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text("Ayat ${ayah.number} dari ${surah.ayahs.size}", fontSize = 13.sp, color = GraySoft, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        if (isDone) Text("✅ Sudah dikuasai", fontSize = 13.sp, color = Teal, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    ArabicText(ayah.text, sizeSp = 38)
                    Spacer(Modifier.height(6.dp))
                    Text(ayah.latin, fontSize = 15.sp, color = GraySoft, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (ayahFile != null) "🔊 Sumber suara: rekaman qari tersimpan di HP"
                        else "🔊 Sumber suara: streaming qari ${QariSources.RECITER_NAME} (EveryAyah/Quran Foundation) — butuh internet; potongan kecil masih TTS",
                        fontSize = 12.sp, color = GraySoft, lineHeight = 17.sp,
                    )
                    if (ayahFile == null && !tts.arabicVoiceAvailable()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (tts.arabicNetworkOnly())
                                "Suara Arab di HP ini hanya tersedia online. Aplikasi tidak memakai TTS online, jadi tombol dengar ayat belum bisa bersuara sampai data suara Arab offline dipasang."
                            else
                                "Data suara Arab belum terpasang di HP ini. Selama belum dipasang, tombol dengar ayat menampilkan pesan — teks Arab TIDAK akan dibacakan dengan pelafalan Indonesia yang keliru.",
                            fontSize = 12.sp, color = Color(0xFFB91C1C), lineHeight = 17.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        BigButton("🔈 Pasang Suara Arab", bg = AdventureAmber) {
                            tts.openTtsSettings(context)
                        }
                    }
                }
            }
        }
        item {
            Text("👂 Dengar potongan kecil, lalu ulangi:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(8.dp))
            ayah.chunks.forEachIndexed { idx, chunk ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { playChunk(idx + 1, chunk) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AdventureSage),
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🔊", fontSize = 18.sp)
                        Spacer(Modifier.weight(0.3f))
                        ArabicText(chunk, sizeSp = 26, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            BigButton("🔊 Dengar Ayat Lengkap") { playAyah() }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    BigButton("Ulangi 3×", bg = Color(0xFF7C3AED)) {
                        val f = ayahFile
                        if (f != null) qari.playRepeating(f, 3)
                        else if (!qari.playUrlRepeating(ayahUrl, 3) { tts.speakArabicRepeated(ayah.text, 3) }) tts.speakArabicRepeated(ayah.text, 3)
                    }
                }
                Box(Modifier.weight(1f)) {
                    BigButton("Ulangi 5×", bg = Color(0xFF7C3AED)) {
                        val f = ayahFile
                        if (f != null) qari.playRepeating(f, 5)
                        else if (!qari.playUrlRepeating(ayahUrl, 5) { tts.speakArabicRepeated(ayah.text, 5) }) tts.speakArabicRepeated(ayah.text, 5)
                    }
                }
                Box(Modifier.weight(1f)) {
                    BigButton("⏹ Berhenti", bg = GraySoft) { qari.stop(); tts.stop() }
                }
            }
        }
        item {
            if (!repeatMode) {
                BigButton("🎤 Sekarang Giliranku", bg = AdventureAmber) { repeatMode = true }
            } else {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AmberSoft)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Sekarang ulangi ayatnya dengan suara keras ya. Ayah/Bunda mendengarkan dan membetulkan dengan lembut.", fontSize = 15.sp, color = Ink, lineHeight = 22.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.weight(1f)) {
                                BigButton("⭐ Aku Bisa!") {
                                    store.markAyahComplete(ayahId(surah, ayah))
                                    store.awardOnce("ayah:${ayahId(surah, ayah)}")
                                    onProgress()
                                    repeatMode = false
                                    if (ayahIdx < surah.ayahs.lastIndex) ayahIdx++
                                }
                            }
                            Box(Modifier.weight(1f)) {
                                BigButton("↻ Ulang Lagi", bg = GraySoft) { playAyah() }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("🎙️ Rekam Suaramu", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TealDark)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Rekam bacaanmu, lalu bandingkan dengan contoh. Rekaman hanya tersimpan di HP ini dan tidak pernah dikirim.",
                        fontSize = 13.sp, color = GraySoft, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    when {
                        recording -> BigButton("⏹ Selesai Rekam", bg = Color(0xFFB91C1C)) {
                            recFile = recorder.stop()
                            recording = false
                        }
                        recFile != null -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(Modifier.weight(1f)) {
                                    BigButton("▶️ Putar Rekaman") { recFile?.let { qari.playFile(it) } }
                                }
                                Box(Modifier.weight(1f)) {
                                    BigButton("🎧 Bandingkan", bg = AdventureDeep) {
                                        val f = ayahFile
                                        val r = recFile
                                        when {
                                            r == null && f != null -> qari.playFile(f)
                                            r == null -> qari.playUrl(ayahUrl)
                                            f != null -> qari.playFile(f) { qari.playFile(r) }
                                            // Belum ada audio lokal: qari streaming dulu, lalu rekaman anak.
                                            else -> qari.playUrl(ayahUrl, onComplete = { qari.playFile(r) }, onError = { qari.playFile(r) })
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            BigButton("🎙️ Rekam Ulang", bg = GraySoft) { startRecording() }
                        }
                        else -> BigButton("🎙️ Mulai Rekam") { startRecording() }
                    }
                    if (permissionDenied) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Izin mikrofon ditolak. Rekaman tidak aktif — minta Ayah/Bunda mengizinkan lewat pengaturan HP.",
                            fontSize = 12.sp, color = Color(0xFFB91C1C), lineHeight = 17.sp,
                        )
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    BigButton("← Ayat Sebelumnya", bg = GraySoft) { if (ayahIdx > 0) ayahIdx-- }
                }
                Box(Modifier.weight(1f)) {
                    BigButton("Ayat Berikutnya →", bg = GraySoft) { if (ayahIdx < surah.ayahs.lastIndex) ayahIdx++ }
                }
            }
        }
    }
}

@Composable
fun MemorizeScreen(
    store: ProgressStore,
    tts: TtsHelper,
    qari: QariPlayer,
    audioRepo: AudioRepository,
    onBack: () -> Unit,
) {
    var surahIdx by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(2) }
    var revealed by remember(surahIdx, level) { mutableStateOf(false) }
    val surah = SURAHS[surahIdx]
    val completed = store.completedAyahs()
    val mastered = SURAHS.flatMap { s -> s.ayahs.map { a -> s to a } }
        .filter { (s, a) -> ayahId(s, a) in completed }

    fun playAyah(surahNum: Int, ayahNum: Int, text: String) {
        val f = audioRepo.localFile(audioRepo.fileName(surahNum, ayahNum))
        if (f != null) { qari.playFile(f); return }
        if (!qari.playUrl(QariSources.ayahUrl(surahNum, ayahNum), onError = { tts.speakArabic(text) })) {
            tts.speakArabic(text)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("Hafalan", onBack) }
        item { SurahSelector(surahIdx) { surahIdx = it } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(1 to "Mudah: 1 kata hilang", 2 to "Sulit: separuh hilang").forEach { (lvl, label) ->
                    Box(
                        modifier = Modifier.weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (level == lvl) Teal else Color.White)
                            .clickable { level = lvl }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = if (level == lvl) Color.White else Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        items(surah.ayahs) { ayah ->
            var showThis by remember(surah.number, ayah.number, revealed) { mutableStateOf(revealed) }
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Ayat ${ayah.number}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GraySoft)
                    Spacer(Modifier.height(6.dp))
                    ArabicText(if (showThis) ayah.text else hiddenText(ayah.text, level), sizeSp = 32)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) {
                            BigButton(if (showThis) "🙈 Sembunyikan" else "👀 Intip Jawaban", bg = GraySoft) { showThis = !showThis }
                        }
                        Box(Modifier.weight(1f)) {
                            BigButton("🔊 Dengar") { playAyah(surah.number, ayah.number, ayah.text) }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AdventureSage)) {
                Column(Modifier.padding(18.dp)) {
                    Text("✅ Ayat yang sudah dikuasai (${mastered.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TealDark)
                    Spacer(Modifier.height(6.dp))
                    if (mastered.isEmpty()) {
                        Text("Belum ada. Selesaikan di menu Dengar & Tiru, lalu ulangi di sini setiap hari.", fontSize = 14.sp, color = GraySoft, lineHeight = 20.sp)
                    } else {
                        mastered.forEach { (s, a) -> Text("• ${s.nameLatin} ayat ${a.number}", fontSize = 14.sp, color = Ink, modifier = Modifier.padding(bottom = 3.dp)) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun MeaningScreen(store: ProgressStore, onBack: () -> Unit, onProgress: () -> Unit) {
    var surahIdx by remember { mutableIntStateOf(0) }
    val surah = SURAHS[surahIdx]
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("Paham Makna", onBack) }
        item {
            Text(
                "Makna disederhanakan untuk anak dari terjemahan Kemenag RI. Perlu diperiksa guru sebelum rilis publik.",
                color = GraySoft, fontSize = 12.sp, lineHeight = 17.sp,
            )
        }
        item { SurahSelector(surahIdx) { surahIdx = it } }
        items(surah.ayahs) { ayah ->
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(ayah.visualEmoji, fontSize = 30.sp)
                        Spacer(Modifier.weight(0.2f))
                        Text("Ayat ${ayah.number}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GraySoft)
                    }
                    Spacer(Modifier.height(6.dp))
                    ArabicText(ayah.text, sizeSp = 32)
                    Text(ayah.latin, fontSize = 14.sp, color = GraySoft)
                    Spacer(Modifier.height(8.dp))
                    Text(ayah.meaningKid, fontSize = 16.sp, color = Ink, lineHeight = 24.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AdventureSage).padding(12.dp),
                    ) {
                        Text("🌱 Amalkan: ${ayah.amal}", fontSize = 14.sp, color = TealDark, lineHeight = 20.sp)
                    }
                    ayah.quiz?.let { quiz ->
                        Spacer(Modifier.height(14.dp))
                        QuizCard(quizId = "${surah.number}-${ayah.number}", quizPrompt = quiz.prompt, options = quiz.options, correctIndex = quiz.correctIndex, store = store, onProgress = onProgress)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun QuizCard(quizId: String, quizPrompt: String, options: List<String>, correctIndex: Int, store: ProgressStore, onProgress: () -> Unit) {
    var picked by remember(quizId) { mutableStateOf<String?>(null) }
    val shuffled = remember(quizId) { options.shuffled() }
    val alreadyDone = quizId in store.completedQuizzes()
    Column {
        Text("❓ ${quizPrompt}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Spacer(Modifier.height(8.dp))
        shuffled.forEach { opt ->
            val isCorrect = opt == options[correctIndex]
            val isPicked = picked == opt
            val bg = when {
                alreadyDone && isCorrect -> AdventureSage
                isPicked && isCorrect -> AdventureSage
                isPicked -> Color(0xFFFDE8E8)
                else -> Cream
            }
            Box(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(18.dp)).background(bg)
                    .clickable {
                        picked = opt
                        if (isCorrect && quizId !in store.completedQuizzes()) {
                            store.markQuizDone(quizId)
                            store.awardOnce("quiz:$quizId")
                            onProgress()
                        }
                    }
                    .padding(vertical = 14.dp, horizontal = 16.dp),
            ) {
                Text(opt, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        when {
            alreadyDone -> Text("⭐ Kuis ini sudah dijawab benar. MasyaAllah!", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            picked != null && picked == options[correctIndex] -> Text("MasyaAllah, benar! ⭐", color = Teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            picked != null -> Text("Belum tepat — coba lagi ya, dengarkan artinya sekali lagi.", color = Color(0xFFB91C1C), fontSize = 14.sp)
        }
    }
}
