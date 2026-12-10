package com.example.ternakkuu.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakkuu.data.model.Hewan
import com.example.ternakkuu.ui.screens.HewanFormScreen
import com.example.ternakkuu.ui.screens.HewanListScreen
import com.example.ternakkuu.ui.screens.LoginScreen
import com.example.ternakkuu.ui.viewmodel.AuthViewModel
import com.example.ternakkuu.ui.viewmodel.HewanViewModel

object Routes {
    const val LOGIN = "login"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_FORM = "hewan_form"
}

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.uiState.isAuthenticated) {
        Routes.HEWAN_LIST
    } else {
        Routes.LOGIN
    }

    var editingHewan by remember { mutableStateOf<Hewan?>(null) }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authViewModel.uiState,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onLoginClick = authViewModel::login,
                onLoginSuccess = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HEWAN_LIST) {
            val hewanState = hewanViewModel.uiState
            HewanListScreen(
                uiState = hewanState,
                onLoadData = hewanViewModel::loadHewan,
                onAddClick = {
                    editingHewan = null
                    hewanViewModel.clearError()
                    navController.navigate(Routes.HEWAN_FORM)
                },
                onEditClick = { item ->
                    editingHewan = item
                    hewanViewModel.clearError()
                    navController.navigate(Routes.HEWAN_FORM)
                },
                onDeleteClick = { id -> hewanViewModel.deleteHewan(id) },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HEWAN_FORM) {
            val hewanState = hewanViewModel.uiState
            HewanFormScreen(
                existingHewan = editingHewan,
                uiState = hewanState,
                onBackClick = { navController.popBackStack() },
                onSaveClick = { id, nama, jenis, tgl, harga, status ->
                    hewanViewModel.saveHewan(id, nama, jenis, tgl, harga, status)
                },
                onSavedSuccess = {
                    hewanViewModel.consumeActionSuccess()
                    navController.popBackStack()
                }
            )
        }
    }
}