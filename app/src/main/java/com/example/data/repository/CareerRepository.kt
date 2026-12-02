package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CareerSave
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CareerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para guardar tu club.")
    }

    fun observeCareers(userId: String): Flow<List<CareerSave>> = flow {
        require(userId.isNotBlank()) { "El identificador de usuario no puede estar vacío." }
        val path = "users/$userId/careers"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("careers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CareerSave::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCareer(career: CareerSave): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/careers"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("careers").document()
            docPath = docRef.path
            docRef.set(career.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCareer(career: CareerSave): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/careers/${career.id}"
        return try {
            val uid = requireUserId()
            require(career.id.isNotBlank()) { "El ID de la carrera no puede estar vacío." }
            val docRef = db.collection("users").document(uid).collection("careers").document(career.id)
            docPath = docRef.path
            docRef.update(career.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCareer(careerId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/careers/$careerId"
        return try {
            val uid = requireUserId()
            require(careerId.isNotBlank()) { "El ID de la carrera no puede estar vacío." }
            val docRef = db.collection("users").document(uid).collection("careers").document(careerId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
