package com.nimmaguru.app.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.models.Guru
import com.nimmaguru.app.models.Session
import com.nimmaguru.app.models.User
import kotlinx.coroutines.tasks.await

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val gurusRef = db.collection("gurus")
    private val sessionsRef = db.collection("sessions")
    private val appreciationsRef = db.collection("appreciations")
    private val usersRef = db.collection("users")

    // ─── GURUS ───────────────────────────────────────────────────
    suspend fun getAllGurus(): Result<List<Guru>> = try {
        val snapshot = gurusRef.orderBy("rating", Query.Direction.DESCENDING).get().await()
        Result.Success(snapshot.toObjects(Guru::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getFeaturedGurus(): Result<List<Guru>> = try {
        val snapshot = gurusRef
            .whereEqualTo("isFeatured", true)
            .orderBy("thankYouCount", Query.Direction.DESCENDING)
            .limit(10).get().await()
        Result.Success(snapshot.toObjects(Guru::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun searchGurusBySkill(skill: String): Result<List<Guru>> = try {
        val snapshot = gurusRef
            .whereArrayContains("skills", skill)
            .orderBy("rating", Query.Direction.DESCENDING)
            .get().await()
        Result.Success(snapshot.toObjects(Guru::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun searchGurusByVillage(village: String): Result<List<Guru>> = try {
        val snapshot = gurusRef
            .whereEqualTo("village", village)
            .get().await()
        Result.Success(snapshot.toObjects(Guru::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getGuruById(id: String): Result<Guru> = try {
        val doc = gurusRef.document(id).get().await()
        val guru = doc.toObject(Guru::class.java)
        if (guru != null) Result.Success(guru) else Result.Error(Exception("Guru not found"))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun saveGuru(guru: Guru): Result<String> = try {
        val ref = if (guru.id.isEmpty()) gurusRef.document() else gurusRef.document(guru.id)
        val updated = guru.copy(id = ref.id)
        ref.set(updated).await()
        Result.Success(ref.id)
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getTopGurusForWallOfFame(): Result<List<Guru>> = try {
        val snapshot = gurusRef
            .orderBy("thankYouCount", Query.Direction.DESCENDING)
            .limit(20).get().await()
        Result.Success(snapshot.toObjects(Guru::class.java))
    } catch (e: Exception) { Result.Error(e) }

    // ─── SESSIONS ─────────────────────────────────────────────────
    suspend fun getUpcomingSessions(): Result<List<Session>> = try {
        val snapshot = sessionsRef
            .orderBy("date", Query.Direction.ASCENDING)
            .limit(50).get().await()
        Result.Success(snapshot.toObjects(Session::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getSessionsByGuru(guruId: String): Result<List<Session>> = try {
        val snapshot = sessionsRef
            .whereEqualTo("guruId", guruId)
            .orderBy("date", Query.Direction.ASCENDING)
            .get().await()
        Result.Success(snapshot.toObjects(Session::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun saveSession(session: Session): Result<String> = try {
        val ref = if (session.id.isEmpty()) sessionsRef.document() else sessionsRef.document(session.id)
        val updated = session.copy(id = ref.id)
        ref.set(updated).await()
        Result.Success(ref.id)
    } catch (e: Exception) { Result.Error(e) }

    // ─── APPRECIATIONS ────────────────────────────────────────────
    suspend fun getAppreciationsForGuru(guruId: String): Result<List<Appreciation>> = try {
        val snapshot = appreciationsRef
            .whereEqualTo("toGuruId", guruId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        Result.Success(snapshot.toObjects(Appreciation::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getAllPublicAppreciations(): Result<List<Appreciation>> = try {
        val snapshot = appreciationsRef
            .whereEqualTo("isPublic", true)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50).get().await()
        Result.Success(snapshot.toObjects(Appreciation::class.java))
    } catch (e: Exception) { Result.Error(e) }

    suspend fun postAppreciation(appreciation: Appreciation): Result<String> = try {
        val ref = appreciationsRef.document()
        val updated = appreciation.copy(id = ref.id)
        ref.set(updated).await()
        // Increment guru's thankYouCount
        gurusRef.document(appreciation.toGuruId)
            .update("thankYouCount", com.google.firebase.firestore.FieldValue.increment(1)).await()
        Result.Success(ref.id)
    } catch (e: Exception) { Result.Error(e) }

    // ─── USERS ────────────────────────────────────────────────────
    suspend fun saveUser(user: User): Result<Unit> = try {
        usersRef.document(user.uid).set(user).await()
        Result.Success(Unit)
    } catch (e: Exception) { Result.Error(e) }

    suspend fun getUser(uid: String): Result<User> = try {
        val doc = usersRef.document(uid).get().await()
        val user = doc.toObject(User::class.java)
        if (user != null) Result.Success(user) else Result.Error(Exception("User not found"))
    } catch (e: Exception) { Result.Error(e) }

    // ─── SEED DEMO DATA ──────────────────────────────────────────
    suspend fun seedDemoData() {
        val demoGurus = listOf(
            Guru(
                name = "Rajappa Gowda", nameKannada = "ರಾಜಪ್ಪ ಗೌಡ",
                bio = "Retired Mathematics teacher with 35 years of experience at Government High School.",
                bioKannada = "ಸರ್ಕಾರಿ ಪ್ರೌಢ ಶಾಲೆಯಲ್ಲಿ 35 ವರ್ಷಗಳ ಅನುಭವ ಹೊಂದಿರುವ ನಿವೃತ್ತ ಗಣಿತ ಶಿಕ್ಷಕ.",
                village = "Kolar", street = "Gandhi Nagar",
                skills = listOf("Mathematics", "Science"), profession = "Retired Teacher",
                yearsOfExperience = 35, rating = 4.9f, reviewCount = 47, thankYouCount = 128,
                freeHours = listOf("Saturday 10AM-12PM", "Sunday 9AM-11AM"),
                isVerified = true, isFeatured = true, languages = listOf("Kannada", "English")
            ),
            Guru(
                name = "Savitha Rao", nameKannada = "ಸವಿತಾ ರಾವ್",
                bio = "Retired software engineer from ISRO. Passionate about teaching computer basics to rural youth.",
                bioKannada = "ISRO ದಿಂದ ನಿವೃತ್ತ ಸಾಫ್ಟ್‌ವೇರ್ ಇಂಜಿನಿಯರ್. ಗ್ರಾಮೀಣ ಯುವಕರಿಗೆ ಕಂಪ್ಯೂಟರ್ ಕಲಿಸಲು ಉತ್ಸಾಹ.",
                village = "Mysuru", street = "Saraswathipuram",
                skills = listOf("Computer Basics", "Electronics", "Mathematics"), profession = "Retired Engineer",
                yearsOfExperience = 28, rating = 4.8f, reviewCount = 34, thankYouCount = 95,
                freeHours = listOf("Saturday 2PM-4PM", "Sunday 10AM-12PM"),
                isVerified = true, isFeatured = true, languages = listOf("Kannada", "English")
            ),
            Guru(
                name = "Lakshmamma", nameKannada = "ಲಕ್ಷ್ಮಮ್ಮ",
                bio = "Retired Kannada teacher and folk artist, teaching language and traditional arts.",
                bioKannada = "ನಿವೃತ್ತ ಕನ್ನಡ ಶಿಕ್ಷಕಿ ಮತ್ತು ಜಾನಪದ ಕಲಾವಿದೆ.",
                village = "Mandya", street = "Mysuru Road",
                skills = listOf("Kannada", "Drawing", "Music"), profession = "Retired Teacher",
                yearsOfExperience = 30, rating = 4.7f, reviewCount = 29, thankYouCount = 82,
                freeHours = listOf("Sunday 9AM-12PM"),
                isVerified = true, isFeatured = true, languages = listOf("Kannada")
            )
        )
        demoGurus.forEach { guru ->
            val ref = gurusRef.document()
            ref.set(guru.copy(id = ref.id)).await()
        }
    }
}
