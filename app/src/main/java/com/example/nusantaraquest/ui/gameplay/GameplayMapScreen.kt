package com.example.nusantaraquest.ui.gameplay

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.R
import com.example.nusantaraquest.data.model.QuestStage
import com.example.nusantaraquest.data.model.StageHint
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.ui.components.CulturalConfetti
import com.example.nusantaraquest.ui.components.SonarAnimation
import com.example.nusantaraquest.ui.gameplay.components.HintDialog
import com.example.nusantaraquest.ui.gameplay.components.FloatingXpAnimation
import com.google.accompanist.permissions.*
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GameplayMapScreen(
    navController: NavController,
    questId: Int,
) {
    val context = LocalContext.current
    val viewModel: GameplayViewModel = viewModel(factory = ViewModelFactory.getInstance(context))
    val locationPermissionState = rememberMultiplePermissionsState(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )

    // Warna Tema
    val DarkNavy = Color(0xFF1A237E)
    val AmberGold = Color(0xFFFFC107)

    LaunchedEffect(Unit) {
        if (!locationPermissionState.allPermissionsGranted) locationPermissionState.launchMultiplePermissionRequest()
        viewModel.loadGameplayData(questId)
    }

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
    var showConfetti by remember { mutableStateOf(false) }
    var selectedHintForPurchase by remember { mutableStateOf<StageHint?>(null) }
    var xpToAnimate by remember { mutableStateOf<Int?>(null) }
    var hasCenteredMap by remember { mutableStateOf(false) }

    LaunchedEffect(userLocation) {
        if (!hasCenteredMap && userLocation != null) {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(userLocation!!.latitude, userLocation!!.longitude), 17f))
            hasCenteredMap = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy),
                title = {
                    Column {
                        Text(if (activeStage != null) "EKSPEDISI: POS ${activeStage.stageSeq}" else "SELESAI",
                            color = AmberGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        activeStage?.let { Text(it.locationName ?: "Mencari Jejak...", color = Color.White.copy(0.7f), fontSize = 11.sp) }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    Surface(color = Color.Black.copy(0.3f), shape = RoundedCornerShape(20.dp), modifier = Modifier.padding(end = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.Stars, null, tint = AmberGold, modifier = Modifier.size(16.dp))
                            Text(" $userXp", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        }
                    }
                    xpToAnimate?.let { FloatingXpAnimation(amount = it, onAnimationFinished = { xpToAnimate = null }) }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AmberGold)
            } else if (activeStage != null) {
                val targetLatLng = LatLng(activeStage.latitude, activeStage.longitude)

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = locationPermissionState.allPermissionsGranted,
                        mapStyleOptions = MapStyleOptions.loadRawResourceStyle(context, R.raw.map1)
                    ),
                    uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = true)
                ) {
                    // Marker Custom (Gunakan Ikon Wayang/Candi jika ada)
                    Marker(state = MarkerState(position = targetLatLng), title = "Jejak Misteri")
                }

                if (locationPermissionState.allPermissionsGranted) {
                    LocationHandler(context) { loc -> viewModel.updateUserLocation(loc) }
                }

                // RADAR SONAR OVERLAY
                Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 20.dp)) {
                    SonarAnimation(distance = distance)
                }

                // THE ANCIENT COMPASS CARD
                Card(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkNavy.copy(0.95f)),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(12.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("JARAK KE LOKASI", fontSize = 10.sp, color = AmberGold, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (distance > 1000) "%.1f km".format(distance/1000) else "%.0f meter".format(distance),
                                    fontWeight = FontWeight.Black, fontSize = 24.sp, color = Color.White
                                )
                            }
                            IconButton(
                                onClick = { showHintListDialog = true },
                                modifier = Modifier.size(50.dp).background(AmberGold, CircleShape)
                            ) {
                                Icon(Icons.Default.Lightbulb, "Hint", tint = DarkNavy)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = { showRiddleDialog = true },
                            enabled = isWithinRadius,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isWithinRadius) AmberGold else Color.White.copy(0.1f),
                                contentColor = if (isWithinRadius) DarkNavy else Color.Gray
                            )
                        ) {
                            Icon(if (isWithinRadius) Icons.Default.LockOpen else Icons.Default.GpsFixed, null)
                            Spacer(Modifier.width(12.dp))
                            Text(if (isWithinRadius) "BUKA TEKA-TEKI" else "MENDEKAT KE RADAR", fontWeight = FontWeight.Black)
                        }
                    }
                }

                if (showRiddleDialog) {
                    RiddleDialog(
                        stage = activeStage,
                        onDismiss = { showRiddleDialog = false },
                        onSubmit = { answer ->
                            if (viewModel.validateAnswer(answer)) {
                                showConfetti = true
                                showRiddleDialog = false
                                viewModel.advanceToNextStage()
                            } else {
                                Toast.makeText(context, "Mantra/Jawaban Salah!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                if (showHintListDialog) {
                    AlertDialog(
                        onDismissRequest = { showHintListDialog = false },
                        containerColor = DarkNavy,
                        title = { Text("Mata Batin (Hint)", color = AmberGold, fontWeight = FontWeight.Bold) },
                        text = {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(activeStage.hints ?: emptyList()) { hint ->
                                    HintItemRow(
                                        hint = hint,
                                        isOpened = revealedHints.containsKey(hint.hintId),
                                        revealedText = revealedHints[hint.hintId],
                                        onUnlockClick = { selectedHintForPurchase = hint }
                                    )
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { showHintListDialog = false }) { Text("Tutup", color = Color.White) } }
                    )
                }

                if (showConfetti) {
                    CulturalConfetti()
                    LaunchedEffect(Unit) { delay(3000); showConfetti = false }
                }

                selectedHintForPurchase?.let { hint ->
                    HintDialog(hint = hint, onConfirm = {
                        viewModel.unlockHint(hint)
                        xpToAnimate = -hint.hintCost
                        selectedHintForPurchase = null
                    }, onDismiss = { selectedHintForPurchase = null })
                }
            } else if (isQuestFinished) {
                QuestFinishedScreen { navController.popBackStack() }
            }
        }
    }
}

