package com.example.project_end.repository

import com.example.project_end.model.Ticket
import com.example.project_end.model.TicketResponse
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseTicketRepository @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) : TicketRepository {

    override fun getTickets(): Flow<List<Ticket>> = flow {
        try {
            val snapshot = firebaseFirestore.collection("tickets").get().await()
            val tickets = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Ticket::class.java)
            }
            emit(tickets)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun getMyTickets(userId: String): Flow<List<Ticket>> = flow {
        try {
            val snapshot = firebaseFirestore.collection("tickets")
                .whereEqualTo("creatorId", userId)
                .get()
                .await()
            val tickets = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Ticket::class.java)
            }
            emit(tickets)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun getAssignedTickets(userId: String): Flow<List<Ticket>> = flow {
        try {
            val snapshot = firebaseFirestore.collection("tickets")
                .whereEqualTo("assignedToId", userId)
                .get()
                .await()
            val tickets = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Ticket::class.java)
            }
            emit(tickets)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    suspend fun getTicketDetail(ticketId: String): Result<Ticket> {
        return try {
            val doc = firebaseFirestore.collection("tickets").document(ticketId).get().await()
            val ticket = doc.toObject(Ticket::class.java) ?: throw Exception("Ticket not found")
            
            // Cargar respuestas
            val responsesSnapshot = firebaseFirestore.collection("tickets").document(ticketId)
                .collection("responses").get().await()
            val responses = responsesSnapshot.documents.mapNotNull { doc ->
                doc.toObject(TicketResponse::class.java)
            }
            
            Result.success(ticket.copy(responses = responses))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTicket(title: String, description: String, creatorId: String): Result<Unit> {
        return try {
            val ticket = Ticket(
                id = firebaseFirestore.collection("tickets").document().id,
                title = title,
                description = description,
                creatorId = creatorId
            )
            firebaseFirestore.collection("tickets").document(ticket.id).set(ticket).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTicketStatus(ticketId: String, status: String): Result<Unit> {
        return try {
            firebaseFirestore.collection("tickets").document(ticketId)
                .update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun assignTicket(ticketId: String, userId: String): Result<Unit> {
        return try {
            firebaseFirestore.collection("tickets").document(ticketId)
                .update("assignedToId", userId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addResponse(ticketId: String, userId: String, userName: String, message: String): Result<Unit> {
        return try {
            val response = TicketResponse(
                id = firebaseFirestore.collection("tickets").document(ticketId).collection("responses").document().id,
                ticketId = ticketId,
                userId = userId,
                userName = userName,
                message = message
            )
            firebaseFirestore.collection("tickets").document(ticketId).collection("responses")
                .document(response.id).set(response).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


