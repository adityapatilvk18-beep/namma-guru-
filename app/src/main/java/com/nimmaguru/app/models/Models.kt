package com.nimmaguru.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import com.google.firebase.Timestamp

@Parcelize
data class Guru(
    val id: String = "",
    val name: String = "",
    val nameKannada: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val bioKannada: String = "",
    val village: String = "",
    val street: String = "",
    val skills: List<String> = emptyList(),
    val freeHours: List<String> = emptyList(), // e.g. ["Saturday 10AM-12PM", "Sunday 2PM-4PM"]
    val yearsOfExperience: Int = 0,
    val profession: String = "",  // e.g. "Retired Teacher", "Retired Engineer"
    val phone: String = "",
    val email: String = "",
    val userId: String = "",
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val thankYouCount: Int = 0,
    val isVerified: Boolean = false,
    val joinedDate: Timestamp? = null,
    val languages: List<String> = listOf("English", "Kannada"),
    val isFeatured: Boolean = false,
    val location: GeoPoint? = null
) : Parcelable

@Parcelize
data class GeoPoint(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) : Parcelable

@Parcelize
data class Session(
    val id: String = "",
    val guruId: String = "",
    val guruName: String = "",
    val guruPhotoUrl: String = "",
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val venue: String = "", // "Samudaya Bhavana"
    val village: String = "",
    val date: Timestamp? = null,
    val startTime: String = "",
    val endTime: String = "",
    val maxStudents: Int = 20,
    val enrolledCount: Int = 0,
    val skill: String = "",
    val isOnline: Boolean = false,
    val meetLink: String = ""
) : Parcelable

@Parcelize
data class Appreciation(
    val id: String = "",
    val fromStudentId: String = "",
    val fromStudentName: String = "",
    val fromStudentPhoto: String = "",
    val toGuruId: String = "",
    val toGuruName: String = "",
    val message: String = "",
    val messageKannada: String = "",
    val subject: String = "",
    val timestamp: Timestamp? = null,
    val likes: Int = 0,
    val isPublic: Boolean = true
) : Parcelable

@Parcelize
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val village: String = "",
    val userType: String = "student", // "student" or "guru"
    val phone: String = "",
    val language: String = "en", // "en" or "kn"
    val guruId: String = "" // linked guru profile if userType == "guru"
) : Parcelable

data class Skill(
    val name: String,
    val nameKannada: String,
    val icon: String, // emoji or drawable name
    val category: String
)

object SkillRepository {
    val allSkills = listOf(
        Skill("Mathematics", "ಗಣಿತ", "📐", "Science"),
        Skill("Science", "ವಿಜ್ಞಾನ", "🔬", "Science"),
        Skill("English", "ಆಂಗ್ಲ", "📖", "Language"),
        Skill("Kannada", "ಕನ್ನಡ", "🅺", "Language"),
        Skill("Computer Basics", "ಕಂಪ್ಯೂಟರ್", "💻", "Technology"),
        Skill("Carpentry", "ಮರಗೆಲಸ", "🪚", "Vocational"),
        Skill("Farming", "ಕೃಷಿ", "🌾", "Vocational"),
        Skill("Cooking", "ಅಡುಗೆ", "🍳", "Life Skills"),
        Skill("Music", "ಸಂಗೀತ", "🎵", "Arts"),
        Skill("Drawing", "ಚಿತ್ರಕಲೆ", "🎨", "Arts"),
        Skill("Yoga", "ಯೋಗ", "🧘", "Health"),
        Skill("History", "ಇತಿಹಾಸ", "📜", "Social"),
        Skill("Geography", "ಭೂಗೋಳ", "🗺️", "Social"),
        Skill("Electronics", "ವಿದ್ಯುನ್ಮಾನ", "⚡", "Technology"),
        Skill("Tailoring", "ಹೊಲಿಗೆ", "🪡", "Vocational")
    )
}
