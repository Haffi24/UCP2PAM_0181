package com.example.ucp2pam_0181.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0181.TernakApplication
import com.example.ucp2pam_0181.view.DetailHewanScreen
import com.example.ucp2pam_0181.view.EditHewanScreen
import com.example.ucp2pam_0181.view.HomeScreen
import com.example.ucp2pam_0181.view.KatalogScreen
import com.example.ucp2pam_0181.view.LoginScreen
import com.example.ucp2pam_0181.view.RegisterScreen
import com.example.ucp2pam_0181.view.TambahHewanScreen

@Composable
fun TernakApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as TernakApplication
    val startDestination = if (app.container.sessionManager.isLoggedIn()) {
        DestinasiHome.route
    } else {
        DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(route = DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = DestinasiHome.route) {
            HomeScreen(
                onNavigateToKatalog = {
                    navController.navigate(DestinasiKatalog.route)
                },
                onNavigateToTambah = {
                    navController.navigate(DestinasiTambahHewan.route)
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(route = DestinasiKatalog.route) {
            KatalogScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToTambah = {
                    navController.navigate(DestinasiTambahHewan.route)
                },
                onNavigateToDetail = { hewanId ->
                    navController.navigate("${DestinasiDetailHewan.route}/$hewanId")
                }
            )
        }

        composable(route = DestinasiTambahHewan.route) {
            TambahHewanScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSimpanSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetailHewan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailHewan.ID_HEWAN_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            DetailHewanScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { hewanId ->
                    navController.navigate("${DestinasiEditHewan.route}/$hewanId")
                },
                onDeleteSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiEditHewan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditHewan.ID_HEWAN_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            EditHewanScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUpdateSuccess = {
                    navController.popBackStack(
                        route = DestinasiKatalog.route,
                        inclusive = false
                    )
                }
            )
        }
    }
}