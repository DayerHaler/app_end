package com.example.project_end.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project_end.model.UserRole
import com.example.project_end.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onCreateTicket: () -> Unit,
    onMyTickets: () -> Unit,
    onTicketClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
    }

    if (currentUser == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        val user = currentUser!!

        when (user.role) {
            UserRole.ADMIN -> {
                AdminDashboardScreen(
                    user = user,
                    onLogout = onLogout,
                    onTicketClick = onTicketClick
                )
            }
            UserRole.SUPPORT -> {
                SupportDashboardScreen(
                    user = user,
                    onLogout = onLogout
                )
            }
            UserRole.USER -> {
                UserDashboardScreen(
                    user = user,
                    onLogout = onLogout,
                    onCreateTicket = onCreateTicket,
                    onMyTickets = onMyTickets,
                    onTicketClick = onTicketClick
                )
            }
        }
    }
}







