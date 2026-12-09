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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.components.AppTextField
import com.example.ternakku.ui.components.BrandMark
import com.example.ternakku.ui.components.DecorativeOrb
import com.example.ternakku.ui.components.GradientButton
import com.example.ternakku.ui.components.StatusBarAppearance
import com.example.ternakku.ui.theme.BrandGradient
import com.example.ternakku.viewmodel.AuthViewModel

/**
 * Layar registrasi dengan gaya yang sama seperti login:
 * gradien hijau + kartu putih + animasi masuk.
 */
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val state = viewModel.uiState

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    StatusBarAppearance(lightIcons = true)

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(state.registered) {
        if (state.registered) {
            viewModel.consumeNavigation()
            onRegistered()
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    LaunchedEffect(localError) {
        localError?.let {
            snackbarHostState.showSnackbar(it)
            localError = null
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
            DecorativeOrb(size = 220, alpha = 0.05f, modifier = Modifier.padding(start = 250.dp, top = 40.dp))
            DecorativeOrb(size = 130, alpha = 0.07f, modifier = Modifier.padding(start = 10.dp, top = 400.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                Spacer(Modifier.height(28.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { -it / 6 },
                ) {
                    Column {
                        BrandMark(size = 58)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Buat akun baru",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Satu akun untuk mengelola seluruh katalog ternak.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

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
                            AppTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = "Username",
                                placeholder = "tanpa spasi",
                                leadingIcon = Icons.Filled.Person,
                                supportingText = "Minimal 3 karakter, tanpa spasi",
                                imeAction = ImeAction.Next,
                            )

                            Spacer(Modifier.height(12.dp))

                            AppTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email",
                                placeholder = "nama@ternakku.com",
                                leadingIcon = Icons.Filled.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                            )

                            Spacer(Modifier.height(12.dp))

                            AppTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                supportingText = "Minimal 8 karakter",
                                leadingIcon = Icons.Filled.Lock,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next,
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
                                            contentDescription = "Tampilkan password",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                            )

                            Spacer(Modifier.height(12.dp))

                            AppTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = "Ulangi password",
                                leadingIcon = Icons.Filled.Lock,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                isError = confirmPassword.isNotEmpty() && confirmPassword != password,
                                supportingText = if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                                    "Password belum sama"
                                } else {
                                    null
                                },
                                visualTransformation = PasswordVisualTransformation(),
                            )

                            Spacer(Modifier.height(22.dp))

                            GradientButton(
                                text = "Daftar",
                                onClick = {
                                    if (password != confirmPassword) {
                                        localError = "Password dan ulangi password tidak sama"
                                    } else {
                                        viewModel.register(username, email, password)
                                    }
                                },
                                loading = state.loading,
                                enabled = username.isNotBlank() &&
                                    email.isNotBlank() &&
                                    password.isNotBlank(),
                            )

                            Spacer(Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Sudah punya akun? ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Masuk",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 1.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
