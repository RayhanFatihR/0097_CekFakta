package com.example.a0097_cekfakta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.a0097_cekfakta.data.local.TokenManager
import com.example.a0097_cekfakta.data.remote.ApiClient
import com.example.a0097_cekfakta.navigation.AppNavGraph
import com.example.a0097_cekfakta.navigation.AppRoute
import com.example.a0097_cekfakta.ui.theme._0097_CekFaktaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val hasToken = !tokenManager.getAccessToken().isNullOrBlank()
        val startDestination = if (hasToken) {
            AppRoute.Home.route
        } else {
            AppRoute.Login.route
        }

        if (hasToken) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val response = ApiClient.getApiService(applicationContext).getMe()
                    if (response.isSuccessful && response.body()?.data != null) {
                        tokenManager.saveRole(response.body()?.data?.role)
                    } else if (response.code() == 401) {
                        tokenManager.clearTokens()
                    }
                } catch (_: Exception) {
                }
            }
        }

        setContent {
            _0097_CekFaktaTheme {
                AppNavGraph(startDestination = startDestination)
            }
        }
    }
}
