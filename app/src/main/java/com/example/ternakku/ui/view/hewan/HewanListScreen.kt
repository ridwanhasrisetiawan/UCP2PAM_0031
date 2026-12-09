package com.example.ternakku.ui.view.hewan

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ServiceLocator
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.AppTextField
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ShimmerCard
import com.example.ternakku.ui.components.StatusBarAppearance
import com.example.ternakku.ui.components.StatTile
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.theme.BrandGradient
import com.example.ternakku.util.formatRupiah
import com.example.ternakku.viewmodel.HewanViewModel
import kotlinx.coroutines.launch

/**
 * Layar utama: header gradien berisi sapaan + statistik katalog,
 * kolom pencarian, dan daftar kartu ternak.
 */
@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HewanViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val username by ServiceLocator.sessionManager.usernameFlow.collectAsState(initial = "")

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingDelete by remember { mutableStateOf<Hewan?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Latar atas terang -> ikon status bar gelap.
    StatusBarAppearance(lightIcons = true)

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    val totalHewan = state.items.size
    val totalTersedia = state.items.count { it.status.equals("tersedia", ignoreCase = true) }
    val totalTerjual = totalHewan - totalTersedia
    val totalNilai = state.items.filter { it.status.equals("tersedia", ignoreCase = true) }
        .sumOf { it.harga }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 3.dp,
                ),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = {
                    Text(
                        text = "Tambah",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(BrandGradient)),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 140.dp),
        ) {
            // ---------------- HEADER ----------------
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                        .background(Brush.linearGradient(BrandGradient)),
                ) {
                    Column(
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Pets,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Halo,",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.75f),
                                )
                                Text(
                                    text = username.ifBlank { "Peternak" }.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { viewModel.load() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang", tint = Color.White)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.clickable { showLogoutDialog = true },
                            ) {
                                Text(
                                    text = "Keluar",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Katalog Ternak",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Pantau stok dan harga hewan ternak kamu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile(
                                value = totalHewan.toString(),
                                label = "TOTAL",
                                icon = Icons.Filled.Inventory2,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                value = totalTersedia.toString(),
                                label = "TERSEDIA",
                                icon = Icons.Filled.Pets,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                value = totalTerjual.toString(),
                                label = "TERJUAL",
                                icon = Icons.Filled.Sell,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Nilai stok tersedia · ${formatRupiah(totalNilai)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                }
            }

            // ---------------- PENCARIAN ----------------
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 16.dp),
                ) {
                    AppTextField(
                        value = state.query,
                        onValueChange = viewModel::onQueryChange,
                        label = "Cari ternak",
                        placeholder = "nama, jenis, atau status",
                        leadingIcon = Icons.Filled.Search,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }

            // ---------------- KONDISI: LOADING / KOSONG / ADA DATA ----------------
            when {
                state.loading && state.items.isEmpty() -> {
                    items(3) {
                        ShimmerCard(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }
                }

                state.visibleItems.isEmpty() -> {
                    item {
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)) {
                            if (state.items.isEmpty()) {
                                EmptyState(
                                    icon = Icons.Filled.Pets,
                                    title = "Belum ada ternak",
                                    subtitle = "Tambahkan hewan pertama kamu supaya katalog mulai terisi.",
                                    actionLabel = "Tambah hewan",
                                    onAction = onAdd,
                                )
                            } else {
                                EmptyState(
                                    icon = Icons.Filled.Search,
                                    title = "Tidak ditemukan",
                                    subtitle = "Tidak ada hewan yang cocok dengan \"${state.query}\".",
                                )
                            }
                        }
                    }
                }

                else -> {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 8.dp),
                        ) {
                            Text(
                                text = "DAFTAR TERNAK",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "${state.visibleItems.size} data",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    items(state.visibleItems, key = { it.id }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onEdit = { onEdit(hewan.id) },
                            onDelete = { pendingDelete = hewan },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }

    // ---------------- DIALOG HAPUS ----------------
    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            },
            title = { Text("Hapus data ternak?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "\"${target.nama}\" akan dihapus permanen dari katalog dan database.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Batal") }
            },
        )
    }

    // ---------------- DIALOG LOGOUT ----------------
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Keluar dari akun?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Token akan dihapus dari perangkat. Kamu perlu login lagi untuk mengakses katalog.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        scope.launch {
                            ServiceLocator.authRepository.logout()
                            onLogout()
                        }
                    }
                ) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            },
        )
    }
}

/** Kartu satu hewan: garis aksen status, avatar inisial, harga, dan aksi. */
@Composable
private fun HewanCard(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val available = hewan.status.equals("tersedia", ignoreCase = true)
    val accent = if (available) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    val elevation by animateFloatAsState(
        targetValue = if (available) 3f else 2f,
        animationSpec = tween(400),
        label = "cardElevation",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = elevation.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onEdit),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(96.dp)
                    .background(accent)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = hewan.nama.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(hewan.jenis)
                            hewan.tanggalLahir?.let { append(" · lahir $it") }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRupiah(hewan.harga),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (available) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(status = hewan.status)
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 6.dp),
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Ubah",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
