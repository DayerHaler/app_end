package com.example.project_end.repository

import com.example.project_end.model.Ticket
import com.example.project_end.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String, name: String): Result<User>
    suspend fun logout()
    val isUserLoggedIn: Boolean
}

interface TicketRepository {
    fun getTickets(): Flow<List<Ticket>>
    fun getMyTickets(userId: String): Flow<List<Ticket>>
    fun getAssignedTickets(userId: String): Flow<List<Ticket>>
    suspend fun createTicket(title: String, description: String, creatorId: String): Result<Unit>
    suspend fun updateTicketStatus(ticketId: String, status: String): Result<Unit>
    suspend fun assignTicket(ticketId: String, userId: String): Result<Unit>
}

