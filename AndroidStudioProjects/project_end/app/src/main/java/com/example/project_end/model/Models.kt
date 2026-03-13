package com.example.project_end.model

enum class UserRole {
    ADMIN,
    SUPPORT,
    USER
}

data class User(
    val id: String = "",
    val email: String = "",
    val role: UserRole = UserRole.USER,
    val name: String = ""
)

enum class TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}

data class TicketResponse(
    val id: String = "",
    val ticketId: String = "",
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Ticket(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val creatorId: String = "",
    val assignedToId: String? = null,
    val status: TicketStatus = TicketStatus.OPEN,
    val responses: List<TicketResponse> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)


