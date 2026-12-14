// file: QuranAnakApp.kt — navigasi fondasi, beranda anak, dan modul orang tua.
package id.niumination.qurananak.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.niumination.qurananak.audio.TtsHelper
import id.niumination.qurananak.data.LETTERS
import id.niumination.qurananak.data.ProgressStore
import id.niumination.qurananak.data.SURAHS

val Teal = Color(0xFF0F766E)
val TealDark = Color(0xFF0B5A54)
val Cream = Color(0xFFFFF7E6)
val AmberSoft = Color(0xFFFFE8B3)
val Ink = Color(0xFF1F2937)
val GraySoft = Color(0xFF6B7280)

sealed interface Screen {
    data object Home : Screen
    data object Letters : Screen
    data class LetterDetail(val index: Int) : Screen
    data object Words : Screen
    data object ListenRepeat : Screen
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
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var progressVersion by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { tts.shutdown() }
    }
    LaunchedEffect(Unit) { store.bumpSession() }

    val onProgress: () -> Unit = { progressVersion++ }
    fun backTarget(from: Screen): Screen = when (from) {
        is Screen.LetterDetail -> Screen.Letters
        Screen.Parent -> Screen.ParentGate
        else -> Screen.Home
    }
    BackHandler(enabled = screen != Screen.Home) {
        screen = backTarget(screen)
    }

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
            // progressVersion dibaca agar layar ikut berubah setelah progres ditulis.
            @Suppress("UNUSED_EXPRESSION")
            progressVersion
            when (val s = screen) {
                Screen.Home -> HomeScreen(store) { screen = it }
                Screen.Letters -> LettersScreen(store, onOpen = { screen = Screen.LetterDetail(it) }, onBack = { screen = Screen.Home })
                is Screen.LetterDetail -> LetterDetailScreen(
                    index = s.index, store = store, tts = tts,
                    onBack = { screen = Screen.Letters },
                    onOpen = { screen = Screen.LetterDetail(it) },
                    onProgress = onProgress,
                )
                Screen.Words -> WordsScreen(tts, onBack = { screen = Screen.Home })
                Screen.ListenRepeat -> ListenRepeatScreen(store, tts, onBack = { screen = Screen.Home }, onProgress = onProgress)
                Screen.Memorize -> MemorizeScreen(store, tts, onBack = { screen = Screen.Home })
                Screen.Meaning -> MeaningScreen(store, onBack = { screen = Screen.Home }, onProgress = onProgress)
                Screen.ParentGate -> ParentGateScreen(onPass = { screen = Screen.Parent }, onBack = { screen = Screen.Home })
                Screen.Parent -> ParentScreen(store, onBack = { screen = Screen.Home }, onProgress = onProgress)
            }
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

@Composable
private fun HomeScreen(store: ProgressStore, navigate: (Screen) -> Unit) {
    val totalAyahs = SURAHS.sumOf { it.ayahs.size }
    val doneAyahs = store.completedAyahs().size
    val knownLetters = store.knownLetters().size
    val menu = listOf(
        MenuItem("ابت", "Kenal Huruf", "28 huruf hijaiyah, dengar sebutannya", Color(0xFFE0F2F1), Screen.Letters),
        MenuItem("📖", "Baca Kata", "Huruf jadi suku kata, suku kata jadi kata", Color(0xFFFFE8B3), Screen.Words),
        MenuItem("👂", "Dengar & Tiru", "Satu ayat kecil-kecil, ulangi bersama", Color(0xFFE3F2FD), Screen.ListenRepeat),
        MenuItem("🧠", "Hafalan", "Kata disembunyikan, ayat diingat", Color(0xFFFCE4EC), Screen.Memorize),
        MenuItem("💡", "Paham Makna", "Arti ayat dengan gambar dan amalan", Color(0xFFEDE7F6), Screen.Meaning),
        MenuItem("👨‍👩‍👧", "Untuk Orang Tua", "Panduan mendampingi & progres", Color(0xFFF1F8E9), Screen.ParentGate),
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
                Text("Yuk belajar membaca, menghafal, dan memahami Al-Qur'an — sedikit demi sedikit, setiap hari.", color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Chip(text = "⭐ ${store.stars} bintang")
                    Chip(text = "🔤 $knownLetters huruf dikenal")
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
        items(menu.chunked(2).size) { rowIdx ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                menu.chunked(2)[rowIdx].forEach { item ->
                    MenuCard(item, Modifier.weight(1f)) { navigate(item.target) }
                }
            }
        }
        item {
            Text(
                "Tanpa iklan • Tanpa internet • Suara contoh dibaca perangkat • QuranAnak v0.1.0 fondasi",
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
private fun ParentScreen(store: ProgressStore, onBack: () -> Unit, onProgress: () -> Unit) {
    var confirmReset by remember { mutableStateOf(false) }
    val totalAyahs = SURAHS.sumOf { it.ayahs.size }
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
                StatCard("📖", "${store.completedAyahs().size}/$totalAyahs", "ayat dikuasai", Modifier.weight(1f))
                StatCard("🎧", "${store.sessions}", "sesi belajar", Modifier.weight(1f))
            }
        }
        item { GuideCard("Cara mendampingi 10 menit setiap hari", listOf(
            "Duduk bersama anak, bukan sekadar memberi HP.",
            "Tahap urut: kenal huruf → suku kata & kata → Bismillah dan surah pendek → dengar & tiru → paham makna → ulangi hafalan lama.",
            "Bagi ayat menjadi potongan kecil. Anak mendengar contoh, meniru, lalu Ayah/Bunda menguatkan yang sudah benar.",
            "Betulkan dengan lembut: \"Bagus, coba lagi pelan-pelan ya — bunyinya seperti ini.\" Hindari membentak atau membandingkan anak.",
            "Ulangi ayat lama setiap hari sedikit-sedikit; berhenti sebelum anak lelah dan bosan.",
            "Beri bintang/selamat secukupnya. Hadiah kecil boleh, tekanan dan lomba berlebihan jangan.",
        )) }
        item { GuideCard("Mengulang makna di rumah", listOf(
            "Tunjukkan benda nyata: amati langit dan bumi saat membahas Ar-Rahman/Khalq; tunjuk bulan saat membahas qamar.",
            "Tutup setiap modul dengan satu amalan kecil sesuai ayat, misalnya bersyukur, berbagi, atau berdoa.",
            "Tanya satu hal sederhana: \"Ayat ini mengajarkan kita apa?\" Anak usia 5–6 tahun umumnya mulai memahami penjelasan makna yang konkret.",
        )) }
        item { GuideCard("Catatan kejujuran produk (v0.1 fondasi)", listOf(
            "Makna ayat disederhanakan untuk anak berdasarkan terjemahan Kemenag RI — wajib diperiksa guru/ustaz sebelum rilis publik.",
            "Teks mushaf memakai tulisan standar — wajib proofreading huruf demi huruf terhadap mushaf cetak sebelum rilis.",
            "Suara v0.1 adalah text-to-speech perangkat, BUKAN bacaan qari. Tahap berikut: rekaman qari manusia terkurasi per ayat.",
            "Aplikasi menjual pembelajaran/langganan, bukan menjual bacaan Al-Qur'an. Niat dan adab belajar dijaga di setiap layar.",
        )) }
        item { GuideCard("Privasi anak", listOf(
            "v0.1: tanpa iklan, tanpa izin internet, tanpa akun, tanpa server. Progres tersimpan hanya di HP ini.",
            "Data anak tidak dikumpulkan. Nama lengkap anak tidak diminta.",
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
