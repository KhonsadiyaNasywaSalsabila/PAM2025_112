package com.example.nusantaraquest.ui.profile

import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.SessionManager
import com.google.gson.Gson
import java.net.URLEncoder
import androidx.compose.runtime.getValue // 👈 PENTING: Agar kata 'by' dikenali
import androidx.compose.runtime.mutableStateOf // Untuk fallback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    sessionManager: SessionManager,
    viewModel: ProfileViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    // 1. Load Data Awal
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // 2. Logic Auto-Refresh saat kembali dari Edit Profile
    // Kita cek apakah ada sinyal 'refresh_profile' dari halaman sebelumnya
    val currentBackStackEntry = navController.currentBackStackEntry
    val savedStateHandle = currentBackStackEntry?.savedStateHandle
    val shouldRefresh by savedStateHandle?.getLiveData<Boolean>("refresh_profile")
        ?.observeAsState(initial = false)
        ?: mutableStateOf(false)

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh == true) {
            viewModel.loadProfile() // Reload data terbaru dari server
            savedStateHandle?.remove<Boolean>("refresh_profile") // Hapus sinyal agar tidak loop
        }
    }

    val user = viewModel.user

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paspor Petualang", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Keluar", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (viewModel.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .background(Color(0xFFF5F5F5))
            ) {
                // ==============================
                // 1. HEADER USER (Avatar & Info)
                // ==============================
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // AVATAR
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .border(2.dp, Color(0xFF1976D2), CircleShape)
                            .padding(4.dp)
                    ) {
                        val imageUrl = user?.profileImage?.let { RetrofitClient.getImageUrl(it) }

                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color.LightGray),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // NAMA & TOMBOL EDIT
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = user?.fullName ?: "Petualang",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // TOMBOL EDIT PROFIL (BARU)
                        IconButton(
                            onClick = {
                                if (user != null) {
                                    // Serialize User ke JSON untuk dikirim ke Edit Screen
                                    val gson = Gson()
                                    val userJson = gson.toJson(user)
                                    // Encode agar karakter spesial (spasi, dll) aman di URL
                                    val encodedJson = URLEncoder.encode(userJson, "UTF-8")
                                    navController.navigate("edit_profile/$encodedJson")
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profil", tint = Color.Gray)
                        }
                    }

                    Text(
                        text = user?.email ?: "",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // LEVEL CARD
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Level ${viewModel.currentLevel}", fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                                Text("${user?.totalXp ?: 0} XP", fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { viewModel.progressToNextLevel },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF1565C0),
                                trackColor = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${viewModel.xpToNextLevel} XP lagi naik level!",
                                fontSize = 11.sp,
                                color = Color(0xFF546E7A)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ==========================================
                // 2. TOMBOL INVENTARIS HADIAH
                // ==========================================
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { navController.navigate("reward_inventory") },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color(0xFFEF6C00),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hadiah Saya",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "Lihat Voucher & Cerita yang didapat",
                                fontSize = 12.sp,
                                color = Color(0xFFEF6C00)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFEF6C00)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ==============================
                // 3. KOLEKSI STEMPEL (GRID)
                // ==============================
                Text(
                    text = "Koleksi Stempel (${viewModel.completedPassports.size})",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (viewModel.completedPassports.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(horizontal = 16.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada misi yang diselesaikan.", color = Color.Gray)
                    }
                } else {
                    val gridHeight = (viewModel.completedPassports.size / 3 + 1) * 120

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(gridHeight.dp.coerceAtLeast(120.dp)),
                        userScrollEnabled = false
                    ) {
                        items(items = viewModel.completedPassports) { quest ->
                            StampItem(quest)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

// ==========================================
// COMPONENT: STAMP ITEM
// ==========================================
@Composable
fun StampItem(quest: Quest) {
    Card(
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        modifier = Modifier.aspectRatio(1f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // LOGIKA PILIH GAMBAR: StampUrl (Prioritas) -> Thumbnail (Fallback)
            val imageUrl = if (!quest.stampUrl.isNullOrEmpty()) {
                quest.stampUrl // Pakai Stempel
            } else {
                quest.thumbnail // Pakai Foto Lokasi
            }

            // Tentukan Scale Type
            val scaleType = if (!quest.stampUrl.isNullOrEmpty()) {
                ContentScale.Fit // Stamp = Fit
            } else {
                ContentScale.Crop // Foto = Crop
            }

            // Tentukan Border
            val borderModifier = if (!quest.stampUrl.isNullOrEmpty()) {
                Modifier
            } else {
                Modifier.border(1.dp, Color(0xFF43A047), CircleShape)
            }

            AsyncImage(
                model = RetrofitClient.getImageUrl(imageUrl),
                contentDescription = "Stamp Quest",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .then(borderModifier),
                contentScale = scaleType
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = quest.title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF2E7D32),
                maxLines = 2,
                lineHeight = 11.sp
            )

            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .background(Color(0xFFC8E6C9), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text("SELESAI", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            }
        }
    }
}