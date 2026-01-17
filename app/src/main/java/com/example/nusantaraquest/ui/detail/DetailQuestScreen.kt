package com.example.nusantaraquest.ui.detail

import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
// Import komponen kustom yang Anda buat sebelumnya
import com.example.nusantaraquest.ui.components.SwipeToStartButton

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nusantaraquest.R
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.SessionManager
import com.example.nusantaraquest.ui.components.SimpleAudioPlayer

// Palette Warna (Konsisten dengan HomeScreen)
private val DarkNavy = Color(0xFF1A237E)
private val AmberGold = Color(0xFFFFC107)
private val SurfaceLight = Color(0xFFF8FAFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailQuestScreen(
    navController: NavController,
    questId: Int,
    sessionManager: SessionManager,
    viewModel: DetailViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val isAdmin = sessionManager.isAdmin()
    val quest = viewModel.questDetail

    // LOGIKA TETAP (Tidak diubah)
    val refreshTrigger = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<Boolean>("refresh_stage")
        ?.observeAsState()

    LaunchedEffect(refreshTrigger?.value) {
        if (refreshTrigger?.value == true) {
            viewModel.loadQuestDetail(questId)
            navController.currentBackStackEntry?.savedStateHandle?.remove<Boolean>("refresh_stage")
        }
    }

    LaunchedEffect(questId) {
        viewModel.loadQuestDetail(questId)
        if (!isAdmin) { viewModel.checkQuestStatus(questId) }
    }

    LaunchedEffect(viewModel.startSuccess) {
        if (viewModel.startSuccess) {
            navController.navigate("gameplay_map/$questId")
            viewModel.startSuccess = false
        }
    }

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = { Text(if (isAdmin) "Admin: Misi" else "Detail Misi", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = DarkNavy)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
            ) {
                if (isAdmin) {
                    AdminBottomBar(
                        onEditInfo = { navController.navigate("admin_form_quest/$questId") },
                        onManageStages = { navController.navigate("admin_add_stage/$questId/${viewModel.stagesList.size + 1}") },
                        onManageRewards = { navController.navigate("admin_reward/$questId") }
                    )
                } else {
                    Box(Modifier.padding(16.dp)) {
                        UserBottomBar(
                            isStarting = viewModel.isStarting,
                            status = viewModel.passportStatus,
                            onStart = { viewModel.startAdventure(questId) },
                            onContinue = { navController.navigate("gameplay_map/$questId") },
                            onCompleted = { navController.navigate("profile") }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AmberGold)
            } else if (quest != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 1. HERO HEADER
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(280.dp)) {
                            AsyncImage(
                                model = RetrofitClient.getImageUrl(quest.thumbnail),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Gradient Overlay
                            Box(modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.8f)))
                            ))

                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
                            ) {
                                BadgeInfo(quest.category, AmberGold, DarkNavy)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = quest.title,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    lineHeight = 34.sp
                                )
                            }
                        }
                    }

                    // 2. MISSION SPECS GRID
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            InfoItem(Icons.Default.Timer, "DURASI", "${quest.duration} mnt")
                            InfoItem(Icons.Default.Route, "JARAK", "${quest.distance} km")
                            InfoItem(Icons.Default.Flag, "LEVEL", quest.difficulty)
                        }
                    }

                    // 3. XP REWARD & DESCRIPTION
                    item {
                        Card(
                            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DarkNavy),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Stars, null, tint = AmberGold, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("HADIAH PENYELESAIAN", color = Color.White.copy(0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("${quest.rewardXp} EXPERIENCE POINTS", color = AmberGold, fontSize = 18.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }

                    item {
                        Column(Modifier.padding(horizontal = 20.dp)) {
                            Text("Briefing Misi", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = DarkNavy)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = quest.description,
                                fontSize = 15.sp,
                                color = Color.DarkGray,
                                lineHeight = 22.sp
                            )

                            if (!quest.highlights.isNullOrEmpty()) {
                                Spacer(Modifier.height(16.dp))
                                Surface(
                                    color = AmberGold.copy(0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AmberGold.copy(0.5f))
                                ) {
                                    Text(
                                        text = quest.highlights!!,
                                        modifier = Modifier.padding(16.dp),
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = DarkNavy
                                    )
                                }
                            }
                        }
                    }

                    // 4. ROUTE STAGES
                    item {
                        Text(
                            text = "Rencana Perjalanan (${viewModel.stagesList.size} Pos)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = DarkNavy
                        )
                    }

                    items(viewModel.stagesList) { stage ->
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            StageItemCard(stage = stage, isAdmin = isAdmin, onEdit = {
                                navController.navigate("admin_edit_stage/${stage.stageId}")
                            })
                        }
                    }

                    // 5. TREASURY (REWARDS)
                    item {
                        Text(
                            text = stringResource(R.string.label_rewards_title),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = DarkNavy
                        )
                    }

                    if (viewModel.rewardsList.isEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.label_no_rewards),
                                color = Color.Gray,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    } else {
                        items(viewModel.rewardsList) { reward ->
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                RewardItemCard(reward)
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(30.dp)) }
                }
            }
        }
    }
}

