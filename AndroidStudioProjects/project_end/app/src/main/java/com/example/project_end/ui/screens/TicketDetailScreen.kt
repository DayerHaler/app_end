package com.example.project_end.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project_end.model.User
import com.example.project_end.model.TicketStatus
import com.example.project_end.ui.viewmodel.TicketDetailViewModel
import com.example.project_end.repository.FirebaseTicketRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat

@Composable
fun TicketDetailScreen(
    ticketId: String,
    currentUser: User,
    onNavigateBack: () -> Unit,
    viewModel: TicketDetailViewModel = hiltViewModel()
) {
    val ticket by viewModel.ticket.collectAsState()
    var responseMessage by remember { mutableStateOf("") }
    var showAssignDialog by remember { mutableStateOf(false) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    
    val firebaseFirestore = FirebaseFirestore.getInstance()
    val firebaseAuth = FirebaseAuth.getInstance()

    // Cargar ticket
    LaunchedEffect(ticketId) {
        viewModel.loadTicket(ticketId)
    }

    // Cargar usuarios para asignar
    LaunchedEffect(Unit) {
        try {
            val snapshot = firebaseFirestore.collection("users").get().await()
            users = snapshot.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)
            }.filter { it.role.name in listOf("ADMIN", "SUPPORT") && it.id != currentUser.id }
        } catch (e: Exception) {
            // Error loading users
        }
    }

    if (ticket != null) {
        val currentTicket = ticket!!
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
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                }
                Text("Detalles del Ticket", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Ticket Info
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(currentTicket.title, style = MaterialTheme.typography.headlineSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(currentTicket.description, style = MaterialTheme.typography.bodyMedium)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Estado: ${currentTicket.status}", style = MaterialTheme.typography.labelSmall)
                                    Text("ID: ${currentTicket.id.take(8)}", style = MaterialTheme.typography.labelSmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    if (currentTicket.assignedToId != null) {
                                        Text("Asignado a:\n${currentTicket.assignedToId!!.take(8)}", 
                                            style = MaterialTheme.typography.labelSmall)
                                    } else {
                                        Text("Sin asignar", style = MaterialTheme.typography.labelSmall, 
                                            color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                // Respuestas
                if (currentTicket.responses.isNotEmpty()) {
                    item {
                        Text("Respuestas (${currentTicket.responses.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    items(currentTicket.responses) { response ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(response.userName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(SimpleDateFormat("dd/MM HH:mm").format(response.createdAt), 
                                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(response.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Acciones
            if (currentUser.role.name in listOf("ADMIN", "SUPPORT") || currentUser.id == currentTicket.creatorId) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Responder
                    OutlinedTextField(
                        value = responseMessage,
                        onValueChange = { responseMessage = it },
                        label = { Text("Escribe una respuesta...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp),
                        minLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (responseMessage.isNotBlank()) {
                                    viewModel.addResponse(
                                        ticketId = ticketId,
                                        userId = currentUser.id,
                                        userName = "${currentUser.name} (${currentUser.role})",
                                        message = responseMessage
                                    )
                                    responseMessage = ""
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = responseMessage.isNotBlank() && currentTicket.status != TicketStatus.CLOSED
                        ) {
                            Text("Responder")
                        }

                        if (currentUser.role.name in listOf("ADMIN", "SUPPORT")) {
                            Button(
                                onClick = { showAssignDialog = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Text("Asignar")
                            }
                        }
                    }

                    // Cambiar estado
                    if (currentTicket.status != TicketStatus.CLOSED) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentTicket.status != TicketStatus.IN_PROGRESS) {
                                Button(
                                    onClick = {
                                        viewModel.updateTicketStatus(ticketId, "IN_PROGRESS")
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary
                                    )
                                ) {
                                    Text("En Progreso")
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.updateTicketStatus(ticketId, "CLOSED")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Cerrar")
                            }
                        }
                    }
                }
            }
        }

        // Dialog para asignar
        if (showAssignDialog) {
            AlertDialog(
                onDismissRequest = { showAssignDialog = false },
                title = { Text("Asignar Ticket a:") },
                text = {
                    if (users.isEmpty()) {
                        Text("No hay usuarios disponibles para asignar", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(users) { user ->
                                Button(
                                    onClick = {
                                        viewModel.assignTicket(ticketId, user.id)
                                        showAssignDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("${user.name} (${user.role})")
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showAssignDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}





