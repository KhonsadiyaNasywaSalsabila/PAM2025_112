package com.example.nusantaraquest.ui.reward

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.ui.components.SimpleAudioPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardInventoryScreen(
    navController: NavController,
    viewModel: RewardViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current

    // Load data saat layar dibuka
    LaunchedEffect(Unit) {
        viewModel.loadMyRewards()
    }

    // State Tab Filter
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Semua", "Voucher", "Audio", "Cerita")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventaris Hadiah", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))) {

            // --- TAB FILTER KATEGORI ---
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- LIST HADIAH ---
            if (viewModel.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (viewModel.unlockedRewards.isEmpty()) {
                EmptyStateReward()
            } else {
                // Filter List sesuai Tab
                val filteredList = when (selectedTab) {
                    1 -> viewModel.unlockedRewards.filter { it.type == "VOUCHER" }
                    2 -> viewModel.unlockedRewards.filter { it.type == "AUDIO" }
                    3 -> viewModel.unlockedRewards.filter { it.type == "STORY" }
                    else -> viewModel.unlockedRewards
                }

                if (filteredList.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Tidak ada item di kategori ini.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredList) { reward ->
                            RewardInventoryCard(reward, context)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RewardInventoryCard(reward: QuestReward, context: Context) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // --- HEADER: ICON, JUDUL, & ASAL QUEST ---
            Row(verticalAlignment = Alignment.Top) {
                // 1. Ikon
                val (icon, color, label) = when (reward.type) {
                    "VOUCHER" -> Triple(Icons.Default.ConfirmationNumber, Color(0xFFEF6C00), "Voucher Kuliner")
                    "AUDIO" -> Triple(Icons.Default.Headphones, Color(0xFF1976D2), "Audio Guide")
                    "STORY" -> Triple(Icons.Default.AutoStories, Color(0xFF6A1B9A), "Cerita Epilog")
                    else -> Triple(Icons.Default.Star, Color.Gray, "Hadiah")
                }

                Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))

                // 2. Judul & Keterangan Asal
                Column {
                    Text(label, fontWeight = FontWeight.Bold, color = color, fontSize = 16.sp)

                    // 👇 PENAMBAHAN KETERANGAN ASAL QUEST
                    if (!reward.questTitle.isNullOrEmpty()) {
                        Text(
                            text = "Didapat dari: ${reward.questTitle}",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontStyle = FontStyle.Italic
                        )
                    } else {
                        Text("Hadiah Spesial", fontSize = 12.sp, color = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- CONTENT BODY SESUAI TIPE ---
            when (reward.type) {
                "VOUCHER" -> {
                    Text("Kode Voucher:", fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = reward.voucherCode ?: "ERROR",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                            letterSpacing = 2.sp
                        )
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Voucher Code", reward.voucherCode)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Kode disalin!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, "Salin", tint = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tunjukkan ke kasir untuk klaim diskon.", fontSize = 11.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                }

                // ... di dalam RewardInventoryCard ...
                "AUDIO" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE3F2FD), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Kenangan Suara Lokasi:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1565C0)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!reward.mediaUrl.isNullOrEmpty()) {
                            // 👇 PERBAIKAN: Gunakan full URL dari RetrofitClient
                            // pastikan RetrofitClient.getImageUrl sudah menghandle http://10.0.2.2:5000/uploads/
                            val fullAudioUrl = com.example.nusantaraquest.data.remote.RetrofitClient.getImageUrl(reward.mediaUrl)

                            SimpleAudioPlayer(audioUrl = fullAudioUrl)
                        } else {
                            Text("Audio file tidak ditemukan.", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }

                "STORY" -> {
                    Text("Kisah Tersembunyi:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = reward.contentText ?: "...",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateReward() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CardGiftcard, null, tint = Color.LightGray, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Belum Ada Hadiah", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 18.sp)
        Text("Selesaikan misi untuk mendapatkan Voucher & Cerita!", fontSize = 14.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}