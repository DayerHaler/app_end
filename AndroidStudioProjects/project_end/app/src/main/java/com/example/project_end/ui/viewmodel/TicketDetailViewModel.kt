package com.example.project_end.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project_end.model.Ticket
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class TicketDetailViewModel @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) : ViewModel() {

    private val _ticket = MutableStateFlow<Ticket?>(null)
    val ticket: StateFlow<Ticket?> = _ticket

    fun loadTicket(ticketId: String) {
        viewModelScope.launch {
            try {
                val doc = firebaseFirestore.collection("tickets").document(ticketId).get().await()
                var ticket = doc.toObject(Ticket::class.java)
                
                // Cargar respuestas desde la subcoleción
                if (ticket != null) {
                    val responsesSnapshot = firebaseFirestore.collection("tickets").document(ticketId)
                        .collection("responses").get().await()
                    val responses = responsesSnapshot.documents.mapNotNull { responseDoc ->
                        responseDoc.toObject(com.example.project_end.model.TicketResponse::class.java)
                    }.sortedBy { it.createdAt }
                    
                    ticket = ticket.copy(responses = responses)
                }
                
                _ticket.value = ticket
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addResponse(ticketId: String, userId: String, userName: String, message: String) {
        viewModelScope.launch {
            try {
                val responseId = firebaseFirestore.collection("tickets").document(ticketId).collection("responses").document().id
                val response = mapOf(
                    "id" to responseId,
                    "ticketId" to ticketId,
                    "userId" to userId,
                    "userName" to userName,
                    "message" to message,
                    "createdAt" to System.currentTimeMillis()
                )
                firebaseFirestore.collection("tickets").document(ticketId).collection("responses")
                    .document(responseId).set(response).await()
                
                // Recargar ticket con un pequeño delay para asegurar que se guardó
                kotlinx.coroutines.delay(500)
                loadTicket(ticketId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch {
            try {
                firebaseFirestore.collection("tickets").document(ticketId)
                    .update("status", status).await()
                loadTicket(ticketId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun assignTicket(ticketId: String, userId: String) {
        viewModelScope.launch {
            try {
                firebaseFirestore.collection("tickets").document(ticketId)
                    .update("assignedToId", userId).await()
                loadTicket(ticketId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}




