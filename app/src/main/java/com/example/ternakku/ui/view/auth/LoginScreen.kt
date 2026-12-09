package com.example.ternakku.ui.view.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.components.AppTextField
import com.example.ternakku.ui.components.BrandMark
import com.example.ternakku.ui.components.DecorativeOrb
import com.example.ternakku.ui.components.DividerLabel
import com.example.ternakku.ui.components.StatusBarAppearance
import com.example.ternakku.ui.components.GradientButton
import com.example.ternakku.ui.theme.BrandGradient
import com.example.ternakku.viewmodel.AuthViewModel

/**
 * Layar login: latar gradien hijau penuh, kartu putih melayang,
 * dan animasi masuk yang halus.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val state = viewModel.uiState

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Latar gelap -> ikon status bar dibuat putih.
    StatusBarAppearance(lightIcons = true)

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) {
            viewModel.consumeNavigation()
            onLoginSuccess()
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(BrandGradient))
        ) {
            // Ornamen lingkaran supaya latar tidak terasa datar.
            DecorativeOrb(size = 240, alpha = 0.05f, modifier = Modifier.padding(start = 230.dp, top = 30.dp))
            DecorativeOrb(size = 150, alpha = 0.06f, modifier = Modifier.padding(start = 20.dp, top = 330.dp))
            DecorativeOrb(size = 90, alpha = 0.08f, modifier = Modifier.padding(start = 300.dp, top = 430.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(64.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { -it / 6 },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BrandMark(size = 76)
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "TernakKU",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Sistem Manajemen Peternakan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(700, delayMillis = 150)) +
                        slideInVertically(tween(700, delayMillis = 150)) { it / 5 },
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 16.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Text(
                                text = "Masuk ke akun",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Kelola katalog ternak dalam satu aplikasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Spacer(Modifier.height(20.dp))

                            AppTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email",
                                placeholder = "nama@ternakku.com",
                                leadingIcon = Icons.Filled.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            )

                            Spacer(Modifier.height(14.dp))

                            AppTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                placeholder = "Minimal 8 karakter",
                                leadingIcon = Icons.Filled.Lock,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailing = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) {
                                                Icons.Filled.VisibilityOff
                                            } else {
                                                Icons.Filled.Visibility
                                            },
                                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                            )

                            Spacer(Modifier.height(22.dp))

                            GradientButton(
                                text = "Masuk",
                                onClick = { viewModel.login(email, password) },
                                loading = state.loading,
                                enabled = email.isNotBlank() && password.isNotBlank(),
                            )

                            Spacer(Modifier.height(20.dp))

                            DividerLabel(text = "atau")

                            Spacer(Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Belum punya akun?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                TextButton(
                                    onClick = onNavigateToRegister,
                                    enabled = !state.loading,
                                ) {
                                    Text(
                                        text = "Daftar sekarang",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.7f))
                    )
                    Text(
                        text = "Data ternak aman dengan autentikasi JWT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
