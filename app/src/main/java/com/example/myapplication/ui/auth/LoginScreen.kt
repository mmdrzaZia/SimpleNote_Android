package com.example.myapplication.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.flow.collectLatest

private val PurpleButton = Color(0xFF5B4DFF)
private val LinkBlue = Color(0xFF3A57E8)
private val DarkText = Color(0xFF1C1C1C)

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onGoRegister: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collectLatest {
            when (it) {
                is AuthViewModel.Event.LoggedIn -> {
                    isLoading = false
                    onLoggedIn()
                }
                is AuthViewModel.Event.Error -> {
                    isLoading = false
                    error = it.message
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(username, password) { if (!error.isNullOrBlank()) error = null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(60.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Let’s Login", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Text("And notes your idea", fontSize = 14.sp, color = DarkText.copy(alpha = 0.6f))
        }

        Spacer(Modifier.height(16.dp))

        Text("Username", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = DarkText)
        OutlinedTextField(
            value = username,
            onValueChange = { username = it.trim() },
            placeholder = { Text("Enter your username", color = Color.Gray) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText,
                unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton,
                unfocusedBorderColor = Color.Gray
            )
        )

        Text("Password", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = DarkText)
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("********", color = Color.Gray) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText,
                unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton,
                unfocusedBorderColor = Color.Gray
            )
        )

        if (!error.isNullOrBlank()) {
            Text(text = error!!, color = Color(0xFFD32F2F), fontSize = 14.sp)
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                error = null
                isLoading = true
                vm.login(username, password)
            },
            shape = RoundedCornerShape(24.dp),
            enabled = !isLoading && username.isNotBlank() && password.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurpleButton,
                contentColor = Color.White,
                disabledContainerColor = PurpleButton.copy(alpha = 0.3f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp), color = Color.White)
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Divider(modifier = Modifier.weight(1f), color = Color.LightGray)
            Text("  Or  ", color = Color.Gray, fontSize = 12.sp)
            Divider(modifier = Modifier.weight(1f), color = Color.LightGray)
        }

        Text(
            text = "Don’t have any account? Register here",
            color = LinkBlue,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable { onGoRegister() }
        )

        Spacer(Modifier.height(16.dp))
    }
}
