package com.mahasiswa.aplikasiberita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mahasiswa.aplikasiberita.navigation.Screen
import com.mahasiswa.aplikasiberita.ui.screen.*
import com.mahasiswa.aplikasiberita.ui.screen.admin.*
import com.mahasiswa.aplikasiberita.ui.theme.AplikasiBeritaTheme
import com.mahasiswa.aplikasiberita.viewmodel.AuthViewModel
import com.mahasiswa.aplikasiberita.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AplikasiBeritaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = viewModel()
                    val newsViewModel: NewsViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route
                    ) {
                        // Auth Screens
                        composable(Screen.Login.route) {
                            LoginScreen(
                                authViewModel = authViewModel,
                                onLoginSuccess = { isAdmin ->
                                    if (isAdmin) {
                                        navController.navigate(Screen.AdminDashboard.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate(Screen.Register.route)
                                }
                            )
                        }

                        composable(Screen.Register.route) {
                            RegisterScreen(
                                authViewModel = authViewModel,
                                onRegisterSuccess = {
                                    navController.popBackStack()
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // User Screens
                        composable(Screen.Home.route) {
                            HomeScreen(
                                newsViewModel = newsViewModel,
                                onNewsClick = { newsId ->
                                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                                },
                                onAddNewsClick = {
                                    navController.navigate(Screen.AddNews.route)
                                },
                                onProfileClick = {
                                    navController.navigate(Screen.Profile.route)
                                }
                            )
                        }

                        composable(
                            route = Screen.NewsDetail.route,
                            arguments = listOf(navArgument("newsId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val newsId = backStackEntry.arguments?.getInt("newsId") ?: 0
                            NewsDetailScreen(
                                newsId = newsId,
                                newsViewModel = newsViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Screen.AddNews.route) {
                            AddNewsScreen(
                                newsViewModel = newsViewModel,
                                authViewModel = authViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                authViewModel = authViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Admin Screens
                        composable(Screen.AdminDashboard.route) {
                            AdminDashboardScreen(
                                newsViewModel = newsViewModel,
                                authViewModel = authViewModel,
                                onAddNewsClick = {
                                    navController.navigate(Screen.AdminAddNews.route)
                                },
                                onManageNewsClick = {
                                    navController.navigate(Screen.AdminManageNews.route)
                                },
                                onPendingNewsClick = {
                                    navController.navigate(Screen.AdminPendingNews.route)
                                },
                                onProfileClick = {
                                    navController.navigate(Screen.Profile.route)
                                }
                            )
                        }

                        composable(Screen.AdminAddNews.route) {
                            AddNewsScreen(
                                newsViewModel = newsViewModel,
                                authViewModel = authViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Screen.AdminPendingNews.route) {
                            AdminPendingNewsScreen(
                                newsViewModel = newsViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Screen.AdminManageNews.route) {
                            AdminManageNewsScreen(
                                newsViewModel = newsViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onEditNews = { newsId ->
                                    navController.navigate(Screen.AdminEditNews.createRoute(newsId))
                                }
                            )
                        }

                        composable(
                            route = Screen.AdminEditNews.route,
                            arguments = listOf(navArgument("newsId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val newsId = backStackEntry.arguments?.getInt("newsId") ?: 0
                            AdminEditNewsScreen(
                                newsId = newsId,
                                newsViewModel = newsViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}