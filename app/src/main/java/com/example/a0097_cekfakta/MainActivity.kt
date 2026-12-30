package com.example.a0097_cekfakta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a0097_cekfakta.data.local.TokenManager
import com.example.a0097_cekfakta.navigation.AppNavGraph
import com.example.a0097_cekfakta.navigation.AppRoute
import com.example.a0097_cekfakta.ui.theme._0097_CekFaktaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val startDestination = if (!tokenManager.getAccessToken().isNullOrBlank()) {
            AppRoute.Home.route
        } else {
            AppRoute.Login.route
        }

        setContent {
            _0097_CekFaktaTheme {
                AppNavGraph(startDestination = startDestination)
            }
        }
    }
}