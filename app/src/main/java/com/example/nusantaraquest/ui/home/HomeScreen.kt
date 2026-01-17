package com.example.nusantaraquest.ui.home

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nusantaraquest.R
import com.example.nusantaraquest.data.model.Quest
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.SessionManager

// Definisi Palet Warna Nusantara
private val DarkNavy = Color(0xFF1A237E)
private val AmberGold = Color(0xFFFFC107)
private val NightPurple = Color(0xFFD500F9)
private val GlassWhite = Color(0xFFFFFFFF).copy(alpha = 0.1f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    sessionManager: SessionManager,
    viewModel: HomeViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current
    val userName = viewModel.currentUser?.fullName ?: sessionManager.getUserName() ?: "Petualang"
    val isNight = viewModel.isNightModeActive

    var showNightWarning by remember { mutableStateOf(false) }
    var selectedQuestId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- 1. BACKGROUND WATERMARK (BATIK) ---
        Image(
            painter = painterResource(id = R.drawable.batik), // Pastikan file ada di drawable
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.05f,
            contentScale = ContentScale.FillBounds
        )

        Scaffold(
            containerColor = Color.Transparent, // Agar background Box terlihat
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = if (isNight) DarkNavy.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier.blur(if (isNight) 0.dp else 0.dp), // Opsional: efek blur bar
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "NusantaraQuest",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isNight) AmberGold else DarkNavy
                            )
                            Text("Halo, $userName! 👋", fontSize = 12.sp, color = Color.Gray)
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("profile") }) {
                            val img = viewModel.currentUser?.profileImage
                            if (!img.isNullOrEmpty()) {
                                AsyncImage(
                                    model = RetrofitClient.getImageUrl(img),
                                    contentDescription = "Profile",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, AmberGold, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.AccountCircle, null, Modifier.size(36.dp), tint = AmberGold)
                            }
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Banner Kala Malam (Glassmorphism)
                item {
                    KalaMalamBanner(
                        isActive = isNight,
                        title = viewModel.greetingText,
                        subtitle = viewModel.subGreetingText
                    )
                }

                // 2. Bar Pencarian (Explorer's Input)
                item {
                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        placeholder = { Text("Cari rute, kota, atau misteri...") },
                        leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null, tint = AmberGold) },
                        trailingIcon = {
                            if (viewModel.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = if (isNight) Color.Black.copy(0.3f) else Color.White,
                            unfocusedContainerColor = if (isNight) Color.Black.copy(0.2f) else Color.White,
                            focusedBorderColor = AmberGold,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }

                // 3. Filter Kategori (Radar Chips)
                item {
                    Text("Radar Kategori", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = if (isNight) AmberGold else DarkNavy)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(viewModel.categories) { category ->
                            FilterChip(
                                selected = viewModel.selectedCategory == category,
                                onClick = { viewModel.selectedCategory = category },
                                label = { Text(category, fontWeight = FontWeight.Bold) },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberGold,
                                    selectedLabelColor = DarkNavy
                                ),
                                leadingIcon = if (viewModel.selectedCategory == category) {
                                    { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                } else null
                            )
                        }
                    }
                }

                // 4. Daftar Misi
                item {
                    Text("Misi Tersedia", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = if (isNight) Color.White else DarkNavy)
                }

                if (viewModel.filteredQuests.isEmpty() && !viewModel.isLoading) {
                    item {
                        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                            Text("Tidak ada misi ditemukan di radar.", color = Color.Gray)
                        }
                    }
                }

                items(viewModel.filteredQuests) { quest ->
                    val isDone = viewModel.completedQuestIds.contains(quest.id)
                    QuestItem(
                        quest = quest,
                        isCompleted = isDone,
                        isNightMode = isNight,
                        onClick = {
                            if (quest.category == "MYSTERY") {
                                selectedQuestId = quest.id
                                showNightWarning = true
                            } else {
                                navController.navigate("detail_quest/${quest.id}")
                            }
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // Efek Vignette Saat Malam
        if (isNight) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)),
                            radius = 1500f
                        )
                    )
            )
        }

        if (viewModel.isLoading) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(0.3f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AmberGold)
            }
        }
    }

    // Dialog Peringatan Misi Misteri (Kustom Nusantara Style)
    if (showNightWarning && selectedQuestId != null) {
        AlertDialog(
            onDismissRequest = { showNightWarning = false },
            containerColor = DarkNavy,
            title = { Text("⚠️ Peringatan Keamanan", color = AmberGold, fontWeight = FontWeight.Bold) },
            text = { Text("Misi Misteri sangat menantang di malam hari. Pastikan Anda membawa obor (senter) dan teman perjalanan.", color = Color.White) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                    onClick = {
                        showNightWarning = false
                        navController.navigate("detail_quest/$selectedQuestId")
                    }
                ) { Text("Lanjut Jelajah", color = DarkNavy, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNightWarning = false }) { Text("Batal", color = Color.Gray) }
            }
        )
    }
}

@Composable
fun KalaMalamBanner(isActive: Boolean, title: String, subtitle: String) {
    val gradient = if (isActive) {
        Brush.horizontalGradient(listOf(Color(0xFF1A237E), Color(0xFF4A148C)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF1E88E5), Color(0xFF4FC3F7)))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .background(gradient)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White.copy(0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Default.NightsStay else Icons.Default.WbSunny,
                    contentDescription = null,
                    tint = if (isActive) AmberGold else Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 16.sp)
                Text(text = subtitle, fontSize = 12.sp, color = Color.White.copy(0.8f))
            }
        }
    }
}

@Composable
fun QuestItem(quest: Quest, isCompleted: Boolean, isNightMode: Boolean, onClick: () -> Unit) {
    // Animasi Denyut (Pulse) untuk Misi Misteri di Malam Hari
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val shadowRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isNightMode && quest.category == "MYSTERY") 15f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "shadow"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .shadow(
                elevation = shadowRadius.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = NightPurple
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box {
            AsyncImage(
                model = RetrofitClient.getImageUrl(quest.thumbnail),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Kedalaman Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(0.9f)),
                            startY = 250f
                        )
                    )
            )

            // Lencana XP (Explorer's Badge)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                color = AmberGold,
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Stars, null, modifier = Modifier.size(16.dp), tint = DarkNavy)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "+${quest.rewardXp} XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkNavy
                    )
                }
            }

            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Verified, null, modifier = Modifier.size(48.dp), tint = AmberGold)
                        Text("TERJELAJAHI", color = AmberGold, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                }
            }

            // Detail Teks (Bottom)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    text = quest.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp), tint = AmberGold)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${quest.startLocationName ?: "Lokasi"} • ${quest.distance} km",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}