package com.example.project_end.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.project_end.ui.viewmodel.TicketViewModel
import com.example.project_end.ui.viewmodel.CreateTicketState

@Composable
fun CreateTicketScreen(
    userId: String,
    onTicketCreated: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: TicketViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val createState by viewModel.createTicketState.collectAsState()

    LaunchedEffect(createState) {
        if (createState is CreateTicketState.Success) {
            onTicketCreated()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Crear Ticket", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onNavigateBack) {
                Text("✕")
            }
        }

        HorizontalDivider()

        // Form
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            enabled = createState !is CreateTicketState.Loading
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            enabled = createState !is CreateTicketState.Loading
        )

        // Error message
        if (createState is CreateTicketState.Error) {
            Text(
                "❌ ${(createState as CreateTicketState.Error).message}",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Button
        Button(
            onClick = {
                viewModel.createTicket(title, description, userId)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = createState !is CreateTicketState.Loading && title.isNotEmpty() && description.isNotEmpty()
        ) {
            if (createState is CreateTicketState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text("Crear Ticket")
        }
    }
}


