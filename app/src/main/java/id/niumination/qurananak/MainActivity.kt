// file: MainActivity.kt — entry point QuranAnak (Compose, tanpa dependensi navigasi)
package id.niumination.qurananak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import id.niumination.qurananak.ui.QuranAnakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuranAnakApp()
        }
    }
}
