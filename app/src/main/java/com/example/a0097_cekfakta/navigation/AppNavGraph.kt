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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a0097_cekfakta.screens.BookmarkScreen
import com.example.a0097_cekfakta.screens.LoginScreen
import com.example.a0097_cekfakta.screens.RegisterScreen
import com.example.a0097_cekfakta.screens.HomeScreen
import com.example.a0097_cekfakta.screens.CreateClaimScreen
import com.example.a0097_cekfakta.screens.ProfileScreen

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoute.Login.route
) {
    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoute.Login.route) {
                LoginScreen(
                    onLoginSuccess = { role ->
                        navController.navigate(AppRoute.Home.route) {
                            popUpTo(AppRoute.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(AppRoute.Register.route)
                    }
                )
            }

            composable(AppRoute.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(AppRoute.Home.route) {
                HomeScreen(
                    onNavigateToCreateClaim = {
                        navController.navigate(AppRoute.CreateClaim.route)
                    },
                    onNavigateToBookmark = {
                        navController.navigate(AppRoute.Bookmark.route)
                    },
                    onNavigateToProfile = {
                        navController.navigate(AppRoute.Profile.route)
                    },
                    onNavigateToManageCategory = {
                        navController.navigate(AppRoute.ManageCategory.route)
                    },
                    onNavigateToManageUsers = {
                        navController.navigate(AppRoute.ManageUsers.route)
                    },
                    onLogoutSuccess = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(AppRoute.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoute.CreateClaim.route) {
                CreateClaimScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onClaimSubmitted = {
                        navController.popBackStack()
                    }
                )
            }

            composable(AppRoute.Bookmark.route) {
                BookmarkScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(AppRoute.Profile.route) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLogoutSuccess = {
                        navController.navigate(AppRoute.Login.route) {
                            popUpTo(AppRoute.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoute.ManageCategory.route) {
                PlaceholderScreen(title = "Kelola Kategori (Admin)", buttonText = "Kembali") {
                    navController.popBackStack()
                }
            }

            composable(AppRoute.ManageUsers.route) {
                PlaceholderScreen(title = "Kelola Pengguna (Admin)", buttonText = "Kembali") {
                    navController.popBackStack()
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