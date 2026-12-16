// file: MainActivity.kt — entry point QuranAnak (Compose, tanpa dependensi navigasi)
package id.niumination.qurananak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.niumination.qurananak.ui.QuranAnakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // targetSdk 36: Android 16 memaksa edge-to-edge; aktifkan eksplisit dan
        // biarkan Compose menangani inset (safeDrawing) di QuranAnakApp.
        enableEdgeToEdge()
        setContent {
            QuranAnakApp()
        }
    }
}
