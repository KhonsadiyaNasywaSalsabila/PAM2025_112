package com.example.nusantaraquest.ui.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.data.model.QuestReward
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.FileUtils // Pastikan Anda memiliki Utility ini
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRewardScreen(
    navController: NavController,
    questId: Int,
    viewModel: AdminRewardViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    val context = LocalContext.current

    // 1. Definisi Tipe Hadiah
    val rewardTypes = listOf("STORY", "AUDIO", "VOUCHER")

    // 2. State Form Input
    var selectedType by remember { mutableStateOf(rewardTypes[0]) }
    var expandedType by remember { mutableStateOf(false) }

    // State untuk masing-masing field
    var contentText by remember { mutableStateOf("") } // STORY
    var voucherCode by remember { mutableStateOf("") } // VOUCHER

    // State untuk AUDIO (File Picker)
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioFile by remember { mutableStateOf<File?>(null) }

    // Launcher Galeri/File (Filter Audio)
    val audioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedAudioUri = it
            // Konversi Uri ke File agar bisa dikirim ke Server
            selectedAudioFile = FileUtils.getFileFromUri(context, it)
        }
    }

    // Load Data Awal
    LaunchedEffect(questId) {
        viewModel.loadRewards(questId)
    }

    // Handle Toast Feedback & Reset
    LaunchedEffect(viewModel.successMessage, viewModel.errorMessage) {
        viewModel.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()

            // Reset Form setelah sukses
            contentText = ""
            voucherCode = ""
            selectedAudioUri = null
            selectedAudioFile = null

            viewModel.successMessage = null
        }
        viewModel.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.errorMessage = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Hadiah Quest #$questId") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // --- BAGIAN 1: FORM TAMBAH HADIAH ---
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tambah Hadiah Baru", fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                    Spacer(modifier = Modifier.height(8.dp))

                    // DROPDOWN TIPE
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipe Hadiah") },
                            trailingIcon = {
                                IconButton(onClick = { expandedType = true }) {
                                    Icon(Icons.Filled.ArrowDropDown, null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = expandedType,
                            onDismissRequest = { expandedType = false }
                        ) {
                            rewardTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        selectedType = type
                                        expandedType = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // INPUT DINAMIS BERDASARKAN TIPE
                    when (selectedType) {
                        "STORY" -> {
                            OutlinedTextField(
                                value = contentText,
                                onValueChange = { contentText = it },
                                label = { Text("Isi Cerita / Sejarah Singkat") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                        }
                        "VOUCHER" -> {
                            OutlinedTextField(
                                value = voucherCode,
                                onValueChange = { voucherCode = it },
                                label = { Text("Kode Voucher (Contoh: DISC50)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        "AUDIO" -> {
                            // UI UNTUK UPLOAD FILE
                            Column {
                                Text("Upload File Audio (MP3)", fontSize = 12.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = { audioLauncher.launch("*/*") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Pilih File")
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Tampilkan status file
                                    if (selectedAudioFile != null) {
                                        Column {
                                            Text(
                                                text = "File Terpilih:",
                                                fontSize = 10.sp,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = selectedAudioFile?.name ?: "audio.mp3",
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2E7D32),
                                                maxLines = 1
                                            )
                                        }
                                    } else {
                                        Text("Belum ada file dipilih", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // TOMBOL SIMPAN
                    Button(
                        onClick = {
                            // Validasi Input
                            val isValid = when (selectedType) {
                                "STORY" -> contentText.isNotEmpty()
                                "VOUCHER" -> voucherCode.isNotEmpty()
                                "AUDIO" -> selectedAudioFile != null // Validasi File
                                else -> false
                            }

                            if (isValid) {
                                // Kirim ke ViewModel
                                viewModel.addReward(
                                    questId = questId,
                                    type = selectedType,
                                    contentText = if (selectedType == "STORY") contentText else null,
                                    voucherCode = if (selectedType == "VOUCHER") voucherCode else null,
                                    audioFile = if (selectedType == "AUDIO") selectedAudioFile else null // Kirim File
                                )
                            } else {
                                val msg = if(selectedType == "AUDIO") "Pilih file audio dulu!" else "Mohon lengkapi isian!"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        enabled = !viewModel.isLoading
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Filled.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Simpan Hadiah")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Divider()
            Spacer(modifier = Modifier.height(10.dp))

            // --- BAGIAN 2: LIST HADIAH ---
            Text("Daftar Hadiah Tersedia:", fontWeight = FontWeight.Bold)

            if (viewModel.rewards.isEmpty() && !viewModel.isLoading) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Info, null, tint = Color.Gray)
                    Text("Belum ada hadiah untuk quest ini.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(viewModel.rewards) { reward ->
                        RewardItemCard(reward, onDelete = {
                            viewModel.deleteReward(questId, reward.rewardId)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun RewardItemCard(reward: QuestReward, onDelete: () -> Unit) {
    // Tentukan Ikon & Warna
    val (icon, color, label) = when (reward.type) {
        "VOUCHER" -> Triple(Icons.Filled.ShoppingCart, Color(0xFFFFF3E0), "Voucher")
        "AUDIO" -> Triple(Icons.Filled.PlayArrow, Color(0xFFE0F2F1), "Audio Guide")
        else -> Triple(Icons.Filled.Info, Color(0xFFE8EAF6), "Cerita") // STORY
    }

    // Tentukan Teks Isi
    val displayText = when (reward.type) {
        "VOUCHER" -> "Kode: ${reward.voucherCode}"
        "AUDIO" -> "File Audio Tersedia" // Tampilkan ini karena URL mungkin panjang
        else -> reward.contentText ?: "-"
    }

    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Bulat
            Surface(
                shape = RoundedCornerShape(50),
                color = color,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = Color.Black.copy(alpha = 0.7f))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Teks Info
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = displayText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 2
                )
            }

            // Tombol Hapus
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color.Red)
            }
        }
    }
}