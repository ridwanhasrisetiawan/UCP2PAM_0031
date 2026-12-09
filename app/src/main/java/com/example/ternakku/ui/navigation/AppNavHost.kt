package com.example.ternakku.ui.navigation

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ServiceLocator
import com.example.ternakku.ui.components.BrandMark
import com.example.ternakku.ui.theme.BrandGradient
import com.example.ternakku.ui.view.auth.LoginScreen
import com.example.ternakku.ui.view.auth.RegisterScreen
import com.example.ternakku.ui.view.hewan.HewanFormScreen
import com.example.ternakku.ui.view.hewan.HewanListScreen
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun TernakKUApp() {
    val navController = rememberNavController()

    // null = masih membaca token dari DataStore (tampilkan splash).
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val token = ServiceLocator.sessionManager.bootstrap()
        startDestination = if (token.isNullOrBlank()) Routes.LOGIN else Routes.HEWAN
    }

    val destination = startDestination
    if (destination == null) {
        BrandSplash()
        return
    }

    // Dibuat SETELAH token dipulihkan, supaya request pertama sudah membawa
    // header Authorization (kalau tidak -> 401 "token tidak ada").
    val hewanViewModel: HewanViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = destination,
        enterTransition = {
            fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 14 }
        },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(260)) },
        popExitTransition = {
            fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 14 }
        },
    ) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // Token baru tersimpan setelah login, jadi daftar harus dimuat ulang.
                    hewanViewModel.load()
                    navController.navigate(Routes.HEWAN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.HEWAN) {
            HewanListScreen(
                viewModel = hewanViewModel,
                onAdd = { navController.navigate(Routes.hewanForm(0)) },
                onEdit = { id -> navController.navigate(Routes.hewanForm(id)) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.hewanFormPattern(),
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { entry ->
            HewanFormScreen(
                hewanId = entry.arguments?.getInt("id") ?: 0,
                onSaved = { hewanViewModel.load() },
                onBack = { navController.popBackStack() },
            )
        }
    }
}

/** Splash singkat: logo berdenyut di atas gradien hijau. */
@Composable
private fun BrandSplash() {
    val transition = rememberInfiniteTransition(label = "splash")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "splashScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(BrandGradient)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }) {
                BrandMark(size = 88)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Menyiapkan data ternak...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f),
            )
            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .size(width = 140.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }
}
