package com.example.project_end.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_end.model.Ticket
import com.example.project_end.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TicketViewModel @Inject constructor(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets

    private val _createTicketState = MutableStateFlow<CreateTicketState>(CreateTicketState.Idle)
    val createTicketState: StateFlow<CreateTicketState> = _createTicketState

    fun loadMyTickets(userId: String) {
        viewModelScope.launch {
            ticketRepository.getMyTickets(userId).collect { tickets ->
                _tickets.value = tickets
            }
        }
    }

    fun loadAllTickets() {
        viewModelScope.launch {
            ticketRepository.getTickets().collect { tickets ->
                _tickets.value = tickets.sortedByDescending { it.createdAt }
            }
        }
    }

    fun loadAssignedTickets(userId: String) {
        viewModelScope.launch {
            ticketRepository.getAssignedTickets(userId).collect { tickets ->
                _tickets.value = tickets
            }
        }
    }

    fun createTicket(title: String, description: String, userId: String) {
        if (title.isBlank() || description.isBlank()) {
            _createTicketState.value = CreateTicketState.Error("Complete todos los campos")
            return
        }

        viewModelScope.launch {
            _createTicketState.value = CreateTicketState.Loading
            val result = ticketRepository.createTicket(title, description, userId)
            if (result.isSuccess) {
                _createTicketState.value = CreateTicketState.Success
                loadMyTickets(userId)
            } else {
                _createTicketState.value = CreateTicketState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    fun updateTicketStatus(ticketId: String, status: String, shouldReload: Boolean = true) {
        viewModelScope.launch {
            val result = ticketRepository.updateTicketStatus(ticketId, status)
            if (result.isSuccess && shouldReload) {
                // Recargar todos los tickets después de actualizar
                loadAllTickets()
            }
        }
    }

    fun assignTicket(ticketId: String, userId: String) {
        viewModelScope.launch {
            val result = ticketRepository.assignTicket(ticketId, userId)
            if (result.isSuccess) {
                loadAllTickets()
            }
        }
    }

    fun resetCreateState() {
        _createTicketState.value = CreateTicketState.Idle
    }
}

sealed class CreateTicketState {
    object Idle : CreateTicketState()
    object Loading : CreateTicketState()
    object Success : CreateTicketState()
    data class Error(val message: String) : CreateTicketState()
}


