package com.example.pc02cercado24100141.data.repository

import android.util.Log
import com.example.pc02cercado24100141.data.api.ExchangeRateClient
import com.example.pc02cercado24100141.data.model.ConversionRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirebaseRepository {
    private const val API_KEY = "77cb8b50c2b841063b4d6183"

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val hardcodedRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.925,
        "PEN" to 3.75,
        "GBP" to 0.79,
        "JPY" to 149.5
    )

    private var liveRates: Map<String, Double> = hardcodedRates

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Login failed", e)
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    suspend fun fetchRatesFromApi(): Result<Map<String, Double>> {
        return try {
            val response = ExchangeRateClient.service.getRates(API_KEY)
            if (response.result == "success") {
                liveRates = response.conversion_rates
                Log.d("FirebaseRepository", "Rates fetched from API: ${liveRates.size} currencies")
                Result.success(liveRates)
            } else {
                Log.w("FirebaseRepository", "API returned: ${response.result}")
                Result.failure(Exception("API error: ${response.result}"))
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "API call failed, using hardcoded rates", e)
            liveRates = hardcodedRates
            Result.failure(e)
        }
    }

    suspend fun initRatesInFirestore() {
        fetchRatesFromApi()
        try {
            db.collection("rates").document("latest")
                .set(mapOf("rates" to liveRates, "updatedAt" to System.currentTimeMillis()))
                .await()
            Log.d("FirebaseRepository", "Rates saved to Firestore")
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Save rates to Firestore failed", e)
        }
    }

    fun getRates(): Map<String, Double> = liveRates

    suspend fun saveConversion(record: ConversionRecord): Result<Unit> {
        return try {
            db.collection("conversions")
                .add(record)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Save conversion failed", e)
            Result.failure(e)
        }
    }

    suspend fun getConversionHistory(): Result<List<ConversionRecord>> {
        return try {
            val userId = getCurrentUserId() ?: throw Exception("User not authenticated")
            val snapshot = db.collection("conversions")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val records = snapshot.documents.mapNotNull { doc ->
                doc.toObject(ConversionRecord::class.java)
            }
            Result.success(records)
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Get history failed", e)
            Result.failure(e)
        }
    }
}
