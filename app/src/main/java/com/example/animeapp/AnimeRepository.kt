package com.example.animeapp

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AnimeRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun register(email: String, password: String) = try {
        val res = auth.createUserWithEmailAndPassword(email, password).await()
        Result.success(res.user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun login(email: String, password: String) = try {
        val res = auth.signInWithEmailAndPassword(email, password).await()
        Result.success(res.user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun currentUserId(): String? = auth.currentUser?.uid

    fun signOut() { auth.signOut() }

    suspend fun getAnimes(): Result<List<Anime>> = try {
        val snapshot = db.collection("animes").get().await()
        val list = snapshot.documents.map { doc ->
            Anime(
                id = doc.id,
                title = doc.getString("title") ?: "",
                imageUrl = doc.getString("imageUrl") ?: "",
                chapters = (doc.getLong("chapters") ?: 0).toInt(),
                summary = doc.getString("summary") ?: ""
            )
        }
        Result.success(list)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun setFavorite(userId: String, animeId: String, favorite: Boolean) {
        val ref = db.collection("users").document(userId).collection("favorites").document(animeId)
        if (favorite) ref.set(mapOf("addedAt" to System.currentTimeMillis())).await()
        else ref.delete().await()
    }

    suspend fun getFavoritesIds(userId: String): List<String> {
        val snap = db.collection("users").document(userId).collection("favorites").get().await()
        return snap.documents.map { it.id }
    }
}