// ==========================================
// SUB-COMPONENTS (Improved Visuals)
// ==========================================

@Composable
fun InfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = DarkNavy.copy(0.05f),
            modifier = Modifier.size(44.dp)
        ) {
            Icon(icon, null, modifier = Modifier.padding(10.dp), tint = DarkNavy)
        }
        Spacer(Modifier.height(8.dp))
        Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Black, color = DarkNavy)
    }
}

@Composable
fun BadgeInfo(text: String, color: Color, textColor: Color) {
    Surface(color = color, shape = RoundedCornerShape(50.dp)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = textColor
        )
    }
}

@Composable
fun StageItemCard(stage: QuestStage, isAdmin: Boolean, onEdit: () -> Unit = {}) {
    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(2.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(DarkNavy, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "${stage.stageSeq}", color = AmberGold, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = stage.locationName ?: "Pos Petualangan", fontWeight = FontWeight.ExtraBold, color = DarkNavy)
                    if (isAdmin) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Edit, "Edit", tint = AmberGold)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "\"${stage.riddleText}\"",
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )

                if (isAdmin) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Text("DATA INTEL (Admin Only):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    Text("📍 ${stage.latitude}, ${stage.longitude}", fontSize = 11.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    if (!stage.correctAnswer.isNullOrEmpty()) Text("🔑 Kunci: ${stage.correctAnswer}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
                }
            }
        }
    }
}

@Composable
fun RewardItemCard(reward: com.example.nusantaraquest.data.model.QuestReward) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.5.dp, AmberGold.copy(0.3f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (reward.type) {
                    "AUDIO" -> Icons.Default.Audiotrack
                    "VOUCHER" -> Icons.Default.ConfirmationNumber
                    else -> Icons.Default.CardGiftcard
                }
                Surface(
                    shape = CircleShape,
                    color = AmberGold,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(icon, null, modifier = Modifier.padding(6.dp), tint = DarkNavy)
                }
                Spacer(Modifier.width(12.dp))
                Text(text = reward.type, fontWeight = FontWeight.Black, color = DarkNavy, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (reward.type == "AUDIO" && !reward.mediaUrl.isNullOrEmpty()) {
                SimpleAudioPlayer(audioUrl = RetrofitClient.getImageUrl(reward.mediaUrl))
            } else {
                Text(
                    text = reward.voucherCode ?: reward.contentText ?: "Hadiah Eksklusif",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Text("Buka hadiah ini setelah menyelesaikan misi.", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AdminBottomBar(onEditInfo: () -> Unit, onManageStages: () -> Unit, onManageRewards: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onEditInfo,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = DarkNavy),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Edit", fontSize = 12.sp)
        }
        Button(
            onClick = onManageStages,
            modifier = Modifier.weight(1.2f),
            colors = ButtonDefaults.buttonColors(containerColor = DarkNavy),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.AddLocationAlt, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Pos", fontSize = 12.sp)
        }
        Button(
            onClick = onManageRewards,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Stars, null, modifier = Modifier.size(18.dp), tint = DarkNavy)
            Spacer(Modifier.width(4.dp))
            Text("Reward", fontSize = 12.sp, color = DarkNavy)
        }
    }
}

@Composable
fun UserBottomBar(
    isStarting: Boolean,
    status: String,
    onStart: () -> Unit,
    onContinue: () -> Unit,
    onCompleted: () -> Unit
) {
    // Definisi palet warna lokal
    val DarkNavy = Color(0xFF1A237E)
    val AmberGold = Color(0xFFFFC107)
    val ProgressOrange = Color(0xFFFB8C00)
    val SuccessGreen = Color(0xFF43A047)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (status) {
            "COMPLETED" -> {
                // Tombol Sukses (Selesai)
                Button(
                    onClick = onCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Icon(Icons.Default.Book, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("LIHAT DI PASPOR", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }

            "IN_PROGRESS" -> {
                // Tombol Lanjutkan (Berjalan)
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProgressOrange)
                ) {
                    Icon(Icons.Default.Map, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("LANJUTKAN MISI", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }

            else -> {
                // State: NOT_STARTED - Menggunakan SwipeToStartButton
                // Memberikan sensasi "Unlock Adventure"
                if (isStarting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(DarkNavy.copy(0.1f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AmberGold, modifier = Modifier.size(24.dp))
                    }
                } else {
                    SwipeToStartButton(
                        text = "GESER UNTUK MULAI",
                        onSwipeComplete = onStart,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}