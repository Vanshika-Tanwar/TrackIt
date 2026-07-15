package com.example.trackit.data.repository

import androidx.lifecycle.ViewModel
import com.example.trackit.data.model.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ApplicationRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val uid: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("No signed-in user")

    private fun applicationsCollection() =
        firestore.collection("users").document(uid).collection("applications")

    //Live updates for HomeScreen -> Firestore pushes changes automatically
    fun getApplications(): Flow<List<Application>> = callbackFlow {
        val listener = applicationsCollection().addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val applications = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Application::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            trySend(applications)
        }
        awaitClose { listener.remove() }
    }
    //One-time fetch for WorkManager : no need for a live listener in a background job
    suspend fun getApplicationsOnce():List<Application>{
        val snapshot = applicationsCollection().get().await()
        return  snapshot.documents.mapNotNull { doc ->
            doc.toObject(Application::class.java)?.copy(id = doc.id)
        }
    }
    suspend fun addApplication(application: Application) {
        applicationsCollection().add(application).await()
    }

    suspend fun updateApplication(application: Application) {
        applicationsCollection().document(application.id).set(application).await()
    }

    suspend fun deleteApplication(applicationId: String) {
        applicationsCollection().document(applicationId).delete().await()
    }


}