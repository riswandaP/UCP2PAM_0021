package com.example.ucp2pam_0021.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0021.view.DetailScreen
import com.example.ucp2pam_0021.view.EditScreen
import com.example.ucp2pam_0021.view.EntryScreen
import com.example.ucp2pam_0021.view.HomeScreen
import com.example.ucp2pam_0021.view.LoginScreen
import com.example.ucp2pam_0021.view.route.DestinasiDetail
import com.example.ucp2pam_0021.view.route.DestinasiEdit
import com.example.ucp2pam_0021.view.route.DestinasiEntry
import com.example.ucp2pam_0021.view.route.DestinasiHome
import com.example.ucp2pam_0021.view.route.DestinasiLogin
import com.example.ucp2pam_0021.viewmodel.SessionViewModel
import com.example.ucp2pam_0021.viewmodel.provider.PenyediaViewModel

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val loggedIn = isLoggedIn

    if (loggedIn == null) {
        // Token masih dibaca dari DataStore
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val startDestination = remember {
            if (loggedIn) DestinasiHome.route else DestinasiLogin.route
        }

        // Proteksi rute: status login berubah -> pindah halaman dan kosongkan back stack
        LaunchedEffect(loggedIn) {
            val current = navController.currentDestination?.route ?: return@LaunchedEffect
            if (loggedIn && current == DestinasiLogin.route) {
                navController.navigate(DestinasiHome.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            } else if (!loggedIn && current != DestinasiLogin.route) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(DestinasiLogin.route) {
                LoginScreen()
            }
            composable(DestinasiHome.route) {
                HomeScreen(
                    navigateToEntry = { navController.navigate(DestinasiEntry.route) },
                    onLogout = sessionViewModel::logout,
                    onItemClick = { id -> navController.navigate(DestinasiDetail.createRoute(id)) }
                )
            }
            composable(DestinasiEntry.route) {
                EntryScreen(navigateBack = { navController.popBackStack() })
            }
            composable(
                route = DestinasiDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetail.ID_ARG) { type = NavType.IntType })
            ) {
                DetailScreen(
                    navigateBack = { navController.popBackStack() },
                    navigateToEdit = { id -> navController.navigate(DestinasiEdit.createRoute(id)) }
                )
            }
            composable(
                route = DestinasiEdit.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEdit.ID_ARG) { type = NavType.IntType })
            ) {
                EditScreen(navigateBack = { navController.popBackStack() })
            }
        }
    }
}