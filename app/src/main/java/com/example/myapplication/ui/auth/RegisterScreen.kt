package com.example.myapplication.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.foundation.layout.Arrangement

private val PurpleButton = Color(0xFF5B4DFF)
private val LinkBlue = Color(0xFF3A57E8)
private val DarkText = Color(0xFF1C1C1C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onDone: () -> Unit,
    onBackToLogin: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var retype by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        vm.events.collectLatest {
            when (it) {
                is AuthViewModel.Event.Registered -> {
                    isLoading = false
                    onDone()
                }
                is AuthViewModel.Event.Error -> {
                    isLoading = false
                    error = it.message
                }
                else -> {}
            }
        }
    }

    // Clear error when user edits
    LaunchedEffect(username, email, password, retype, firstName, lastName) {
        if (!error.isNullOrBlank()) error = null
    }

    fun canSubmit(): Boolean =
        username.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank() &&
                retype.isNotBlank() &&
                password == retype &&
                !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable { onBackToLogin() }
                .padding(vertical = 6.dp)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = LinkBlue)
            Spacer(Modifier.width(6.dp))
            Text("Back to Login", color = LinkBlue, fontSize = 14.sp)
        }

        Text("Register", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Text("And start taking notes", fontSize = 14.sp, color = DarkText.copy(alpha = 0.6f))

        Spacer(Modifier.height(6.dp))

        Text("First Name", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = firstName, onValueChange = { firstName = it },
            placeholder = { Text("Example: Taha", color = Color.Gray) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        Text("Last Name", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = lastName, onValueChange = { lastName = it },
            placeholder = { Text("Example: Hamifar", color = Color.Gray) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        Text("Username", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = username, onValueChange = { username = it.trim() },
            placeholder = { Text("Example: @HamifarTaha", color = Color.Gray) },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        Text("Email Address", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = email, onValueChange = { email = it.trim() },
            placeholder = { Text("Example: hamifar.taha@gmail.com", color = Color.Gray) },
            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        Text("Password", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            placeholder = { Text("********", color = Color.Gray) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        Text("Retype Password", color = DarkText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = retype, onValueChange = { retype = it },
            placeholder = { Text("********", color = Color.Gray) },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = DarkText, unfocusedTextColor = DarkText,
                focusedBorderColor = PurpleButton, unfocusedBorderColor = Color.Gray
            )
        )

        val validationMsg = when {
            password != retype -> "Passwords do not match."
            else -> null
        }

        if (!validationMsg.isNullOrBlank()) {
            Text(validationMsg, color = Color(0xFFD32F2F), fontSize = 13.sp)
        }
        if (!error.isNullOrBlank()) {
            Text(error!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                error = null
                isLoading = true
                vm.register(
                    username = username,
                    email = email,
                    password = password,
                    first = firstName.ifBlank { null },
                    last = lastName.ifBlank { null }
                )
            },
            shape = RoundedCornerShape(24.dp),
            enabled = canSubmit(),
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
                    horizontalArrangement = Arrangement.Center, // <-- fixed
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Login", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Already have an account? Login here",
            color = LinkBlue,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth().clickable { onBackToLogin() }
        )

        Spacer(Modifier.height(24.dp))
    }
}
