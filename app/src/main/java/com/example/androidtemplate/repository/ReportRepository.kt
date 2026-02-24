package com.example.androidtemplate.repository

import com.example.androidtemplate.model.DisasterReport
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class ReportRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val reportsCollection = firestore.collection("disaster_reports")

    fun submitReport(report: DisasterReport): Flow<Result<Unit>> = flow {
        try {
            val docRef = reportsCollection.add(report).await()
            // Update the document with its auto-generated ID
            docRef.update("id", docRef.id).await()
            emit(Result.success(Unit))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    fun getAllReports(): Flow<Result<List<DisasterReport>>> = flow {
        try {
            val snapshot = reportsCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            val reports = snapshot.toObjects(DisasterReport::class.java)
            emit(Result.success(reports))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
