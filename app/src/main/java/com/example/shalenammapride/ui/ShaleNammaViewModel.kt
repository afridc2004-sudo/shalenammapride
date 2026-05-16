package com.example.shalenammapride.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.shalenammapride.models.*
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ShaleNammaViewModel : ViewModel() {
    
    private val database = Firebase.database.reference

    private val _isKannada = MutableStateFlow(false)
    val isKannada: StateFlow<Boolean> = _isKannada

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _dailyMeal = MutableStateFlow<DailyMeal?>(null)
    val dailyMeal: StateFlow<DailyMeal?> = _dailyMeal

    private val _facilities = MutableStateFlow<List<Facility>>(emptyList())
    val facilities: StateFlow<List<Facility>> = _facilities

    private val _studentStars = MutableStateFlow<List<StudentStar>>(emptyList())
    val studentStars: StateFlow<List<StudentStar>> = _studentStars

    private val _updates = MutableStateFlow<List<Update>>(emptyList())
    val updates: StateFlow<List<Update>> = _updates

    private val _galleryImages = MutableStateFlow<List<GalleryImage>>(emptyList())
    val galleryImages: StateFlow<List<GalleryImage>> = _galleryImages

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())
    val notices: StateFlow<List<Notice>> = _notices

    private val _events = MutableStateFlow<List<SchoolEvent>>(emptyList())
    val events: StateFlow<List<SchoolEvent>> = _events

    init {
        listenToAll()
        checkAndSeed()
    }

    private fun listenToAll() {
        listenToPath("dailyMeal", DailyMeal::class.java) { _dailyMeal.value = it }
        listenToListPath("facilities", Facility::class.java, _facilities)
        listenToListPath("studentStars", StudentStar::class.java, _studentStars)
        listenToListPath("updates", Update::class.java, _updates) { it.sortedByDescending { u -> u.date } }
        listenToListPath("gallery", GalleryImage::class.java, _galleryImages) { it.sortedByDescending { g -> g.timestamp } }
        listenToListPath("notices", Notice::class.java, _notices) { it.sortedByDescending { n -> n.timestamp } }
        listenToListPath("events", SchoolEvent::class.java, _events) { it.sortedByDescending { ev -> ev.timestamp } }
    }

    private fun <T> listenToPath(path: String, type: Class<T>, onUpdate: (T?) -> Unit) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) { onUpdate(s.getValue(type)) }
            override fun onCancelled(e: DatabaseError) { Log.e("ShaleVM", "Error at $path", e.toException()) }
        })
    }

    private fun <T> listenToListPath(path: String, type: Class<T>, flow: MutableStateFlow<List<T>>, sort: ((List<T>) -> List<T>)? = null) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                val list = s.children.mapNotNull { it.getValue(type) }
                flow.value = sort?.invoke(list) ?: list
            }
            override fun onCancelled(e: DatabaseError) {}
        })
    }

    fun toggleLanguage() { _isKannada.value = !_isKannada.value }

    fun submitFeedback(message: String, isAnonymous: Boolean) {
        if (message.isBlank()) return
        val id = database.child("feedback").push().key ?: return
        val fb = Feedback(id, message, isAnonymous, System.currentTimeMillis())
        database.child("feedback").child(id).setValue(fb)
    }

    private fun checkAndSeed() {
        // Only seed if the database is empty
        database.child("dailyMeal").get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                seedData()
            }
        }
    }

    private fun seedData() {
        val sampleMeal = DailyMeal(
            date = "Monday, 12 May 2025",
            menuEnglish = listOf("Paneer Pulav", "Sambar", "Boiled Egg", "Banana"),
            menuKannada = listOf("ಪನೀರ್ ಪುಲಾವ್", "ಸಾಂಬಾರ್", "ಬೇಯಿಸಿದ ಮೊಟ್ಟೆ", "ಬಾಳೆಹಣ್ಣು"),
            tomorrowMenuEng = "Lemon Rice, Vegetable Kurma, Boiled Egg, Apple",
            tomorrowMenuKan = "ಲೆಮನ್ ರೈಸ್, ತರಕಾರಿ ಕುರ್ಮಾ, ಬೇಯಿಸಿದ ಮೊಟ್ಟೆ, ಸೇಬು",
            imageUrl = "https://img.freepik.com/free-photo/delicious-indian-food-tray_23-2148723505.jpg",
            isUpdated = true
        )
        database.child("dailyMeal").setValue(sampleMeal)

        val sampleFacilities = listOf(
            Facility("1", "ವಿಜ್ಞಾನ ಪ್ರಯೋಗಾಲಯ", "Science Lab", "Well equipped lab for students.", "Well equipped lab for students to learn.", listOf("https://img.freepik.com/free-photo/empty-classroom-school_23-2148705055.jpg"), "Lab"),
            Facility("2", "Computer Lab", "Computer Lab", "Modern computers for tech education.", "Modern computers for tech education.", listOf("https://img.freepik.com/free-photo/view-empty-school-canteen-with-tables-chairs_23-2149021021.jpg"), "ComputerLab"),
            Facility("3", "Library", "Library", "Thousands of books for our readers.", "Thousands of books for our readers.", listOf("https://img.freepik.com/free-photo/library-with-books-shelves_23-2148827221.jpg"), "Library")
        )
        sampleFacilities.forEach { database.child("facilities").child(it.id).setValue(it) }

        val sampleStars = listOf(
            StudentStar("1", "Ananya B. K.", "8th Standard", "ಅತ್ಯುತ್ತಮ ಪ್ರದರ್ಶನ", "For her excellent performance.", "https://randomuser.me/api/portraits/women/44.jpg", "Student of the Week"),
            StudentStar("2", "Sports Team", "District Level", "ವಿಜೇತರು", "Winners of District Competition 2025", "https://img.freepik.com/free-photo/group-kids-playing-sports-together_23-2148902534.jpg", "Sports Winner")
        )
        sampleStars.forEach { database.child("studentStars").child(it.id).setValue(it) }
    }
}
