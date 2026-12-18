// file: QuranAnakApp.kt — navigasi, beranda, peta petualangan, gerbang & dasbor orang tua.
package id.niumination.qurananak.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.niumination.qurananak.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import id.niumination.qurananak.BuildConfig
import id.niumination.qurananak.audio.AudioRepository
import id.niumination.qurananak.audio.QariPlayer
import id.niumination.qurananak.audio.QariSources
import id.niumination.qurananak.audio.TtsHelper
import id.niumination.qurananak.audio.VoiceRecorder
import id.niumination.qurananak.data.Badge
import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.ProgressStore
import id.niumination.qurananak.data.SURAHS
import kotlinx.coroutines.delay

// Palet ramah anak (Claymorphism): biru belajar, kuning bermain, latar cerah.
val Teal = Color(0xFF2563EB)
val TealDark = Color(0xFF1E3A8A)
val AdventureDeep = Color(0xFF3B82F6)
val AdventureSage = Color(0xFFE0F2FE)
val AdventureSurface = Color(0xFFFFFFFF)
val AdventureAmber = Color(0xFFF59E0B)
val Cream = Color(0xFFEFF6FF)
val AmberSoft = Color(0xFFFDE68A)
val Ink = Color(0xFF0F172A)
val GraySoft = Color(0xFF475569)

/** Font mushaf Amiri Quran (SIL OFL 1.1, lisensi di assets/licenses/). */
val ArabicFontFamily = FontFamily(Font(R.font.amiri_quran))

/** Font UI ramah anak Comic Neue (SIL OFL 1.1, lisensi di assets/licenses/). */
val UiFontFamily = FontFamily(
    Font(R.font.comic_neue_regular, FontWeight.Normal),
    Font(R.font.comic_neue_bold, FontWeight.Bold),
)

sealed interface Screen {
    data object Home : Screen
    data object Path : Screen
    data object Letters : Screen
    data class LetterDetail(val index: Int) : Screen
    data object Words : Screen
    data class ListenRepeat(val surahIndex: Int = 0) : Screen
    data object Memorize : Screen
    data object Meaning : Screen
    data object ParentGate : Screen
    data object Parent : Screen
}

