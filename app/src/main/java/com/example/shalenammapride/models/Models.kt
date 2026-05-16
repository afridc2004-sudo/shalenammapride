package com.example.shalenammapride.models

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class DailyMeal(
    val date: String = "",
    val menuKannada: List<String> = emptyList(),
    val menuEnglish: List<String> = emptyList(),
    val tomorrowMenuKan: String = "",
    val tomorrowMenuEng: String = "",
    val imageUrl: String = "",
    val updatedTimestamp: Long = 0,
    val isUpdated: Boolean = true
)

@IgnoreExtraProperties
data class Facility(
    val id: String = "",
    val nameKannada: String = "",
    val nameEnglish: String = "",
    val descriptionKannada: String = "",
    val descriptionEnglish: String = "",
    val imageUrls: List<String> = emptyList(),
    val iconType: String = "Classroom" // Classroom, Lab, Library, Toilet, Playground, ComputerLab
)

@IgnoreExtraProperties
data class StudentStar(
    val id: String = "",
    val name: String = "",
    val grade: String = "",
    val achievementKannada: String = "",
    val achievementEnglish: String = "",
    val imageUrl: String = "",
    val category: String = "Student of the Week" // Student of the Week, Sports Winner, etc.
)

@IgnoreExtraProperties
data class Update(
    val id: String = "",
    val titleKan: String = "",
    val titleEng: String = "",
    val descriptionKan: String = "",
    val descriptionEng: String = "",
    val date: String = "",
    val time: String = "",
    val imageUrl: String = "",
    val type: String = "Meal" // Meal, Facility, Star, Event
)

@IgnoreExtraProperties
data class Feedback(
    val id: String = "",
    val message: String = "",
    val isAnonymous: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@IgnoreExtraProperties
data class GalleryImage(
    val id: String = "",
    val imageUrl: String = "",
    val captionKan: String = "",
    val captionEng: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@IgnoreExtraProperties
data class Notice(
    val id: String = "",
    val titleKan: String = "",
    val titleEng: String = "",
    val messageKan: String = "",
    val messageEng: String = "",
    val date: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isUrgent: Boolean = false
)

@IgnoreExtraProperties
data class SchoolEvent(
    val id: String = "",
    val titleKan: String = "",
    val titleEng: String = "",
    val descriptionKan: String = "",
    val descriptionEng: String = "",
    val date: String = "",
    val time: String = "",
    val location: String = "",
    val imageUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
