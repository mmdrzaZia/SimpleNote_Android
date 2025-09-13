package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.ui.auth.LoginScreen
import com.example.myapplication.ui.auth.RegisterScreen
import com.example.myapplication.ui.notes.EditNoteScreen
import com.example.myapplication.ui.notes.NotesScreen
import com.example.myapplication.ui.profile.ChangePasswordScreen
import com.example.myapplication.ui.profile.ProfileScreen
import com.example.myapplication.ui.onboarding.OnboardingScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

object Routes {
    const val Splash = "splash"
    const val Onboarding = "onboarding"
    const val Login = "login"
    const val Register = "register"
    const val Notes = "notes"
    const val Profile = "profile"
    const val ChangePassword = "changePassword"
    const val Edit = "edit/{noteId}"
}

@Composable
fun AppNavHost(startDest: String = Routes.Splash) {
    val nav = rememberNavController()

    val saverVm: RouteSaverViewModel = hiltViewModel()
    DisposableEffect(nav) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val route = destination.route ?: return@OnDestinationChangedListener
            if (route == Routes.Notes || route == Routes.Profile) {
                saverVm.putLastRoute(route)
            }
        }
        nav.addOnDestinationChangedListener(listener)
        onDispose { nav.removeOnDestinationChangedListener(listener) }
    }

    NavHost(navController = nav, startDestination = startDest) {

        composable(Routes.Splash) {
            val vm: SplashBootstrapViewModel = hiltViewModel()
            LaunchedEffect(Unit) {
                if (vm.shouldShowOnboarding()) {
                    nav.navigate(Routes.Onboarding) { popUpTo(0) }
                    return@LaunchedEffect
                }
                val ok = vm.ensureSession()
                val target = if (ok) (vm.getLastRoute() ?: Routes.Notes) else Routes.Login
                nav.navigate(target) { popUpTo(0) }
            }
        }

        composable(Routes.Onboarding) {
            val vm: SplashBootstrapViewModel = hiltViewModel()
            OnboardingScreen(
                onFinished = {
                    // persist the flag then go to login
                    vm.markOnboardingSeen()
                    nav.navigate(Routes.Login) { popUpTo(0) }
                }
            )
        }

        composable(Routes.Login) {
            LoginScreen(
                onLoggedIn = { nav.navigate(Routes.Notes) { popUpTo(0) } },
                onGoRegister = { nav.navigate(Routes.Register) }
            )
        }

        composable(Routes.Register) {
            RegisterScreen(
                onDone = { nav.navigate(Routes.Login) { popUpTo(0) } },
                onBackToLogin = { nav.popBackStack() }
            )
        }

        composable(Routes.Notes) {
            NotesScreen(
                onOpen = { id -> nav.navigate("edit/$id") },
                onCreate = { nav.navigate("edit/-1") }, // -1 means new note
                onProfile = { nav.navigate(Routes.Profile) }
            )
        }

        composable(Routes.Profile) {
            ProfileScreen(
                onBack = { nav.popBackStack() },
                onChangePassword = { nav.navigate(Routes.ChangePassword) },
                onLoggedOut = { nav.navigate(Routes.Login) { popUpTo(0) } }
            )
        }

        composable(Routes.ChangePassword) {
            ChangePasswordScreen(onBack = { nav.popBackStack() })
        }

        composable(
            route = Routes.Edit,
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("noteId")?.takeIf { n -> n != -1 }
            EditNoteScreen(
                noteId = id,
                onDone = { nav.popBackStack() }
            )
        }
    }
}


@HiltViewModel
private class SplashBootstrapViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {
    suspend fun ensureSession(): Boolean = repo.ensureSession()
    suspend fun getLastRoute(): String? = repo.getLastRoute()
    suspend fun shouldShowOnboarding(): Boolean = repo.shouldShowOnboarding()
    fun markOnboardingSeen() = viewModelScope.launch { repo.setOnboardingSeen() }
}

@HiltViewModel
private class RouteSaverViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {
    fun putLastRoute(route: String) = viewModelScope.launch { repo.putLastRoute(route) }
}
