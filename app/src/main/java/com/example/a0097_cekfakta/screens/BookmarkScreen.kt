package com.example.a0097_cekfakta.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a0097_cekfakta.data.local.BookmarkManager
import com.example.a0097_cekfakta.data.remote.ClaimDto
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetailClaim: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val bookmarkManager = remember { BookmarkManager(context) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var bookmarks by remember { mutableStateOf<List<ClaimDto>>(emptyList()) }

    fun refreshBookmarks() {
        isLoading = true
        errorMessage = null
        try {
            bookmarks = bookmarkManager.getBookmarks()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            errorMessage = e.localizedMessage ?: "Gagal memuat bookmark"
        }
    }

    LaunchedEffect(Unit) {
        delay(200)
        refreshBookmarks()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bookmark Edukasi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage ?: "Terjadi kesalahan",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { refreshBookmarks() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
                bookmarks.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada klaim edukasi yang di-bookmark.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(bookmarks, key = { it.id ?: it.hashCode() }) { item ->
                            Card(
                                onClick = { item.id?.let(onNavigateToDetailClaim) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val statusText = item.verdict ?: item.status ?: "BELUM_TERVERIFIKASI"
                                        val chipColor = when (statusText.uppercase()) {
                                            "FAKTA" -> MaterialTheme.colorScheme.primary
                                            "HOAKS" -> MaterialTheme.colorScheme.error
                                            "DISINFORMASI" -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                        AssistChip(
                                            onClick = { item.id?.let(onNavigateToDetailClaim) },
                                            label = { Text(statusText, fontWeight = FontWeight.Bold) },
                                            colors = AssistChipDefaults.assistChipColors(labelColor = chipColor)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = item.title ?: "Tanpa Judul",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        item.category?.name?.let { cat ->
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = cat,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            bookmarkManager.removeBookmark(item.id)
                                            refreshBookmarks()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkRemove,
                                            contentDescription = "Hapus Bookmark",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
