package com.example.ternakkuu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.ternakkuu.data.local.TokenManager
import com.example.ternakkuu.data.remote.RetrofitClient
import com.example.ternakkuu.data.repository.TernakRepository
import com.example.ternakkuu.ui.navigation.AppNavGraph
import com.example.ternakkuu.ui.theme.TernakKuuTheme
import com.example.ternakkuu.ui.viewmodel.AuthViewModel
import com.example.ternakkuu.ui.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKuuTheme {
                val tokenManager = remember { TokenManager(this) }
                val apiService = remember { RetrofitClient.create(tokenManager) }
                val repository = remember { TernakRepository(apiService, tokenManager) }
                val authViewModel = remember { AuthViewModel(repository) }
                val hewanViewModel = remember { HewanViewModel(repository) }

                AppNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}