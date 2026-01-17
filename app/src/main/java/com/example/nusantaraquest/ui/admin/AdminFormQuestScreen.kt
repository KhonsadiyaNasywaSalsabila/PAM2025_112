package com.example.nusantaraquest.ui.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nusantaraquest.data.remote.RetrofitClient
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.FileUtils
import com.example.nusantaraquest.utils.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminFormQuestScreen(
    navController: NavController,
    questId: Int, // 0 = CREATE, >0 = EDIT
    sessionManager: SessionManager,
    viewModel: AdminViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current
    val isEditMode = questId != 0

    // 1. INISIALISASI DATA (Hanya sekali saat masuk screen)
    LaunchedEffect(questId) {
        if (isEditMode) {
            viewModel.loadQuestForEdit(questId)
        } else {
            viewModel.resetQuestForm()
        }
    }

    // Handle Toast Feedback
    LaunchedEffect(viewModel.errorMessage, viewModel.successMessage) {
        viewModel.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.errorMessage = null
        }
        viewModel.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.successMessage = null
        }
    }

    // ==========================================
    // 2. IMAGE PICKERS (LAUNCHERS)
    // ==========================================

    // Launcher 1: THUMBNAIL (Foto Sampul)
    val thumbnailLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Simpan File ke ViewModel (Thumbnail)
            viewModel.selectedImageFile = FileUtils.getFileFromUri(context, it)
        }
    }

    // Launcher 2: STAMP (Ikon Stempel) - BARU
    val stampLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Simpan File ke ViewModel (Stamp)
            viewModel.selectedStampFile = FileUtils.getFileFromUri(context, it)
        }
    }

    // 3. FUNGSI SUBMIT
    fun attemptSubmit() {
        if (viewModel.titleInput.isBlank() || viewModel.descInput.isBlank()) {
            Toast.makeText(context, "Judul dan Deskripsi wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        // Validasi Thumbnail Wajib (Stamp Opsional, jadi tidak perlu dicek)
        if (!isEditMode && viewModel.selectedImageFile == null) {
            Toast.makeText(context, "Thumbnail wajib diupload untuk quest baru!", Toast.LENGTH_SHORT).show()
            return
        }

        // Panggil fungsi submit di ViewModel
        viewModel.submitQuest(isEditMode, questId) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (isEditMode) "Edit Misi" else "Buat Misi Baru", fontWeight = FontWeight.Bold)
                        if (isEditMode) Text("ID #$questId", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Button(
                onClick = { attemptSubmit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEditMode) Color(0xFFFFA000) else Color(0xFF10B981)
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(if (isEditMode) Icons.Default.Save else Icons.Default.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEditMode) "SIMPAN PERUBAHAN" else "TERBITKAN MISI", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ==========================================
            // BAGIAN 1: INFORMASI DASAR
            // ==========================================
            SectionHeader("Informasi Dasar", Icons.Default.Info, Color(0xFF2196F3))

            CustomTextField(
                value = viewModel.titleInput,
                onValueChange = { viewModel.titleInput = it },
                label = "Judul Quest *"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }
                    CustomDropdown(
                        label = "Kategori",
                        value = viewModel.categoryInput,
                        expanded = expanded,
                        onExpandChange = { expanded = it },
                        options = listOf("HISTORY", "CULINARY", "MYSTERY", "NATURE"),
                        onOptionSelected = { viewModel.categoryInput = it }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }
                    CustomDropdown(
                        label = "Kesulitan",
                        value = viewModel.difficultyInput,
                        expanded = expanded,
                        onExpandChange = { expanded = it },
                        options = listOf("EASY", "MEDIUM", "HARD"),
                        onOptionSelected = { viewModel.difficultyInput = it }
                    )
                }
            }

            CustomTextField(
                value = viewModel.xpInput,
                onValueChange = { viewModel.xpInput = it },
                label = "Hadiah XP",
                keyboardType = KeyboardType.Number
            )

            CustomTextField(
                value = viewModel.descInput,
                onValueChange = { viewModel.descInput = it },
                label = "Deskripsi Lengkap *",
                minLines = 3
            )

            CustomTextField(
                value = viewModel.highlightsInput,
                onValueChange = { viewModel.highlightsInput = it },
                label = "Highlights",
                minLines = 2
            )

            Divider()

            // ==========================================
            // BAGIAN 2: LOKASI & NAVIGASI
            // ==========================================
            SectionHeader("Lokasi & Navigasi", Icons.Default.LocationOn, Color(0xFFE91E63))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.startLocInput,
                        onValueChange = { viewModel.startLocInput = it },
                        label = "Lokasi Mulai"
                    )
                }
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.finishLocInput,
                        onValueChange = { viewModel.finishLocInput = it },
                        label = "Lokasi Selesai"
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.durationInput,
                        onValueChange = { viewModel.durationInput = it },
                        label = "Durasi (mnt)",
                        keyboardType = KeyboardType.Number
                    )
                }
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.distanceInput,
                        onValueChange = { viewModel.distanceInput = it },
                        label = "Jarak (km)",
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.latInput,
                        onValueChange = { viewModel.latInput = it },
                        label = "Latitude",
                        keyboardType = KeyboardType.Number
                    )
                }
                Box(Modifier.weight(1f)) {
                    CustomTextField(
                        value = viewModel.lonInput,
                        onValueChange = { viewModel.lonInput = it },
                        label = "Longitude",
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            Divider()

            // ==========================================
            // BAGIAN 3: MEDIA VISUAL (THUMBNAIL & STAMP)
            // ==========================================
            SectionHeader("Media Visual", Icons.Default.Image, Color(0xFF4CAF50))

            // --- A. KOTAK UPLOAD THUMBNAIL (WAJIB) ---
            Text("1. Foto Sampul (Wajib)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { thumbnailLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.selectedImageFile != null) {
                    // 1. Gambar baru dipilih dari galeri
                    AsyncImage(
                        model = viewModel.selectedImageFile,
                        contentDescription = "New Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                        Text("Tap untuk ganti", color = Color.White)
                    }
                } else if (!viewModel.currentThumbnailUrl.isNullOrEmpty()) {
                    // 2. Gambar lama dari server (Mode Edit)
                    AsyncImage(
                        model = RetrofitClient.getImageUrl(viewModel.currentThumbnailUrl),
                        contentDescription = "Old Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // 3. Kosong
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                        Text("Upload Thumbnail", color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- B. KOTAK UPLOAD STAMP (OPSIONAL) - BARU ---
            Text("2. Desain Stempel (Opsional)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Jika kosong, akan menggunakan Foto Sampul.", fontSize = 12.sp, color = Color.Gray)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp) // Lebih pendek
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    .background(Color(0xFFFAFAFA), RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { stampLauncher.launch("image/*") }, // Trigger Stamp Launcher
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.selectedStampFile != null) {
                    // 1. File Stamp Baru
                    AsyncImage(
                        model = viewModel.selectedStampFile,
                        contentDescription = "New Stamp",
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentScale = ContentScale.Fit
                    )
                } else if (!viewModel.currentStampUrl.isNullOrEmpty()) {
                    // 2. File Stamp Lama
                    AsyncImage(
                        model = RetrofitClient.getImageUrl(viewModel.currentStampUrl),
                        contentDescription = "Old Stamp",
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    // 3. Kosong (Placeholder)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Verified, null, tint = Color.LightGray, modifier = Modifier.size(32.dp))
                        Text("Upload Icon Stempel", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            }

            Divider(thickness = 2.dp, color = Color(0xFFEEEEEE))

            // ==========================================
            // BAGIAN 4: STAGES
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("Rute (${viewModel.stageList.size} Pos)", Icons.Default.Map, Color(0xFF673AB7))

                if (isEditMode) {
                    TextButton(onClick = {
                        val nextSeq = (viewModel.stageList.maxOfOrNull { it.stageSeq } ?: 0) + 1
                        navController.navigate("admin_add_stage/$questId/$nextSeq")
                    }) {
                        Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                        Text("Tambah Pos")
                    }
                }
            }

            if (isEditMode) {
                if (viewModel.stageList.isEmpty()) {
                    Text("Belum ada stage.", color = Color.Gray, modifier = Modifier.padding(8.dp))
                } else {
                    viewModel.stageList.sortedBy { it.stageSeq }.forEach { stage ->
                        AdminStageItem(
                            stage = stage,
                            onEdit = {
                                navController.navigate("admin_edit_stage/${stage.stageId}")
                            },
                            onDelete = {
                                viewModel.deleteStage(stage.stageId)
                            }
                        )
                    }
                }
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))) {
                    Text("Simpan Quest dulu untuk tambah Stage.", modifier = Modifier.padding(16.dp), color = Color(0xFFE65100))
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// ==========================================
// HELPER COMPONENTS
// ==========================================

@Composable
fun SectionHeader(title: String, icon: ImageVector, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp, color = Color.LightGray) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            keyboardType = keyboardType
        ),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF2196F3),
            unfocusedBorderColor = Color.LightGray
        )
    )
}

@Composable
fun CustomDropdown(
    label: String,
    value: String,
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 12.sp) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onExpandChange(true) },
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray,
                disabledLabelColor = Color.Gray,
                disabledContainerColor = Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp)
        )
        Box(modifier = Modifier.matchParentSize().clickable { onExpandChange(true) })

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandChange(false) }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        onExpandChange(false)
                    }
                )
            }
        }
    }
}

@Composable
fun AdminStageItem(
    stage: com.example.nusantaraquest.data.model.QuestStage,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1976D2)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${stage.stageSeq}", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pos #${stage.stageSeq}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Row {
                            IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFFFA000))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }

                    Surface(
                        color = Color(0xFFE0F2F1),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Radius: ${stage.radius ?: 50}m",
                            fontSize = 10.sp,
                            color = Color(0xFF00695C),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "\"${stage.riddleText}\"",
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Lokasi: ${stage.locationName}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Lat/Lon: ${stage.latitude}, ${stage.longitude}", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}