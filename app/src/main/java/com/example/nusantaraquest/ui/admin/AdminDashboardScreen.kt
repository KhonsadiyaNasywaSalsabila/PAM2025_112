package com.example.nusantaraquest.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    sessionManager: SessionManager,
    viewModel: AdminViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current

    // 1. Fetch Data Saat Layar Dibuka
    LaunchedEffect(Unit) {
        viewModel.fetchQuests()
    }

    // 2. Handle Toast Error
    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.errorMessage = null
        }
    }

    // 3. Handle Toast Sukses
    LaunchedEffect(viewModel.successMessage) {
        viewModel.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.successMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5F5),
                    titleContentColor = Color.Black
                ),
                actions = {
                    // Tombol Refresh
                    IconButton(onClick = { viewModel.fetchQuests() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.Black)
                    }
                    // Tombol Logout
                    IconButton(onClick = {
                        sessionManager.clearSession()
                        navController.navigate("login") {
                            popUpTo("admin_dashboard") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.Red)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("admin_form_quest/0") },
                containerColor = Color(0xFF10B981), // Warna Hijau
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Quest")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)) // Background abu-abu muda
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Daftar Misi Aktif (${viewModel.questList.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Render List
                    items(viewModel.questList) { quest ->
                        AdminQuestItem(
                            quest = quest,
                            onDelete = {
                                // Memastikan ID tidak null/0 sebelum hapus
                                if (quest.id != 0) viewModel.deleteQuest(quest.id)
                            },
                            onClick = {
                                // Navigasi ke Detail (Manage Stage)
                                navController.navigate("detail_quest/${quest.id}")
                            },
                            onEditClick = {
                                // 👇 Klik Pensil -> Ke Detail juga (Pusat Edit Info, Stage, & Hadiah)
                                navController.navigate("detail_quest/${quest.id}")
                            }
                        )
                    }
                }
            }

            // Tampilan jika Kosong
            if (!viewModel.isLoading && viewModel.questList.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Belum ada quest dibuat.", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun AdminQuestItem(
    quest: Quest,
    onDelete: () -> Unit,
    onClick: () -> Unit,     // Klik Card (bisa ke detail)
    onEditClick: () -> Unit  // 👈 1. PARAMETER DIGANTI JADI EDIT
) {
    // Logic URL Gambar (Emulator Support)
    val baseUrl = "http://10.0.2.2:5000/uploads/"
    val imageUrl = if (quest.thumbnail?.startsWith("http") == true) {
        quest.thumbnail
    } else {
        "$baseUrl${quest.thumbnail}"
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // 1. Gambar Thumbnail (Kiri)
            AsyncImage(
                model = imageUrl,
                contentDescription = "Thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .background(Color.LightGray)
            )

            // 2. Informasi Text (Tengah)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Judul
                Column {
                    Text(
                        text = quest.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Baris Info: Kategori | Jarak | Durasi
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = quest.category,
                            fontSize = 11.sp,
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.Medium
                        )
                        Text(" • ", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "${quest.distance} km",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Text(" • ", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "${quest.duration} min",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Baris Bawah: Badges (Difficulty & XP)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Badge Difficulty
                    Surface(
                        color = if (quest.difficulty == "EASY") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = quest.difficulty,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (quest.difficulty == "EASY") Color(0xFF2E7D32) else Color(0xFFC62828),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Badge XP
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${quest.rewardXp} XP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57F17)
                    )
                }
            }

            // 3. Tombol Aksi (Kanan)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tombol EDIT (Pensil) ✏️
                // Mengarahkan ke DetailQuestScreen (Hub Edit)
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit, // 👈 GANTI JADI EDIT
                        contentDescription = "Edit Quest",
                        tint = Color(0xFF1976D2) // Warna Biru
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tombol HAPUS (Merah) 🗑️
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = Color(0xFFEF5350)
                    )
                }
            }
        }
    }
}