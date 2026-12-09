package com.example.ternakku.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Mengatur warna ikon status bar supaya kontras dengan latar di belakangnya.
 * lightIcons = true  -> ikon putih  (dipakai di layar bergradien gelap)
 * lightIcons = false -> ikon gelap  (dipakai di layar berlatar terang)
 */
@Composable
fun StatusBarAppearance(lightIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !lightIcons
        }
    }
}