@Composable
fun QuranAnakApp() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context) }
    val tts = remember { TtsHelper(context) }
    val audioRepo = remember { AudioRepository(context) }
    val qari = remember { QariPlayer(context) }
    val recorder = remember { VoiceRecorder(context) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var progressVersion by remember { mutableIntStateOf(0) }
    var showRest by remember { mutableStateOf(false) }
    var snoozeUntil by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            tts.shutdown()
            qari.release()
            if (recorder.isRecording) recorder.stop()
        }
    }
    // v0.2.1 (G1) — D6: saat aplikasi kembali ke depan (mis. setelah user memasang data
    // suara Arab di pengaturan TTS), baca ulang daftar voice tanpa perlu restart aplikasi.
    val ttsLifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(ttsLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) tts.refresh()
        }
        ttsLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { ttsLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // v0.2.1 (G1) — D8/D10: status TTS yang terlihat (bukan diam). Semua callback TtsHelper
    // sudah dikirim di main thread; onStatus → recomposition (progressVersion++).
    var ttsError by remember { mutableStateOf<String?>(null) }
    DisposableEffect(tts) {
        tts.listener = object : TtsHelper.Listener {
            override fun onStatus(status: TtsHelper.Status) { progressVersion++ }
            override fun onSpeakingChanged(speaking: Boolean) { /* indikator opsional */ }
            override fun onError(message: String) { ttsError = message }
        }
        onDispose { tts.listener = null }
    }
    LaunchedEffect(Unit) { store.bumpSession() }
    // Batas waktu layar (F4): hitung menit belajar HANYA saat aplikasi di depan.
    // repeatOnLifecycle(RESUMED) berhenti menghitung ketika aplikasi ditinggal,
    // sehingga waktu di latar belakang tidak ikut dihitung sebagai waktu belajar.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(60_000)
                store.recordStudyMinute()
                val limit = store.screenLimitMinutes()
                if (limit > 0 && store.studyMinutesToday() >= limit && System.currentTimeMillis() > snoozeUntil) {
                    showRest = true
                }
            }
        }
    }

    val onProgress: () -> Unit = { progressVersion++ }
    fun backTarget(from: Screen): Screen = when (from) {
        is Screen.LetterDetail -> Screen.Letters
        is Screen.ListenRepeat -> Screen.Path
        Screen.Parent -> Screen.ParentGate
        else -> Screen.Home
    }
    BackHandler(enabled = screen != Screen.Home) { screen = backTarget(screen) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            onPrimary = Color.White,
            secondary = AdventureAmber,
            background = Cream,
            surface = AdventureSurface,
            onSurface = Ink,
        ),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
            // Font UI ramah anak berlaku untuk semua teks di dalam Surface.
            ProvideTextStyle(TextStyle(fontFamily = UiFontFamily)) {
            @Suppress("UNUSED_EXPRESSION")
            progressVersion
            // targetSdk 36 (edge-to-edge dipaksa): konten menjauh dari status bar
            // dan navigation bar, latar krem tetap mengisi seluruh layar.
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                when (val s = screen) {
                    Screen.Home -> HomeScreen(store) { screen = it }
                    Screen.Path -> PathScreen(store, onOpenSurah = { screen = Screen.ListenRepeat(it) }, onBack = { screen = Screen.Home })
                    Screen.Letters -> LettersScreen(store, onOpen = { screen = Screen.LetterDetail(it) }, onBack = { screen = Screen.Home })
                    is Screen.LetterDetail -> LetterDetailScreen(
                        index = s.index, store = store, tts = tts,
                        onBack = { screen = Screen.Letters },
                        onOpen = { screen = Screen.LetterDetail(it) },
                        onProgress = onProgress,
                    )
                    Screen.Words -> WordsScreen(tts, onBack = { screen = Screen.Home })
                    is Screen.ListenRepeat -> ListenRepeatScreen(
                        initialSurahIndex = s.surahIndex, store = store, tts = tts, qari = qari,
                        audioRepo = audioRepo, recorder = recorder,
                        onBack = { screen = Screen.Path }, onProgress = onProgress,
                    )
                    Screen.Memorize -> MemorizeScreen(store, tts, qari, audioRepo, onBack = { screen = Screen.Home })
                    Screen.Meaning -> MeaningScreen(store, onBack = { screen = Screen.Home }, onProgress = onProgress)
                    Screen.ParentGate -> ParentGateScreen(onPass = { screen = Screen.Parent }, onBack = { screen = Screen.Home })
                    Screen.Parent -> ParentScreen(store, tts, onBack = { screen = Screen.Home }, onProgress = onProgress)
                }
            }
            }
        }
        if (showRest) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Waktunya istirahat 🌿") },
                text = {
                    Text("Sudah ${store.studyMinutesToday()} menit belajar hari ini. Istirahatkan mata dan badan dulu ya — belajar Al-Qur'an tidak perlu buru-buru.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        showRest = false
                        snoozeUntil = System.currentTimeMillis() + 5 * 60_000L
                    }) { Text("Lanjut 5 menit") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showRest = false
                        (context as? Activity)?.finish()
                    }) { Text("Istirahat dulu") }
                },
            )
        }
        // v0.2.1 (G1) — D13: tanpa data suara Arab, teks Arab TIDAK dibacakan dengan pelafalan
        // default; anak mendapat pesan yang jelas + jalan pintas ke pengaturan TTS.
        ttsError?.let { msg ->
            AlertDialog(
                onDismissRequest = { ttsError = null },
                title = { Text("Suara Arab belum siap") },
                text = { Text(msg) },
                confirmButton = {
                    TextButton(onClick = {
                        ttsError = null
                        tts.openTtsSettings(context)
                    }) { Text("Buka pengaturan TTS") }
                },
                dismissButton = {
                    TextButton(onClick = { ttsError = null }) { Text("Tutup") }
                },
            )
        }
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .clickable { onBack() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text("← Kembali", color = Teal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.weight(0.35f))
    }
}

