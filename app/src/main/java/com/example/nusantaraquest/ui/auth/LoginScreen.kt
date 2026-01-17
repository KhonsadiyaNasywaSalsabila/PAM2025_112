package com.example.nusantaraquest.ui.auth

import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.nusantaraquest.R
import com.example.nusantaraquest.ui.ViewModelFactory
import com.example.nusantaraquest.ui.theme.AmberGold
import com.example.nusantaraquest.ui.theme.DarkNavy
import com.example.nusantaraquest.ui.theme.DeepGold
import com.example.nusantaraquest.utils.SessionManager
import androidx.compose.material3.OutlinedTextFieldDefaults

@Composable
fun LoginScreen(
    navController: NavController,
    sessionManager: SessionManager,
    viewModel: LoginViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current
    var isInputFocused by remember { mutableStateOf(false) }
    val blurAnim by animateDpAsState(targetValue = if (isInputFocused) 10.dp else 0.dp)

    LaunchedEffect(viewModel.loginSuccess) {
        if (viewModel.loginSuccess) {
            val role = sessionManager.getUserRole()
            val welcomeMsg = context.getString(R.string.login_success).format(role)
            Toast.makeText(context, welcomeMsg, Toast.LENGTH_SHORT).show()

            if (sessionManager.isAdmin()) {
                navController.navigate("admin_dashboard") { popUpTo("login") { inclusive = true } }
            } else {
                navController.navigate("home") { popUpTo("login") { inclusive = true } }
            }
            viewModel.loginSuccess = false
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.errorMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- 1. CINEMAGRAPH BACKGROUND ---
        Image(
            painter = painterResource(id = R.drawable.background), // Placeholder untuk foto gerbang candi
            contentDescription = null,
            modifier = Modifier.fillMaxSize().blur(blurAnim),
            contentScale = ContentScale.Crop
        )

        // Overlay Batik Watermark (Opacity Rendah)
        Image(
            painter = painterResource(id = R.drawable.batik),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            alpha = 0.05f,
            contentScale = ContentScale.FillBounds
        )

        // Gradient Gelap agar teks terbaca
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))
        ))

        // --- 2. GLASSMORPHISM CONTAINER ---
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Animasi Drawing (Placeholder Ikon)
            Icon(
                painter = painterResource(id = R.drawable.prambanan),
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(100.dp).padding(bottom = 16.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                color = Color.White.copy(alpha = 0.15f), // Efek Kaca
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.landing_title),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AmberGold
                    )
                    Text(
                        text = stringResource(R.string.login_title),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Light
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Email Input
                    OutlinedTextField(
                        value = viewModel.email,
                        onValueChange = { viewModel.email = it },
                        label = { Text(stringResource(R.string.label_email), color = Color.White) },
                        modifier = Modifier.fillMaxWidth().onFocusChanged { isInputFocused = it.isFocused },
                        shape = RoundedCornerShape(12.dp),
                        // Gunakan OutlinedTextFieldDefaults.colors
                        colors = OutlinedTextFieldDefaults.colors(
                            // Warna Teks (Tambahkan agar teks terlihat jelas di background gelap)
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,

                            // Warna Border (Sesuai keinginan Anda)
                            focusedBorderColor = AmberGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),

                            // Warna Label
                            focusedLabelColor = AmberGold,
                            unfocusedLabelColor = Color.White,

                            // Warna Container / Latar Belakang Input (FIX untuk error image_b8694e)
                            focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),

                            // Warna Kursor
                            cursorColor = AmberGold
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Input
                    OutlinedTextField(
                        value = viewModel.password,
                        onValueChange = { viewModel.password = it },
                        label = { Text(stringResource(R.string.label_password), color = Color.White) },
                        modifier = Modifier.fillMaxWidth().onFocusChanged { isInputFocused = it.isFocused },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(12.dp),
                        // Gunakan OutlinedTextFieldDefaults.colors
                        colors = OutlinedTextFieldDefaults.colors(
                            // Warna Teks (Tambahkan agar teks terlihat jelas di background gelap)
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,

                            // Warna Border (Sesuai keinginan Anda)
                            focusedBorderColor = AmberGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),

                            // Warna Label
                            focusedLabelColor = AmberGold,
                            unfocusedLabelColor = Color.White,

                            // Warna Container / Latar Belakang Input (FIX untuk error image_b8694e)
                            focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),

                            // Warna Kursor
                            cursorColor = AmberGold
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- 3. GOLD PLAKAT BUTTON ---
                    Button(
                        onClick = { viewModel.performLogin(sessionManager) },
                        modifier = Modifier.fillMaxWidth().height(56.dp).border(2.dp, AmberGold, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !viewModel.isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Brush.verticalGradient(listOf(AmberGold, DeepGold)).let { Color.Transparent }
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(AmberGold, DeepGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (viewModel.isLoading) {
                                CircularProgressIndicator(color = DarkNavy, modifier = Modifier.size(24.dp))
                            } else {
                                Text(stringResource(R.string.btn_login), color = DarkNavy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.prompt_no_account), color = Color.White, fontSize = 13.sp)
                        Text(
                            text = stringResource(R.string.text_register),
                            color = AmberGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp).clickable { navController.navigate("register") }
                        )
                    }
                }
            }
        }
    }
}