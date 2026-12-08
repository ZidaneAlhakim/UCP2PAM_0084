package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.view.DetailScreen
import com.example.ternakku.view.EditScreen
import com.example.ternakku.view.EntryScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    modifier: Modifier = Modifier
) {
    val savedToken by authViewModel.savedToken.collectAsState()
    val startDestination = if (!savedToken.isNullOrBlank()) {
        DestinasiHome.route
    } else {
        DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                authViewModel = authViewModel,
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToItemDetail = { hewanId ->
                    navController.navigate("${DestinasiDetail.route}/$hewanId")
                },
                onLogoutSuccess = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            EntryScreen(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailScreen(
                navigateToEditItem = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditScreen(
                navigateBack = { navController.popBackStack() }
            )
        }
    }
}