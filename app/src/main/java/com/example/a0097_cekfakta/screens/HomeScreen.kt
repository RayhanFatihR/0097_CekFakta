package com.example.a0097_cekfakta.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0097_cekfakta.data.local.BookmarkManager
import com.example.a0097_cekfakta.data.remote.ClaimDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateClaim: () -> Unit,
    onNavigateToDetailClaim: (Int) -> Unit,
    onNavigateToBookmark: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToManageCategory: () -> Unit,
    onNavigateToManageUsers: () -> Unit,
    onLogoutSuccess: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
    claimViewModel: ClaimViewModel = viewModel()
) {
    val context = LocalContext.current
    val bookmarkManager = remember { BookmarkManager(context) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val claimUiState by claimViewModel.uiState.collectAsStateWithLifecycle()
    val isAdmin = uiState.role.equals("ADMIN", ignoreCase = true)

    LaunchedEffect(Unit) {
        claimViewModel.loadClaims()
        claimViewModel.loadMyClaims()
    }

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogoutSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CekFakta",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Halo, ${uiState.userName} (${uiState.role})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil"
                        )
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Keluar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreateClaim) {
                Icon(
                    imageVector = Icons.Default.FactCheck,
                    contentDescription = "Ajukan Cek Fakta"
                )
            }
        }
    ) { innerPadding ->
        val displayClaims = if (claimUiState.claims.isNotEmpty()) claimUiState.claims else claimUiState.myClaims

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isAdmin) "Mode Fact-Checker / Admin" else "Mode Pengguna",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isAdmin) {
                                "Kelola kategori berita, pantau klaim masuk, validasi hasil analisis, dan kelola pengguna."
                            } else {
                                "Kirim klaim berita atau pesan berantai untuk dicek faktanya dan simpan edukasi ke bookmark."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                DashboardMenuCard(
                    title = "Ajukan Cek Fakta Baru",
                    subtitle = "Input teks/link berita atau screenshot untuk diperiksa",
                    icon = Icons.Default.FactCheck,
                    onClick = onNavigateToCreateClaim
                )
            }

            item {
                DashboardMenuCard(
                    title = "Bookmark Edukasi",
                    subtitle = "Lihat kembali klaim dan hasil verifikasi tersimpan",
                    icon = Icons.Default.Bookmark,
                    onClick = onNavigateToBookmark
                )
            }

            if (isAdmin) {
                item {
                    Text(
                        text = "Menu Khusus Admin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    DashboardMenuCard(
                        title = "Kelola Kategori Berita",
                        subtitle = "Tambah, ubah, dan hapus kategori topik berita",
                        icon = Icons.Default.Category,
                        onClick = onNavigateToManageCategory
                    )
                }

                item {
                    DashboardMenuCard(
                        title = "Kelola Pengguna",
                        subtitle = "Lihat daftar pengguna terdaftar dan peran akun",
                        icon = Icons.Default.Group,
                        onClick = onNavigateToManageUsers
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Klaim (${displayClaims.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (claimUiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                }
            }

            if (displayClaims.isEmpty()) {
                item {
                    Text(
                        text = if (claimUiState.isLoading) {
                            "Memuat daftar klaim..."
                        } else {
                            "Belum ada klaim berita yang tersimpan atau dikirim."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(displayClaims, key = { it.id ?: it.hashCode() }) { claim ->
                    ClaimItemCard(
                        claim = claim,
                        onItemClick = { claim.id?.let(onNavigateToDetailClaim) },
                        bookmarkManager = bookmarkManager
                    )
                }
            }
        }
    }
}

@Composable
private fun ClaimItemCard(
    claim: ClaimDto,
    onItemClick: () -> Unit,
    bookmarkManager: BookmarkManager
) {
    var isBookmarked by remember(claim.id) { mutableStateOf(bookmarkManager.isBookmarked(claim.id)) }

    Card(
        onClick = onItemClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusText = claim.verdict ?: claim.status ?: "BELUM_TERVERIFIKASI"
                val chipColor = when (statusText.uppercase()) {
                    "FAKTA" -> MaterialTheme.colorScheme.primary
                    "HOAKS" -> MaterialTheme.colorScheme.error
                    "DISINFORMASI" -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = onItemClick,
                        label = { Text(statusText, fontWeight = FontWeight.Bold) },
                        colors = AssistChipDefaults.assistChipColors(labelColor = chipColor)
                    )
                    claim.category?.name?.let { cat ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        isBookmarked = bookmarkManager.toggleBookmark(claim)
                    }
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = claim.title ?: "Tanpa Judul",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val textContent = claim.claimText ?: claim.content ?: claim.description
            if (!textContent.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = textContent,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardMenuCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
