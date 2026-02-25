package com.example.androidtemplate.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    fun isUserLoggedIn(): Boolean = firebaseAuth.currentUser != null

    fun loginWithEmail(email: String, password: String): Flow<Result<FirebaseUser>> = flow {
        try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                emit(Result.success(user))
            } else {
                emit(Result.failure(Exception("Authentication failed: user is null")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun registerWithEmail(username: String, email: String, password: String): Flow<Result<FirebaseUser>> = flow {
        try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(username)
                    .build()
                user.updateProfile(profileUpdate).await()
                emit(Result.success(user))
            } else {
                emit(Result.failure(Exception("Registration failed: user is null")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun logout() {
        firebaseAuth.signOut()
    }
}
