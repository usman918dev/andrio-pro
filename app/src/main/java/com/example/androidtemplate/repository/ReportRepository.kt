package com.example.androidtemplate.repository

import com.example.androidtemplate.model.DisasterReport
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class ReportRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val reportsCollection = firestore.collection("disaster_reports")

    fun submitReport(report: DisasterReport): Flow<Result<Unit>> = flow {
        try {
            reportsCollection.add(report).await()
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getAllReports(): Flow<Result<List<DisasterReport>>> = callbackFlow {
        val listener = reportsCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    try {
                        val reports = snapshot.documents.mapNotNull { doc ->
                            DisasterReport(
                                id = doc.id,
                                userId = doc.getString("userId") ?: "",
                                disasterType = doc.getString("disasterType") ?: "",
                                description = doc.getString("description") ?: "",
                                latitude = doc.getDouble("latitude") ?: 0.0,
                                longitude = doc.getDouble("longitude") ?: 0.0,
                                timestamp = doc.getLong("timestamp") ?: 0L
                            )
                        }
                        trySend(Result.success(reports))
                    } catch (e: Exception) {
                        trySend(Result.failure(e))
                    }
                }
            }
        awaitClose { listener.remove() }
    }
}
