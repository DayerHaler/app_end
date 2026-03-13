package com.example.project_end

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project_end.model.User
import com.example.project_end.ui.navigation.Screen
import com.example.project_end.ui.screens.LoginScreen
import com.example.project_end.ui.screens.RegisterScreen
import com.example.project_end.ui.screens.HomeScreen
import com.example.project_end.ui.screens.CreateTicketScreen
import com.example.project_end.ui.screens.TicketDetailScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import com.example.project_end.ui.theme.Project_endTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val firebaseAuth = FirebaseAuth.getInstance()
        setContent {
            Project_endTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = Screen.Login.route) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                onNavigateToRegister = {
                                    navController.navigate(Screen.Register.route)
                                },
                                onNavigateToHome = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.Register.route) {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                },
                                onCreateTicket = {
                                    navController.navigate(Screen.CreateTicket.route)
                                },
                                onMyTickets = {
                                    // Already in home, no navigation needed
                                },
                                onTicketClick = { ticketId ->
                                    navController.navigate(Screen.TicketDetail.createRoute(ticketId))
                                }
                            )
                        }
                        composable(Screen.CreateTicket.route) {
                            val userId = firebaseAuth.currentUser?.uid ?: ""
                            CreateTicketScreen(
                                userId = userId,
                                onTicketCreated = {
                                    navController.popBackStack()
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(Screen.TicketDetail.route) { backStackEntry ->
                            val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                            val currentUser = remember { mutableStateOf<User?>(null) }
                            
                            LaunchedEffect(Unit) {
                                try {
                                    val userId = firebaseAuth.currentUser?.uid ?: return@LaunchedEffect
                                    val userDoc = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                        .collection("users").document(userId).get().await()
                                    currentUser.value = userDoc.toObject(User::class.java)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                            
                            if (currentUser.value != null) {
                                TicketDetailScreen(
                                    ticketId = ticketId,
                                    currentUser = currentUser.value!!,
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
}