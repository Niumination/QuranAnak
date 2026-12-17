// file: QuranAnakApp.kt — navigasi, beranda, peta petualangan, gerbang & dasbor orang tua.
package id.niumination.qurananak.ui

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import id.niumination.qurananak.BuildConfig
import id.niumination.qurananak.audio.AudioRepository
import id.niumination.qurananak.audio.QariPlayer
import id.niumination.qurananak.audio.TtsHelper
import id.niumination.qurananak.audio.VoiceRecorder
import id.niumination.qurananak.data.Badge
import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.ProgressStore
import id.niumination.qurananak.data.SURAHS
import kotlinx.coroutines.delay

val Teal = Color(0xFF0F766E)
val TealDark = Color(0xFF0B5A54)
val Cream = Color(0xFFFFF7E6)
val AmberSoft = Color(0xFFFFE8B3)
val Ink = Color(0xFF1F2937)
val GraySoft = Color(0xFF6B7280)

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
            background = Cream,
            surface = Color.White,
            onSurface = Ink,
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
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
        textAlign = TextAlign.End,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun BigButton(text: String, bg: Color = Teal, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
        MenuItem("ابت", "Kenal Huruf", "28 huruf hijaiyah, dengar sebutannya", Color(0xFFE0F2F1), Screen.Letters),
        MenuItem("📖", "Baca Kata", "Huruf jadi suku kata, suku kata jadi kata", Color(0xFFFFE8B3), Screen.Words),
        MenuItem("👂", "Dengar & Tiru", "Audio contoh, ulangi per potongan ayat", Color(0xFFE3F2FD), Screen.ListenRepeat(0)),
        MenuItem("🧠", "Hafalan", "Kata disembunyikan, ayat diingat", Color(0xFFFCE4EC), Screen.Memorize),
        MenuItem("💡", "Paham Makna", "Arti ayat dengan gambar dan amalan", Color(0xFFEDE7F6), Screen.Meaning),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.horizontalGradient(listOf(Teal, Color(0xFF14919B))))
                    .padding(22.dp),
            ) {
                Text("Assalamu'alaikum, Teman Kecil! 👋", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Belajar Al-Qur'an sedikit demi sedikit, setiap hari: dengar, tiru, pahami, lalu amalkan.", color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Chip(text = "⭐ ${store.stars} bintang")
                    Chip(text = "🔤 $knownLetters huruf dikenal")
                }
            }
        }
        if (badges.isNotEmpty()) {
            item {
                Text("🏅 Lencana", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(badges) { b ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(b.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(6.dp))
                                Text(b.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("🎯 Misi Hari Ini", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (doneAyahs == 0) "Mulai dari Al-Fatihah ayat 1: dengar, tiru, lalu tekan \"Aku Bisa!\""
                        else "Kuasai $doneAyahs dari $totalAyahs ayat. Ulangi ayat lama supaya tidak lupa ya!",
                        fontSize = 14.sp, color = GraySoft, lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (doneAyahs.toFloat() / totalAyahs.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                        color = Teal,
                    )
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { navigate(Screen.Path) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🗺️", fontSize = 40.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Peta Petualangan", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("Jelajahi Al-Fatihah dan Juz 30, surah demi surah", fontSize = 13.sp, color = GraySoft)
                    }
                    Text("→", fontSize = 22.sp, color = Teal, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(menu.chunked(2).size) { rowIdx ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                menu.chunked(2)[rowIdx].forEach { item ->
                    MenuCard(item, Modifier.weight(1f)) { navigate(item.target) }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable { navigate(Screen.ParentGate) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("👨‍👩‍👧", fontSize = 26.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Untuk Orang Tua", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Progres, setoran hafalan, batas waktu layar", fontSize = 12.sp, color = GraySoft)
                    }
                    Text("🔒", fontSize = 16.sp)
                }
            }
        }
        item {
            Text(
                "Tanpa iklan • Tanpa akun • QuranAnak v0.2.0",
                color = GraySoft, fontSize = 12.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
        }
    }
}

private data class MenuItem(val emoji: String, val title: String, val desc: String, val bg: Color, val target: Screen)

@Composable
private fun Chip(text: String) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.22f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MenuCard(item: MenuItem, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(150.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = item.bg),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(item.emoji, fontSize = 36.sp, color = TealDark, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(item.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Spacer(Modifier.height(3.dp))
            Text(item.desc, fontSize = 13.sp, color = GraySoft, lineHeight = 18.sp)
        }
    }
}

@Composable
fun PathScreen(store: ProgressStore, onOpenSurah: (Int) -> Unit, onBack: () -> Unit) {
    val completed = store.completedAyahs()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { ScreenHeader("Peta Petualangan", onBack) }
        item {
            Text(
                "Selesaikan semua ayat satu surah untuk membuka surah berikutnya. Tidak perlu cepat — yang penting diulang.",
                color = GraySoft, fontSize = 14.sp, lineHeight = 20.sp,
            )
        }
        items(SURAHS.size) { idx ->
            val surah = SURAHS[idx]
            val done = surahDoneCount(surah, completed)
            val total = surah.ayahs.size
            val finished = done == total
            val unlocked = idx == 0 || surahDone(SURAHS[idx - 1], completed)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = unlocked) { onOpenSurah(idx) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        finished -> Color(0xFFD9F2E3)
                        unlocked -> Color.White
                        else -> Color(0xFFEFEFEF)
                    }
                ),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (unlocked) Teal else GraySoft)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${surah.number}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(surah.nameLatin, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("${surah.nameMeaning} • $done/$total ayat", fontSize = 13.sp, color = GraySoft)
                    }
                    Text(
                        when {
                            finished -> "✅ Selesai"
                            unlocked -> "Buka →"
                            else -> "🔒 Terkunci"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) Teal else GraySoft,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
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
                                .background(if (isPicked && opt == 12) Color(0xFFD9F2E3) else if (isPicked) Color(0xFFFDE8E8) else Cream)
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
                                        .background(if (validated) Color(0xFFD9F2E3) else Cream)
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
                        BigButton("🔈 Pasang Suara Arab (pengaturan TTS)", bg = Color(0xFFF59E0B)) {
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
