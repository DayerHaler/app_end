package com.example.project_end.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project_end.model.User
import com.example.project_end.model.TicketStatus
import com.example.project_end.ui.viewmodel.TicketViewModel

@Composable
fun AdminDashboardScreen(
    user: User,
    onLogout: () -> Unit,
    onTicketClick: (String) -> Unit,
    viewModel: TicketViewModel = hiltViewModel()
) {
    val tickets by viewModel.tickets.collectAsState()
    var selectedFilter by remember { mutableStateOf(TicketStatus.OPEN) }
    var showAll by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.loadAllTickets()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Panel de Administrador", style = MaterialTheme.typography.headlineSmall)
                Text("${user.name} (${user.role})", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onLogout) {
                Text("Salir")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Filter buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterButton("Todos", showAll) {
                showAll = true
                viewModel.loadAllTickets()
            }
            FilterButton("Abiertos", selectedFilter == TicketStatus.OPEN && !showAll) {
                showAll = false
                selectedFilter = TicketStatus.OPEN
            }
            FilterButton("En Progreso", selectedFilter == TicketStatus.IN_PROGRESS && !showAll) {
                showAll = false
                selectedFilter = TicketStatus.IN_PROGRESS
            }
            FilterButton("Resueltos", selectedFilter == TicketStatus.RESOLVED && !showAll) {
                showAll = false
                selectedFilter = TicketStatus.RESOLVED
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tickets list
        if (tickets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
            ) {
                Text("No hay tickets", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tickets) { ticket ->
                    // Filtrar por estado seleccionado
                    if (showAll || ticket.status == selectedFilter) {
                        AdminTicketCard(
                            ticket = ticket,
                            onClick = { onTicketClick(ticket.id) },
                            onStatusChange = { status ->
                                viewModel.updateTicketStatus(ticket.id, status.name, shouldReload = true)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.height(36.dp)
    ) {
        Text(label)
    }
}

@Composable
fun AdminTicketCard(
    ticket: com.example.project_end.model.Ticket,
    onClick: () -> Unit,
    onStatusChange: (TicketStatus) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(ticket.title, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(ticket.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Estado visual
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(
                        when (ticket.status) {
                            TicketStatus.OPEN -> MaterialTheme.colorScheme.errorContainer
                            TicketStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiaryContainer
                            TicketStatus.RESOLVED -> MaterialTheme.colorScheme.primaryContainer
                            TicketStatus.CLOSED -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Estado: ${ticket.status}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(8.dp)
                )
                if (ticket.assignedToId != null) {
                    Text(
                        "Asignado",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(8.dp)
                    )
                } else {
                    Text(
                        "Sin asignar",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { 
                        onStatusChange(TicketStatus.IN_PROGRESS)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    enabled = ticket.status != TicketStatus.IN_PROGRESS
                ) {
                    Text("Progreso")
                }
                Button(
                    onClick = { 
                        onStatusChange(TicketStatus.RESOLVED)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    enabled = ticket.status != TicketStatus.RESOLVED
                ) {
                    Text("Resolver")
                }
            }
        }
    }
}




