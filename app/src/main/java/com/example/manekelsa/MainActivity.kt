package com.example.manekelsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.manekelsa.ui.screens.*
import com.example.manekelsa.ui.theme.ManeKelsaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ManeKelsaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "login") {
                        composable("login") {
                            LoginScreen(
                                onNavigateToWorkerHome = { navController.navigate("workerHome") { popUpTo("login") { inclusive = true } } },
                                onNavigateToEmployerHome = { navController.navigate("employerHome") { popUpTo("login") { inclusive = true } } },
                                onNavigateToProfile = { navController.navigate("workerProfile") { popUpTo("login") { inclusive = true } } }
                            )
                        }
                        composable("workerHome") {
                            AvailabilityScreen(
                                onNavigateToProfile = { navController.navigate("workerProfile") },
                                onNavigateToLogin = { navController.navigate("login") { popUpTo("login") { inclusive = true } } },
                                onNavigateToSearch = { navController.navigate("search") },
                                onNavigateToCalendar = { navController.navigate("calendar") }
                            )
                        }
                        composable("workerProfile") {
                            ProfileScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onSaveSuccess = { navController.navigate("workerHome") { popUpTo("workerProfile") { inclusive = true } } }
                            )
                        }
                        composable("employerHome") {
                            EmployerHomeScreen(
                                onWorkerSelected = { workerId ->
                                    navController.navigate("workerDetail/$workerId")
                                },
                                onNavigateToLogin = { navController.navigate("login") { popUpTo("login") { inclusive = true } } },
                                onNavigateToSearch = { navController.navigate("search") },
                                onNavigateToCalendar = { navController.navigate("calendar") }
                            )
                        }
                        composable(
                            route = "workerDetail/{workerId}",
                            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val workerId = backStackEntry.arguments?.getString("workerId") ?: ""
                            WorkerDetailScreen(
                                workerId = workerId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("search") {
                            SearchScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable("calendar") {
                            CalendarScreen(onNavigateBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
