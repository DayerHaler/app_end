package com.example.project_end.repository

import com.example.project_end.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.delay
import javax.inject.Inject

class MockAuthRepository @Inject constructor() : AuthRepository {
    override fun getCurrentUser(): Flow<User?> = MutableStateFlow(null)

    override suspend fun login(email: String, password: String): Result<User> {
        delay(1000) // Simulate network delay
        if (email == "admin@test.com") {
            return Result.success(User("1", email, com.example.project_end.model.UserRole.ADMIN, "Admin User"))
        }
        return Result.success(User("2", email, com.example.project_end.model.UserRole.USER, "Test User"))
    }

    override suspend fun register(email: String, password: String, name: String): Result<User> {
        delay(1000)
        return Result.success(User("3", email, com.example.project_end.model.UserRole.USER, name))
    }

    override suspend fun logout() {
        // No-op for mock
    }

    override val isUserLoggedIn: Boolean = false
}

