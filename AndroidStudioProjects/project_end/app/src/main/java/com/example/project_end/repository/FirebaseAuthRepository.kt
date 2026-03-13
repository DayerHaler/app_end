package com.example.project_end.repository

import com.example.project_end.model.User
import com.example.project_end.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)

    override fun getCurrentUser(): Flow<User?> = _currentUser

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: throw Exception("User ID not found")
            
            // Intentar obtener el documento del usuario
            val userDoc = firebaseFirestore.collection("users").document(userId).get().await()
            
            val user = if (userDoc.exists()) {
                userDoc.toObject(User::class.java) ?: throw Exception("User data is null")
            } else {
                // Si no existe, crear un nuevo documento con los datos de Firebase Auth
                val newUser = User(
                    id = userId,
                    email = email,
                    role = UserRole.USER,
                    name = authResult.user?.displayName ?: "Usuario"
                )
                firebaseFirestore.collection("users").document(userId).set(newUser).await()
                newUser
            }
            
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Error al iniciar sesión: ${e.message}"))
        }
    }

    override suspend fun register(email: String, password: String, name: String): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: throw Exception("User ID not found")
            
            val user = User(
                id = userId,
                email = email,
                role = UserRole.USER,
                name = name
            )
            
            firebaseFirestore.collection("users").document(userId).set(user).await()
            
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Error al registrarse: ${e.message}"))
        }
    }

    override suspend fun logout() {
        firebaseAuth.signOut()
        _currentUser.value = null
    }

    override val isUserLoggedIn: Boolean
        get() = firebaseAuth.currentUser != null
}


