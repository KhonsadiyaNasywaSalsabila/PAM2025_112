package com.example.nusantaraquest.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.data.model.HintInput
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.utils.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddStageScreen(
    navController: NavController,
    questId: Int,         // ID Quest (Parent)
    initialSeq: Int,      // Urutan Stage (Sequence)
    stageId: Int = 0,     // 0 = Mode CREATE, >0 = Mode EDIT
    sessionManager: SessionManager,
    viewModel: AdminViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current
    val isEditMode = stageId != 0

    // 1. STATE LOKAL UNTUK KOORDINAT
    // Kita gunakan state lokal karena ViewModel yang Anda berikan tidak memiliki
    // variabel 'stageLatInput' atau 'stageLonInput'.
    var latStr by remember { mutableStateOf("") }
    var lonStr by remember { mutableStateOf("") }

    // 2. LOGIKA LOAD DATA
    LaunchedEffect(stageId) {
        if (isEditMode) {
            // Mode EDIT: Load data dari server ke ViewModel
            viewModel.loadStageForEdit(stageId)
        } else {
            // Mode CREATE: Reset form di ViewModel
            viewModel.resetStageInput()
            latStr = ""
            lonStr = ""
        }
    }

    // Catatan: Karena ViewModel Anda tidak menyimpan Lat/Lon Stage di state publik saat loadStageForEdit,
    // Form Latitude & Longitude mungkin akan kosong saat Edit Mode dibuka.
    // Jika ingin auto-fill, Anda perlu menambahkan 'stageLatInput' di ViewModel.

    // 3. FEEDBACK (TOAST & NAVIGASI)
    LaunchedEffect(viewModel.errorMessage, viewModel.successMessage) {
        viewModel.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.errorMessage = null
        }
        viewModel.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.successMessage = null

            // Refresh halaman sebelumnya (AdminFormQuestScreen)
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.set("refresh_quest", true)

            navController.popBackStack()
        }
    }

    // 4. FUNGSI SUBMIT
    fun attemptSubmit() {
        // Validasi input
        if (viewModel.locationNameInput.isBlank() || viewModel.riddleInput.isBlank() || latStr.isBlank() || lonStr.isBlank()) {
            Toast.makeText(context, "Mohon lengkapi Nama Lokasi, Riddle, dan Koordinat!", Toast.LENGTH_SHORT).show()
            return
        }

        // Panggil fungsi save di ViewModel
        viewModel.saveStage(
            stageId = stageId,
            questId = questId,
            lat = latStr.toDoubleOrNull() ?: 0.0,
            lon = lonStr.toDoubleOrNull() ?: 0.0,
            sequence = initialSeq,
            hints = viewModel.stageHintsInput.toList(),
            onSuccess = {
                // Logic sukses sudah dihandle di LaunchedEffect successMessage
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (isEditMode) "Edit Stage" else "Tambah Stage Baru", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isEditMode) "Stage ID #$stageId" else "Quest #$questId - Pos ke-$initialSeq",
                            fontSize = 12.sp, color = Color.Gray
                        )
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
                    Icon(Icons.Default.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEditMode) "SIMPAN PERUBAHAN" else "SIMPAN STAGE", fontWeight = FontWeight.Bold)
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

            // --- INFO URUTAN & RADIUS ---
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = initialSeq.toString(),
                    onValueChange = {},
                    label = { Text("Urutan Pos") },
                    enabled = false,
                    modifier = Modifier.weight(0.4f),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledContainerColor = Color(0xFFEEEEEE),
                        disabledTextColor = Color.Black
                    )
                )
                // Binding ke ViewModel Radius
                OutlinedTextField(
                    value = viewModel.radiusInput,
                    onValueChange = { viewModel.radiusInput = it },
                    label = { Text("Radius (meter)") },
                    modifier = Modifier.weight(0.6f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            // --- NAMA LOKASI ---
            OutlinedTextField(
                value = viewModel.locationNameInput,
                onValueChange = { viewModel.locationNameInput = it },
                label = { Text("Nama Lokasi (Judul) *") },
                placeholder = { Text("Contoh: Candi Borobudur") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )

            // --- RIDDLE ---
            OutlinedTextField(
                value = viewModel.riddleInput,
                onValueChange = { viewModel.riddleInput = it },
                label = { Text("Riddle / Teka-Teki *") },
                placeholder = { Text("Berikan petunjuk misterius...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )

            // --- JAWABAN TEKS ---
            OutlinedTextField(
                value = viewModel.correctAnswerInput,
                onValueChange = { viewModel.correctAnswerInput = it },
                label = { Text("Kunci Jawaban Teks (Opsional)") },
                placeholder = { Text("Isi jika user harus mengetik jawaban") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("Kosongkan jika stage ini tipe 'Check-in Lokasi' saja.") }
            )

            Divider()

            // --- KOORDINAT (Menggunakan State Lokal) ---
            Text("📍 Koordinat Lokasi", fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = latStr,
                    onValueChange = { latStr = it },
                    label = { Text("Latitude") },
                    placeholder = { Text("-7.xxxx") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = lonStr,
                    onValueChange = { lonStr = it },
                    label = { Text("Longitude") },
                    placeholder = { Text("110.xxxx") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Silakan buka Google Maps untuk copy koordinat", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Map, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Bantuan Lokasi")
            }

            Divider()

            // --- HINTS (Looping data dari ViewModel) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💡 Bantuan (Hints)", fontWeight = FontWeight.Bold, color = Color(0xFFF57C00))
                TextButton(onClick = {
                    // Menambah hint baru ke ViewModel
                    viewModel.stageHintsInput.add(HintInput("", "10"))
                }) {
                    Icon(Icons.Default.Add, null)
                    Text("Tambah")
                }
            }

            if (viewModel.stageHintsInput.isEmpty()) {
                Text("Belum ada hint. Minimal 1 hint disarankan.", fontSize = 12.sp, color = Color.Red)
            } else {
                // Render List Hint
                viewModel.stageHintsInput.forEachIndexed { index, hint ->
                    HintItemRow(
                        index = index + 1,
                        hint = hint,
                        onUpdate = { newText, newCost ->
                            // Update langsung ke state list di ViewModel
                            viewModel.stageHintsInput[index] = hint.copy(text = newText, cost = newCost)
                        },
                        onDelete = {
                            // Hapus dari state list
                            viewModel.stageHintsInput.removeAt(index)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

// --- SUB-COMPONENT: HINT ROW ---
@Composable
fun HintItemRow(
    index: Int,
    hint: HintInput,
    onUpdate: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("#$index", fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.width(24.dp))

            OutlinedTextField(
                value = hint.text,
                onValueChange = { onUpdate(it, hint.cost) },
                placeholder = { Text("Isi petunjuk...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.width(8.dp))

            OutlinedTextField(
                value = hint.cost,
                onValueChange = { onUpdate(hint.text, it) },
                label = { Text("XP") },
                modifier = Modifier.width(60.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Red)
            }
        }
    }
}