@Composable
fun ArabicText(text: String, sizeSp: Int = 34, color: Color = TealDark, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = sizeSp.sp,
        lineHeight = (sizeSp * 1.7).sp,
        color = color,
        fontFamily = ArabicFontFamily,
        textAlign = TextAlign.End,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun BigButton(text: String, bg: Color = Teal, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 18.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

private fun surahDone(surah: id.niumination.qurananak.data.Surah, completed: Set<String>): Boolean =
    surah.ayahs.all { "${surah.number}-${it.number}" in completed }

private fun surahDoneCount(surah: id.niumination.qurananak.data.Surah, completed: Set<String>): Int =
    surah.ayahs.count { "${surah.number}-${it.number}" in completed }

@Composable
private fun HomeScreen(store: ProgressStore, navigate: (Screen) -> Unit) {
    val totalAyahs = SURAHS.sumOf { it.ayahs.size }
    val doneAyahs = store.completedAyahs().size
    val knownLetters = store.knownLetters().size
    val badges: List<Badge> = store.badges()
    val menu = listOf(
        MenuItem("ا ب ت", "Kenal Huruf", "28 huruf hijaiyah", Color(0xFFDCEBE1), Screen.Letters),
        MenuItem("📖", "Baca Kata", "Gabungkan huruf jadi kata", Color(0xFFF7E7BE), Screen.Words),
        MenuItem("🧠", "Hafalan", "Ulangi tanpa buru-buru", Color(0xFFF0E9DE), Screen.Memorize),
        MenuItem("💡", "Paham Makna", "Bicarakan bersama keluarga", Color(0xFFE3EBE5), Screen.Meaning),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AdventureHomeHero(
                stars = store.stars,
                knownLetters = knownLetters,
                doneAyahs = doneAyahs,
                totalAyahs = totalAyahs,
            )
        }
        if (badges.isNotEmpty()) {
            item {
                Column {
                    Text("🏅 Lencana yang kamu kumpulkan", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Spacer(Modifier.height(7.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(badges) { badge ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AdventureSurface)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(badge.emoji, fontSize = 18.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(badge.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            AdventureQuestCard(doneAyahs = doneAyahs, totalAyahs = totalAyahs) {
                navigate(Screen.ListenRepeat(0))
            }
        }
        item { AdventureStepsCard(doneAyahs = doneAyahs) { navigate(Screen.ListenRepeat(0)) } }
        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Pilih tempat belajar", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("sesuai kesiapan", fontSize = 11.sp, color = GraySoft)
            }
        }
        items(menu.chunked(2).size) { rowIndex ->
            val rowItems = menu.chunked(2)[rowIndex]
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { item ->
                    AdventureMenuCard(item, Modifier.weight(1f)) { navigate(item.target) }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { navigate(Screen.Path) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AdventureSage),
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.clip(RoundedCornerShape(14.dp)).background(AdventureSurface).padding(9.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("🧭", fontSize = 24.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Lihat peta belajar", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("${SURAHS.size} surah · terbuka sesuai progres", fontSize = 12.sp, color = GraySoft)
                    }
                    Text("→", fontSize = 22.sp, color = Teal, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { navigate(Screen.ParentGate) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AdventureSurface),
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("👨‍👩‍👧", fontSize = 25.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Ruang Orang Tua", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Progres, setoran, dan pengingat istirahat", fontSize = 11.sp, color = GraySoft)
                    }
                    Text("🔒", fontSize = 15.sp)
                }
            }
        }
        item {
            Text(
                "Tanpa iklan • Tanpa akun • QuranAnak v0.2.1",
                color = GraySoft, fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun AdventureHomeHero(stars: Int, knownLetters: Int, doneAyahs: Int, totalAyahs: Int) {
    val progress = (doneAyahs.toFloat() / totalAyahs.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(AdventureDeep, Color(0xFF8B5CF6))))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PETUALANGAN HARI INI", color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                Spacer(Modifier.height(7.dp))
                Text("Perjalanan Qurani", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp)
            }
            Box(
                Modifier.clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha = 0.13f)).padding(10.dp),
                contentAlignment = Alignment.Center,
            ) { Text("🧭", fontSize = 34.sp) }
        }
        Spacer(Modifier.height(7.dp))
        Text("Satu langkah kecil setiap kali belajar.", color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(text = "⭐ $stars bintang")
            Chip(text = "🔤 $knownLetters huruf")
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Progres belajarmu", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("$doneAyahs / $totalAyahs ayat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
            color = AdventureAmber,
            trackColor = Color.White.copy(alpha = 0.18f),
        )
        Spacer(Modifier.height(6.dp))
        Text("Boleh diulang kapan saja — tidak perlu cepat.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
    }
}

@Composable
private fun AdventureQuestCard(doneAyahs: Int, totalAyahs: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = AmberSoft),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.72f)).padding(10.dp),
                contentAlignment = Alignment.Center,
            ) { Text("👂", fontSize = 22.sp) }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (doneAyahs == 0) "Misi kecil: dengarkan ayat" else "Ayo ulangi ayat bersama",
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ink,
                )
                Text(
                    if (doneAyahs == 0) "Al-Fatihah · ayat 1" else "$doneAyahs dari $totalAyahs ayat sudah dikuasai",
                    fontSize = 13.sp, color = GraySoft,
                )
            }
            Text("Lanjut →", color = Teal, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun AdventureStepsCard(doneAyahs: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AdventureSurface),
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Jejak hari ini", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text("Dengar · tiru · pahami bersama", fontSize = 13.sp, color = GraySoft)
                }
                Text(if (doneAyahs > 0) "Ulangi lagi" else "Mulai", color = Teal, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AdventureJourneyStep("1", "Dengar", active = true)
                Spacer(Modifier.weight(1f).padding(bottom = 15.dp).height(3.dp).clip(RoundedCornerShape(3.dp)).background(AdventureSage))
                AdventureJourneyStep("2", "Tiru", active = false)
                Spacer(Modifier.weight(1f).padding(bottom = 15.dp).height(3.dp).clip(RoundedCornerShape(3.dp)).background(AdventureSage))
                AdventureJourneyStep("3", "Pahami", active = false)
            }
        }
    }
}

