package com.example.a0097_cekfakta.navigation

sealed class AppRoute(val route: String) {
    // Auth
    data object Login : AppRoute("login")
    data object Register : AppRoute("register")

    // Main / Dashboard
    data object Home : AppRoute("home")

    // Cek Fakta & AI
    data object CreateClaim : AppRoute("create_claim")
    data object DetailClaim : AppRoute("detail_claim/{claimId}") {
        fun createRoute(claimId: Int) = "detail_claim/$claimId"
    }

    // Bookmark & Profile
    data object Bookmark : AppRoute("bookmark")
    data object Profile : AppRoute("profile")

    // Khusus Admin (Role-Based UI)
    data object ManageCategory : AppRoute("manage_category")
    data object ManageUsers : AppRoute("manage_users")
}