package com.example.nusantaraquest.ui.gameplay

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.model.StageHint
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.ui.gameplay.components.HintDialog
import com.example.nusantaraquest.ui.gameplay.components.FloatingXpAnimation
import com.google.accompanist.permissions.*
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GameplayMapScreen(
    navController: NavController,
    questId: Int,
) {
    val context = LocalContext.current
    val viewModel: GameplayViewModel = viewModel(
        factory = ViewModelFactory.getInstance(context)
    )

    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // 1. Load Data
    LaunchedEffect(Unit) {
        if (!locationPermissionState.allPermissionsGranted) {
            locationPermissionState.launchMultiplePermissionRequest()
        }
        viewModel.loadGameplayData(questId)
    }

    // State dari ViewModel
    val activeStage = viewModel.activeStage
    val isQuestFinished = viewModel.isQuestFinished
    val isLoading = viewModel.isLoading
    val userXp = viewModel.userXp
    val distance = viewModel.distanceToTarget
    val isWithinRadius = viewModel.isWithinRadius
    val userLocation = viewModel.userLocation
    val revealedHints = viewModel.revealedHints

    val cameraPositionState = rememberCameraPositionState()
    var showRiddleDialog by remember { mutableStateOf(false) }
    var showHintListDialog by remember { mutableStateOf(false) }
    var selectedHintForPurchase by remember { mutableStateOf<StageHint?>(null) }
    var xpToAnimate by remember { mutableStateOf<Int?>(null) }
    var hasCenteredMap by remember { mutableStateOf(false) }

    // Auto-Center Map
    LaunchedEffect(userLocation) {
        if (!hasCenteredMap && userLocation != null) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(userLocation!!.latitude, userLocation!!.longitude), 17f)
            )
            hasCenteredMap = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (activeStage != null) "Stage ${activeStage.stageSeq}" else "Selesai", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        if (activeStage != null) {
                            Text(activeStage.locationName ?: "Mencari Lokasi...", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // --- XP COUNTER DENGAN ANIMASI ---
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(end = 12.dp)) {
                        Surface(
                            color = Color(0xFFFFECB3),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Stars, null, tint = Color(0xFFFFA000), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("$userXp XP", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF5D4037))
                            }
                        }

                        // Efek Angka Melayang
                        xpToAnimate?.let { amount ->
                            FloatingXpAnimation(
                                amount = amount,
                                onAnimationFinished = { xpToAnimate = null }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            else if (activeStage != null) {
                val targetLatLng = LatLng(activeStage.latitude, activeStage.longitude)

                // 1. PETA
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = locationPermissionState.allPermissionsGranted),
                    uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = true)
                ) {
                    Marker(state = MarkerState(position = targetLatLng), title = "Target Lokasi")
                    Circle(
                        center = targetLatLng,
                        radius = (activeStage.radius ?: 50).toDouble(),
                        fillColor = Color(0x334CAF50),
                        strokeColor = Color(0xFF4CAF50),
                        strokeWidth = 2f
                    )
                }

                if (locationPermissionState.allPermissionsGranted) {
                    LocationHandler(context) { loc -> viewModel.updateUserLocation(loc) }
                }

                // 2. CONTROL CARD
                Card(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Jarak Target", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = if (distance > 1000) "%.1f km".format(distance/1000) else "%.0f m".format(distance),
                                    fontWeight = FontWeight.Bold, fontSize = 20.sp,
                                    color = if (isWithinRadius) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            IconButton(
                                onClick = { showHintListDialog = true },
                                modifier = Modifier.background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = "Hint", tint = Color(0xFFEF6C00))
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = { showRiddleDialog = true },
                            enabled = isWithinRadius,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isWithinRadius) Color(0xFF2E7D32) else Color.Gray
                            )
                        ) {
                            Icon(if (isWithinRadius) Icons.Default.LockOpen else Icons.Default.Lock, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isWithinRadius) "BUKA TEKA-TEKI" else "MENDEKAT KE LOKASI")
                        }
                    }
                }

                // 3. RIDDLE DIALOG
                if (showRiddleDialog) {
                    RiddleDialog(
                        stage = activeStage,
                        onDismiss = { showRiddleDialog = false },
                        onSubmit = { answer ->
                            if (viewModel.validateAnswer(answer)) {
                                Toast.makeText(context, "Benar! Stage selesai.", Toast.LENGTH_SHORT).show()
                                showRiddleDialog = false
                                viewModel.advanceToNextStage()
                            } else {
                                Toast.makeText(context, "Salah, coba lagi!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                // 4. DAFTAR HINT DIALOG
                if (showHintListDialog) {
                    AlertDialog(
                        onDismissRequest = { showHintListDialog = false },
                        title = { Text("Petunjuk Tersedia") },
                        text = {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                val hints = activeStage.hints ?: emptyList()
                                if (hints.isEmpty()) {
                                    item { Text("Tidak ada petunjuk.", color = Color.Gray) }
                                }
                                items(hints) { hint ->
                                    val isOpened = revealedHints.containsKey(hint.hintId)
                                    HintItemRow(
                                        hint = hint,
                                        isOpened = isOpened,
                                        revealedText = revealedHints[hint.hintId],
                                        onUnlockClick = { selectedHintForPurchase = hint }
                                    )
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { showHintListDialog = false }) { Text("Tutup") } }
                    )
                }

                // 5. KONFIRMASI BELI HINT
                selectedHintForPurchase?.let { hint ->
                    HintDialog(
                        hint = hint,
                        onConfirm = {
                            viewModel.unlockHint(hint)
                            xpToAnimate = hint.hintCost // Trigger Animasi
                            selectedHintForPurchase = null
                        },
                        onDismiss = { selectedHintForPurchase = null }
                    )
                }
            }
            else if (isQuestFinished) {
                QuestFinishedScreen { navController.popBackStack() }
            }
        }
    }
}

// --- KOMPONEN LAINNYA ---

@Composable
fun HintItemRow(hint: StageHint, isOpened: Boolean, revealedText: String?, onUnlockClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = if (isOpened) Color(0xFFE8F5E9) else Color(0xFFF5F5F5))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (isOpened) {
                Text("Isi Petunjuk:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF2E7D32))
                Text(revealedText ?: "Loading...", fontSize = 14.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Petunjuk Terkunci", fontSize = 13.sp)
                    Button(
                        onClick = onUnlockClick,
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00))
                    ) {
                        Text("Buka (-${hint.hintCost} XP)", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QuestFinishedScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(100.dp), tint = Color(0xFFFFD700))
        Text("MISI SELESAI!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Selamat! Anda telah menaklukkan semua tantangan.", textAlign = TextAlign.Center, color = Color.Gray)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("KEMBALI KE BERANDA")
        }
    }
}

@Composable
fun RiddleDialog(stage: QuestStage, onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var answerText by remember { mutableStateOf("") }
    val isCheckInOnly = stage.correctAnswer.isNullOrEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Teka-teki Lokasi") },
        text = {
            Column {
                Text(stage.riddleText, fontStyle = FontStyle.Italic)
                if (!isCheckInOnly) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        label = { Text("Jawaban") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(answerText) }) {
                Text(if (isCheckInOnly) "Check-In" else "Jawab")
            }
        }
    )
}

@SuppressLint("MissingPermission")
@Composable
fun LocationHandler(context: Context, onLocationUpdate: (Location) -> Unit) {
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationRequest = remember {
        LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000).build()
    }
    DisposableEffect(Unit) {
        val callback = object : LocationCallback() {
            override fun onLocationResult(res: LocationResult) { res.lastLocation?.let(onLocationUpdate) }
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, callback, Looper.getMainLooper())
        onDispose { fusedLocationClient.removeLocationUpdates(callback) }
    }
}