@Composable
private fun AdventureJourneyStep(number: String, label: String, active: Boolean) {
    Column(Modifier.width(62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .width(40.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(50))
                .background(if (active) AdventureAmber else AdventureSage),
            contentAlignment = Alignment.Center,
        ) {
            Text(number, color = if (active) Color.White else GraySoft, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (active) TealDark else GraySoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

private data class MenuItem(val emoji: String, val title: String, val desc: String, val bg: Color, val target: Screen)

@Composable
private fun Chip(text: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 11.dp, vertical = 7.dp),
    ) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdventureMenuCard(item: MenuItem, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(142.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = item.bg),
    ) {
        Column(Modifier.fillMaxSize().padding(13.dp)) {
            Text(item.emoji, fontSize = 34.sp, color = TealDark, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(item.desc, fontSize = 13.sp, color = GraySoft, lineHeight = 18.sp)
        }
    }
}

@Composable
fun PathScreen(store: ProgressStore, onOpenSurah: (Int) -> Unit, onBack: () -> Unit) {
    val completed = store.completedAyahs()
    val completedSurahs = SURAHS.count { surahDone(it, completed) }
    val pathProgress = completedSurahs.toFloat() / SURAHS.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        item { ScreenHeader("Peta Petualangan", onBack) }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = AdventureDeep)) {
                Column(Modifier.padding(17.dp)) {
                    Text("JALUR BELAJAR", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Setiap surah, satu petualangan", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 27.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Jelajahi Al-Fatihah dan surah pendek pilihan.", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$completedSurahs dari ${SURAHS.size} surah selesai", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("Bisa diulang", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { pathProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                        color = AdventureAmber,
                        trackColor = Color.White.copy(alpha = 0.18f),
                    )
                }
            }
        }
        item {
            Text(
                "Selesaikan ayat bersama pendamping untuk membuka langkah berikutnya. Tidak ada timer atau perlombaan.",
                color = GraySoft, fontSize = 14.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }
        items(SURAHS.size) { idx ->
            val surah = SURAHS[idx]
            val done = surahDoneCount(surah, completed)
            val total = surah.ayahs.size
            val finished = done == total
            val unlocked = idx == 0 || surahDone(SURAHS[idx - 1], completed)
            val cardColor = when {
                finished -> AdventureSage
                unlocked -> AdventureSurface
                else -> Color(0xFFE5E7EB)
            }
            Card(
                modifier = Modifier.fillMaxWidth().clickable(enabled = unlocked) { onOpenSurah(idx) },
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(containerColor = cardColor),
            ) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(when {
                                finished -> Teal
                                unlocked -> AmberSoft
                                else -> Color(0xFFDDE4DB)
                            }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (finished) "✓" else "${surah.number}",
                            color = if (finished) Color.White else if (unlocked) TealDark else GraySoft,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                        )
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(surah.nameLatin, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("${surah.nameMeaning} · $done/$total ayat", fontSize = 11.sp, color = GraySoft)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (done.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(6.dp)),
                            color = if (finished) Teal else AdventureAmber,
                            trackColor = AdventureSage,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            finished -> "Selesai"
                            unlocked -> "Mulai →"
                            else -> "Terkunci"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) Teal else GraySoft,
                    )
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = AmberSoft)) {
                Text(
                    "🌿 Istirahat kapan saja. Ulangi surah sesering yang kamu mau.",
                    color = TealDark, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ParentGateScreen(onPass: () -> Unit, onBack: () -> Unit) {
    var picked by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        ScreenHeader("Orang Tua", onBack)
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(20.dp)) {
                Text("🔒 Area orang tua", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(8.dp))
                Text("Jawab dulu ya: 7 + 5 = ?", fontSize = 17.sp, color = GraySoft)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(10, 11, 12, 13).forEach { opt ->
                        val isPicked = picked == opt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isPicked && opt == 12) AdventureSage else if (isPicked) Color(0xFFFDE8E8) else Cream)
                                .clickable { picked = opt }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("$opt", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                when {
                    picked == 12 -> BigButton("Buka Panduan Orang Tua →") { onPass() }
                    picked != null -> Text("Belum tepat — coba lagi ya, Ayah/Bunda.", color = Color(0xFFB91C1C), fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun ParentScreen(store: ProgressStore, tts: TtsHelper, onBack: () -> Unit, onProgress: () -> Unit) {
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    val totalAyahs = SURAHS.sumOf { it.ayahs.size }
    val completed = store.completedAyahs()
    val validatedMap = store.setoranEntries().associate { it.ayahId to it.validated }
    val ayahIndex = remember {
        SURAHS.flatMap { s -> s.ayahs.map { a -> "${s.number}-${a.number}" to (s.nameLatin to a.number) } }.toMap()
    }
    val limit = store.screenLimitMinutes()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenHeader("Panduan Orang Tua", onBack) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("⭐", "${store.stars}", "bintang", Modifier.weight(1f))
                StatCard("🔤", "${store.knownLetters().size}/${LETTERS.size}", "huruf dikenal", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("📖", "${completed.size}/$totalAyahs", "ayat dikuasai", Modifier.weight(1f))
                StatCard("⏱️", "${store.studyMinutesToday()} mnt", "belajar hari ini", Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("⏳ Batas Waktu Layar", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TealDark)
                    Spacer(Modifier.height(6.dp))
                    Text("Pengingat istirahat muncul saat batas tercapai. 0 = mati.", fontSize = 13.sp, color = GraySoft)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Mati", 15 to "15 mnt", 20 to "20 mnt", 30 to "30 mnt").forEach { (m, label) ->
                            val active = limit == m
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (active) Teal else Cream)
                                    .clickable { store.setScreenLimitMinutes(m); onProgress() }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Ink)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("✅ Setoran Hafalan", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TealDark)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Dengarkan anak membaca ayat yang sudah dikuasai, lalu centang setelah benar. Aplikasi mendampingi — guru tetap rujukan utama.",
                        fontSize = 13.sp, color = GraySoft, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (completed.isEmpty()) {
                        Text("Belum ada ayat yang selesai. Setoran muncul setelah anak menekan \"Aku Bisa!\" di menu Dengar & Tiru.", fontSize = 13.sp, color = GraySoft, lineHeight = 19.sp)
                    } else {
                        completed.sorted().forEach { ayahId ->
                            val names = ayahIndex[ayahId]
                            val validated = validatedMap[ayahId] == true
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (names != null) "Surah ${names.first} ayat ${names.second}" else ayahId,
                                    fontSize = 14.sp, color = Ink, modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (validated) AdventureSage else Cream)
                                        .clickable { store.setSetoranValidated(ayahId, !validated); onProgress() }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        if (validated) "✔ Terverifikasi" else "Centang validasi",
                                        fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                        color = if (validated) Teal else GraySoft,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("🎧 Status Audio Qari", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TealDark)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (BuildConfig.AUDIO_BASE_URL.isBlank())
                            "Belum dikonfigurasi. Aplikasi memakai TTS perangkat sebagai contoh sementara. Rekaman qari berlisensi wajib dipasang sebelum rilis publik (lihat roadmap F1)."
                        else "Sumber: ${BuildConfig.AUDIO_BASE_URL}. File disimpan lokal setelah diunduh; aplikasi tetap bisa dipakai offline.",
                        fontSize = 13.sp, color = GraySoft, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        when {
                            tts.currentStatus().state == TtsHelper.State.ERROR ->
                                "Mesin TTS perangkat tidak tersedia/tidak bisa dipakai. Pasang atau pilih mesin TTS di pengaturan (mis. Google Text-to-Speech)."
                            tts.arabicVoiceAvailable() ->
                                "Suara TTS Arab terpasang: ${tts.arabicVoiceName()}. Tetap hanya pengganti sementara qari."
                            tts.arabicNetworkOnly() ->
                                "Suara Arab di HP ini hanya tersedia ONLINE. Aplikasi tidak memakai TTS online, jadi data suara Arab offline belum ada — pasang lewat pengaturan TTS."
                            else ->
                                "Data suara Arab BELUM terpasang di HP ini. Contoh sebutan Arab akan salah sampai suara Arab dipasang di pengaturan TTS."
                        },
                        fontSize = 13.sp,
                        color = if (tts.arabicVoiceAvailable()) GraySoft else Color(0xFFB91C1C),
                        lineHeight = 19.sp,
                    )
                    if (!tts.arabicVoiceAvailable()) {
                        Spacer(Modifier.height(8.dp))
                        BigButton("🔈 Pasang Suara Arab (pengaturan TTS)", bg = AdventureAmber) {
                            tts.openTtsSettings(context)
                        }
                    }
                }
            }
        }
        item { GuideCard("Cara mendampingi 10 menit setiap hari", listOf(
            "Duduk bersama anak, bukan sekadar memberi HP.",
            "Urut: kenal huruf → suku kata & kata → surah pendek → dengar & tiru → paham makna → ulangi hafalan lama.",
            "Bagi ayat menjadi potongan kecil. Anak mendengar contoh, meniru, lalu Ayah/Bunda menguatkan yang sudah benar.",
            "Betulkan dengan lembut: \"Bagus, coba lagi pelan-pelan ya.\" Hindari membentak atau membandingkan anak.",
            "Beri bintang secukupnya; tekanan dan lomba berlebihan jangan.",
        )) }
        item { GuideCard("Catatan kejujuran produk (v0.2)", listOf(
            "Suara contoh saat ini TTS perangkat, BUKAN bacaan qari. Audio qari manusia terkurasi = blocker Fase 1.",
            "Makna ayat disederhanakan untuk anak; wajib diperiksa guru/ustaz sebelum rilis publik.",
            "Teks mushaf wajib proofreading huruf demi huruf terhadap mushaf cetak sebelum rilis.",
            "Rekaman suara anak hanya tersimpan di HP ini dan tidak pernah dikirim ke mana pun.",
        )) }
        item { GuideCard("Privasi anak", listOf(
            "Tanpa iklan, tanpa akun, tanpa server, tanpa analitik.",
            "Data anak tidak dikumpulkan. Nama lengkap anak tidak diminta.",
            "Internet hanya dipakai untuk mengunduh audio qari bila alamat audio dikonfigurasi; tidak ada data anak yang dikirim.",
            "Izin mikrofon hanya aktif saat orang tua menekan tombol rekam.",
        )) }
        item { GuideCard("Sumber & lisensi data", listOf(
            "Teks Al-Qur'an: Tanzil Project (lisensi CC BY 3.0) melalui alquran.cloud; Mushaf Standar Indonesia: LPMQ Kementerian Agama RI.",
            "Lisensi teks: https://tanzil.net/docs/text_license — teks tidak diubah, hanya dibagi per potongan.",
            "Terjemahan & makna anak: diturunkan dari terjemahan Kemenag RI; sumber terjemahan final belum diputuskan sebelum rilis.",
            "Audio qari (streaming): ${QariSources.CREDIT} — qari ${QariSources.RECITER_NAME}. Tidak di-host ulang; butuh internet.",
            "Font Arab: Amiri Quran (dibundel), SIL Open Font License 1.1.",
        )) }
        item {
            if (!confirmReset) {
                BigButton("Atur Ulang Progres", bg = Color(0xFFB91C1C)) { confirmReset = true }
            } else {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Hapus semua bintang dan progres di HP ini?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.weight(1f)) { BigButton("Ya, hapus", bg = Color(0xFFB91C1C)) { store.resetAll(); onProgress(); confirmReset = false } }
                            Box(Modifier.weight(1f)) { BigButton("Batal", bg = GraySoft) { confirmReset = false } }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 26.sp)
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text(label, fontSize = 12.sp, color = GraySoft)
        }
    }
}

@Composable
private fun GuideCard(title: String, points: List<String>) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TealDark)
            Spacer(Modifier.height(8.dp))
            points.forEachIndexed { i, p ->
                Text("${i + 1}.  $p", fontSize = 14.sp, color = Ink, lineHeight = 21.sp, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}