@Composable
fun HintItemRow(hint: StageHint, isOpened: Boolean, revealedText: String?, onUnlockClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = if (isOpened) Color.White.copy(0.1f) else Color.Black.copy(0.2f)),
        border = if (isOpened) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isOpened) {
                Text("Petunjuk Terungkap:", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text(revealedText ?: "Membuka...", color = Color.White, fontSize = 14.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Pesan Tersembunyi", color = Color.White.copy(0.6f))
                    Button(onClick = onUnlockClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00)), shape = RoundedCornerShape(8.dp)) {
                        Text("${hint.hintCost} XP", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RiddleDialog(stage: QuestStage, onDismiss: () -> Unit, onSubmit: (String) -> Unit) {
    var answerText by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Efek Tekstur Kertas Lontar
        Card(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5DC)), // Cream/Beige
            elevation = CardDefaults.cardElevation(20.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.HistoryEdu, null, tint = Color(0xFF5D4037), modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stage.riddleText,
                    color = Color(0xFF2D1B15),
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    lineHeight = 24.sp
                )

                if (!stage.correctAnswer.isNullOrEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        placeholder = { Text("Ketik Jawaban...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF5D4037),
                            unfocusedBorderColor = Color(0xFF5D4037).copy(0.3f)
                        )
                    )
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { onSubmit(answerText) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037))
                ) {
                    Text(if (stage.correctAnswer.isNullOrEmpty()) "CHECK-IN LOKASI" else "JAWAB RIDDLE", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDismiss) { Text("KEMBALI KE PETA", color = Color.Gray) }
            }
        }
    }
}

@Composable
fun QuestFinishedScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF1A237E))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.EmojiEvents, null, modifier = Modifier.size(120.dp), tint = Color(0xFFFFD700))
            Text("MISI SELESAI!", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text("Anda telah mendapatkan Stempel Paspor baru.", textAlign = TextAlign.Center, color = Color.White.copy(0.7f))
            Spacer(Modifier.height(48.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
            ) {
                Text("KEMBALI KE NUSANTARA", color = Color(0xFF1A237E), fontWeight = FontWeight.Bold)
            }
        }
    }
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