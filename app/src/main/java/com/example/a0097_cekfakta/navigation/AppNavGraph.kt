package com.example.a0097_cekfakta.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0097_cekfakta.data.local.TokenManager
import com.example.a0097_cekfakta.screens.BookmarkScreen
import com.example.a0097_cekfakta.screens.ClaimDetailScreen
import com.example.a0097_cekfakta.screens.CreateClaimScreen
import com.example.a0097_cekfakta.screens.HomeScreen
import com.example.a0097_cekfakta.screens.LoginScreen
import com.example.a0097_cekfakta.screens.ManageCategoryScreen
import com.example.a0097_cekfakta.screens.ManageUsersScreen
import com.example.a0097_cekfakta.screens.ProfileScreen
import com.example.a0097_cekfakta.screens.RegisterScreen
import com.example.a0097_cekfakta.ui.screens.AuthViewModel
import com.example.a0097_cekfakta.screens.ClaimViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoute.Login.route
) {
    val appContext = LocalContext.current.applicationContext

    val authFactory = remember(appContext) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(appContext) as T
            }
        }
    }

    val claimFactory = remember(appContext) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ClaimViewModel(appContext) as T
            }
        }
    }

    fun navigateToLoginAndClearStack() {
        navController.navigate(AppRoute.Login.route) {
            popUpTo(AppRoute.Home.route) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoute.Login.route) {
                val authViewModel: AuthViewModel = viewModel(factory = authFactory)
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { _ ->
                        navController.navigate(AppRoute.Home.route) {
                            popUpTo(AppRoute.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(AppRoute.Register.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoute.Register.route) {
                val authViewModel: AuthViewModel = viewModel(factory = authFactory)
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(AppRoute.Register.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(AppRoute.Home.route) {
                val claimViewModel: ClaimViewModel = viewModel(factory = claimFactory)
                HomeScreen(
                    claimViewModel = claimViewModel,
                    onNavigateToCreateClaim = {
                        navController.navigate(AppRoute.CreateClaim.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToDetailClaim = { claimId ->
                        navController.navigate(AppRoute.DetailClaim.createRoute(claimId)) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToBookmark = {
                        navController.navigate(AppRoute.Bookmark.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToProfile = {
                        navController.navigate(AppRoute.Profile.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToManageCategory = {
                        navController.navigate(AppRoute.ManageCategory.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToManageUsers = {
                        navController.navigate(AppRoute.ManageUsers.route) {
                            launchSingleTop = true
                        }
                    },
                    onLogoutSuccess = ::navigateToLoginAndClearStack
                )
            }

            composable(AppRoute.CreateClaim.route) {
                val claimViewModel: ClaimViewModel = viewModel(factory = claimFactory)
                CreateClaimScreen(
                    viewModel = claimViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onClaimSubmitted = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.DetailClaim.route,
                arguments = listOf(navArgument("claimId") { type = NavType.IntType })
            ) { backStackEntry ->
                val claimId = backStackEntry.arguments?.getInt("claimId") ?: 0
                val claimViewModel: ClaimViewModel = viewModel(factory = claimFactory)
                ClaimDetailScreen(
                    claimId = claimId,
                    viewModel = claimViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.Bookmark.route) {
                BookmarkScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetailClaim = { claimId ->
                        navController.navigate(AppRoute.DetailClaim.createRoute(claimId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(AppRoute.Profile.route) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLogoutSuccess = ::navigateToLoginAndClearStack
                )
            }

            composable(AppRoute.ManageCategory.route) {
                val tokenManager = remember(appContext) { TokenManager(appContext) }
                val isAdmin = tokenManager.getRole()?.equals("ADMIN", ignoreCase = true) == true
                if (isAdmin) {
                    ManageCategoryScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                } else {
                    PlaceholderScreen(
                        title = "Akses Ditolak: Hanya Akun Admin",
                        buttonText = "Kembali ke Beranda",
                        onClick = { navController.popBackStack() }
                    )
                }
            }

            composable(AppRoute.ManageUsers.route) {
                val tokenManager = remember(appContext) { TokenManager(appContext) }
                val isAdmin = tokenManager.getRole()?.equals("ADMIN", ignoreCase = true) == true
                if (isAdmin) {
                    ManageUsersScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                } else {
                    PlaceholderScreen(
                        title = "Akses Ditolak: Hanya Akun Admin",
                        buttonText = "Kembali ke Beranda",
                        onClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onClick) {
            Text(text = buttonText)
        }
    }
}
