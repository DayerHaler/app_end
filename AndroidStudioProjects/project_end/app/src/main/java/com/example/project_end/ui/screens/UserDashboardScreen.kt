package com.example.project_end.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.project_end.model.User

@Composable
fun UserDashboardScreen(
    user: User,
    onLogout: () -> Unit,
    onCreateTicket: () -> Unit,
    onMyTickets: () -> Unit,
    onTicketClick: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bienvenido", style = MaterialTheme.typography.headlineSmall)
                    Text(user.name, style = MaterialTheme.typography.bodyMedium)
                }
                Button(onClick = onLogout) {
                    Text("Salir")
                }
            }
        }

        HorizontalDivider()

        // Tabs/Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Mis Tickets")
            }
            Button(
                onClick = { onCreateTicket(); selectedTab = 1 },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Crear")
            }
        }

        HorizontalDivider()

        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when (selectedTab) {
                0 -> MyTicketsScreen(
                    user = user,
                    onCreateTicket = { selectedTab = 1 },
                    onTicketClick = onTicketClick
                )
                1 -> Text("Crear ticket aquí", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun SupportDashboardScreen(
    user: User,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Panel de Soporte", style = MaterialTheme.typography.headlineSmall)
                Text("${user.name} (${user.role})", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onLogout) {
                Text("Salir")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Aquí irá la lista de tickets asignados a soporte",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}




