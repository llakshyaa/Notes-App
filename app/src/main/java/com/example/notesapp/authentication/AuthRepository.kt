package com.example.notesapp.authentication



import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun signup(email: String, password: String): FirebaseUser {
        return auth.createUserWithEmailAndPassword(email, password)
            .await().user ?: throw Exception("User creation failed")
    }

    suspend fun login(email: String, password: String): FirebaseUser {
        return auth.signInWithEmailAndPassword(email, password)
            .await().user ?: throw Exception("Login failed")
    }

    fun logout() {
        auth.signOut()
    }
}