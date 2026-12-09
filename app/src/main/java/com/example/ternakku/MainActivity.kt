package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.navigation.TernakKUApp
import com.example.ternakku.ui.theme.TernakKUTheme

/**
 * Activity utama. Sengaja dibuat minimal:
 * seluruh tampilan ada di paket ui/, seluruh state ada di paket viewmodel/.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Menyiapkan repository & session satu kali untuk seluruh aplikasi.
        ServiceLocator.init(applicationContext)

        setContent {
            TernakKUTheme {
                TernakKUApp()
            }
        }
    }
}
