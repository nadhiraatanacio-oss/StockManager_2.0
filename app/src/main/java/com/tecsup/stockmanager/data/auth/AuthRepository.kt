package com.tecsup.stockmanager.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun usuarioActual() = firebaseAuth.currentUser

    fun haySesionActiva(): Boolean = firebaseAuth.currentUser != null

    fun uidActual(): String = firebaseAuth.currentUser?.uid ?: "local"

    suspend fun iniciarSesion(correo: String, contrasena: String): Result<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(correo, contrasena).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapearError(e)))
        }
    }

    suspend fun registrar(correo: String, contrasena: String): Result<Unit> {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(correo, contrasena).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapearError(e)))
        }
    }

    fun cerrarSesion() {
        firebaseAuth.signOut()
    }

    private fun mapearError(e: Exception): String = when (e) {
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo."
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta registrada con ese correo."
        is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres."
        else -> e.message ?: "Ocurrió un error de autenticación."
    }
}
