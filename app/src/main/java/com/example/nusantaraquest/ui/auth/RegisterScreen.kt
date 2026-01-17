package com.example.nusantaraquest.ui.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.material3.OutlinedTextFieldDefaults

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel(factory = ViewModelFactory.getInstance(LocalContext.current))
) {
    val context = LocalContext.current
    val registerSuccessMsg = stringResource(R.string.register_success)

    LaunchedEffect(viewModel.isSuccess) {
        if (viewModel.isSuccess) {
            Toast.makeText(context, registerSuccessMsg, Toast.LENGTH_LONG).show()
            navController.navigate("login") { popUpTo("register") { inclusive = true } }
            viewModel.resetState()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color.Black.copy(0.4f), Color.Black.copy(0.9f)))
        ))

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(stringResource(R.string.register_title), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AmberGold)
            Text(stringResource(R.string.register_subtitle), fontSize = 14.sp, color = Color.White.copy(0.7f))

            Spacer(modifier = Modifier.height(40.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).border(1.dp, Color.White.copy(0.2f), RoundedCornerShape(24.dp)),
                color = Color.White.copy(alpha = 0.1f)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Form Fields kustom dengan warna Putih & Gold
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        // Warna Teks saat diketik
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,

                        // Warna Border/Garis Tepi
                        focusedBorderColor = AmberGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),

                        // Warna Label (Judul di atas input)
                        focusedLabelColor = AmberGold,
                        unfocusedLabelColor = Color.White,

                        // Warna Container (Latar belakang input - FIX ERROR)
                        focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.2f),

                        // Warna Kursor
                        cursorColor = AmberGold
                    )

                    OutlinedTextField(
                        value = viewModel.fullName,
                        onValueChange = { viewModel.fullName = it },
                        label = { Text(stringResource(R.string.label_full_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = viewModel.email,
                        onValueChange = { viewModel.email = it },
                        label = { Text(stringResource(R.string.label_email)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = viewModel.password,
                        onValueChange = { viewModel.password = it },
                        label = { Text(stringResource(R.string.label_password_min)) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = viewModel.confirmPassword,
                        onValueChange = { viewModel.confirmPassword = it },
                        label = { Text(stringResource(R.string.label_confirm_password)) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = textFieldColors,
                        isError = viewModel.password != viewModel.confirmPassword && viewModel.confirmPassword.isNotEmpty()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Gold Plakat Button
                    Button(
                        onClick = { viewModel.performRegister() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold)
                    ) {
                        Text(stringResource(R.string.btn_register), color = DarkNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Row(modifier = Modifier.padding(bottom = 40.dp)) {
                Text(stringResource(R.string.prompt_has_account), color = Color.White)
                Text(
                    text = stringResource(R.string.text_login),
                    color = AmberGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp).clickable { navController.popBackStack() }
                )
            }
        }
    }
}