package com.example.myapplication.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.viewmodels.SplashViewModel

@Composable
fun SplashScreen(
    goLogin: () -> Unit,
    goHome: (String) -> Unit,
    vm: SplashViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        val result = vm.bootstrap()
        if (result.loggedIn) {
            goHome(result.targetRoute)
        } else {
            goLogin()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) { CircularProgressIndicator() }
}
