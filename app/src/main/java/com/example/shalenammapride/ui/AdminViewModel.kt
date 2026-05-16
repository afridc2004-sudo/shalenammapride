package com.example.shalenammapride.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.example.shalenammapride.models.*
import com.google.firebase.auth.ktx.auth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.ktx.database
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.*

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Firebase.database.reference
    // Use default storage but explicitly mention the bucket to be safe
    private val storage = Firebase.storage("gs://shalenammapride-5e0c2.firebasestorage.app")
    private val storageRef = storage.reference
    private val auth = Firebase.auth

    private val _uploadStatus = MutableStateFlow<String?>(null)
    val uploadStatus: StateFlow<String?> = _uploadStatus

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    private var currentMeal: DailyMeal? = null

    private val _updates = MutableStateFlow<List<Update>>(emptyList())
    val updates: StateFlow<List<Update>> = _updates

    private val _facilities = MutableStateFlow<List<Facility>>(emptyList())
    val facilities: StateFlow<List<Facility>> = _facilities

    private val _studentStars = MutableStateFlow<List<StudentStar>>(emptyList())
    val studentStars: StateFlow<List<StudentStar>> = _studentStars

    private val _galleryImages = MutableStateFlow<List<GalleryImage>>(emptyList())
    val galleryImages: StateFlow<List<GalleryImage>> = _galleryImages

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())
    val notices: StateFlow<List<Notice>> = _notices

    private val _events = MutableStateFlow<List<SchoolEvent>>(emptyList())
    val events: StateFlow<List<SchoolEvent>> = _events

    private val _feedbacks = MutableStateFlow<List<Feedback>>(emptyList())
    val feedbacks: StateFlow<List<Feedback>> = _feedbacks

    init {
        signInAnonymously()
        listenToAll()
        listenToCurrentMeal()
    }

    private fun listenToAll() {
        listenToPath("updates", Update::class.java, _updates) { it.sortedByDescending { u -> u.date } }
        listenToPath("facilities", Facility::class.java, _facilities)
        listenToPath("studentStars", StudentStar::class.java, _studentStars)
        listenToPath("gallery", GalleryImage::class.java, _galleryImages) { it.sortedByDescending { g -> g.timestamp } }
        listenToPath("notices", Notice::class.java, _notices) { it.sortedByDescending { n -> n.timestamp } }
        listenToPath("events", SchoolEvent::class.java, _events) { it.sortedByDescending { ev -> ev.timestamp } }
        listenToPath("feedback", Feedback::class.java, _feedbacks) { it.sortedByDescending { f -> f.timestamp } }
    }

    private fun listenToCurrentMeal() {
        database.child("dailyMeal").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                currentMeal = snapshot.getValue(DailyMeal::class.java)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun signInAnonymously() {
        if (auth.currentUser == null) {
            auth.signInAnonymously()
                .addOnSuccessListener { Log.d("AdminViewModel", "Auth Success: ${it.user?.uid}") }
                .addOnFailureListener { 
                    Log.e("AdminViewModel", "Auth Failed", it)
                    _uploadStatus.value = "Storage Auth Error: Enable Anonymous Login in Firebase Console" 
                }
        }
    }

    private fun <T> listenToPath(path: String, type: Class<T>, flow: MutableStateFlow<List<T>>, sort: ((List<T>) -> List<T>)? = null) {
        database.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                val list = s.children.mapNotNull { it.getValue(type) }
                flow.value = sort?.invoke(list) ?: list
            }
            override fun onCancelled(e: DatabaseError) {
                Log.e("AdminViewModel", "DB Error at $path: ${e.message}")
            }
        })
    }

    fun updateDailyMeal(menuK: String, menuE: String, tomorrowK: String, tomorrowE: String, imageUri: Uri?) {
        if (auth.currentUser == null) {
            _uploadStatus.value = "Authenticating... try again."
            signInAnonymously()
            return
        }

        _isUploading.value = true
        val dateStr = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
        val kList = menuK.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val eList = menuE.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        if (imageUri != null) {
            uploadImage("meals", imageUri) { url ->
                val meal = DailyMeal(
                    date = dateStr, menuKannada = kList, menuEnglish = eList, 
                    tomorrowMenuKan = tomorrowK, tomorrowMenuEng = tomorrowE,
                    imageUrl = url, updatedTimestamp = System.currentTimeMillis()
                )
                database.child("dailyMeal").setValue(meal).addOnSuccessListener {
                    _uploadStatus.value = "Success: Meal Saved!"
                    _isUploading.value = false
                    createUpdate("Meal Updated", "ಬಿಸಿಯೂಟದ ಅಪ್ಡೇಟ್", menuE, menuK, url, "Meal")
                }.addOnFailureListener {
                    _uploadStatus.value = "DB Error: ${it.localizedMessage}"
                    _isUploading.value = false
                }
            }
        } else {
            val meal = DailyMeal(
                date = dateStr, menuKannada = kList, menuEnglish = eList, 
                tomorrowMenuKan = tomorrowK, tomorrowMenuEng = tomorrowE,
                imageUrl = currentMeal?.imageUrl ?: ""
            )
            database.child("dailyMeal").setValue(meal).addOnSuccessListener {
                _uploadStatus.value = "Menu saved!"
                _isUploading.value = false
            }.addOnFailureListener {
                _uploadStatus.value = "Update failed: ${it.localizedMessage}"
                _isUploading.value = false
            }
        }
    }

    fun addGalleryImage(capK: String, capE: String, uri: Uri?) {
        if (uri == null) { _uploadStatus.value = "Select an image"; return }
        _isUploading.value = true
        val id = database.child("gallery").push().key ?: return
        uploadImage("gallery", uri) { url ->
            val item = GalleryImage(id, url, capK, capE, System.currentTimeMillis())
            database.child("gallery").child(id).setValue(item).addOnSuccessListener {
                _uploadStatus.value = "Gallery updated!"; _isUploading.value = false
            }.addOnFailureListener { _isUploading.value = false }
        }
    }

    private fun uploadImage(folder: String, uri: Uri, onSuccess: (String) -> Unit) {
        val fileName = "img_${System.currentTimeMillis()}.jpg"
        val ref = storageRef.child("$folder/$fileName")
        val metadata = StorageMetadata.Builder().setContentType("image/jpeg").build()
        
        Log.d("AdminViewModel", "Uploading: $uri")
        _uploadStatus.value = "Uploading to Firebase..."

        ref.putFile(uri, metadata)
            .addOnProgressListener { taskSnapshot ->
                val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount)
                _uploadStatus.value = "Uploading: ${progress.toInt()}%"
            }
            .continueWithTask { task ->
                if (!task.isSuccessful) task.exception?.let { throw it }
                ref.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                onSuccess(downloadUri.toString())
            }
            .addOnFailureListener {
                Log.e("AdminViewModel", "Upload Failed", it)
                _uploadStatus.value = "Upload failed: ${it.localizedMessage}"
                _isUploading.value = false
            }
    }

    fun addFacility(nameK: String, nameE: String, descK: String, descE: String, uri: Uri?) {
        _isUploading.value = true
        val id = database.child("facilities").push().key ?: return
        if (uri != null) {
            uploadImage("facilities", uri) { url ->
                val item = Facility(id, nameK, nameE, descK, descE, listOf(url))
                database.child("facilities").child(id).setValue(item).addOnSuccessListener {
                    _uploadStatus.value = "Facility stored!"; _isUploading.value = false
                }.addOnFailureListener { _isUploading.value = false }
            }
        } else {
            val item = Facility(id, nameK, nameE, descK, descE)
            database.child("facilities").child(id).setValue(item).addOnSuccessListener {
                _uploadStatus.value = "Facility saved!"; _isUploading.value = false
            }.addOnFailureListener { _isUploading.value = false }
        }
    }

    fun addStudentStar(name: String, grade: String, achK: String, achE: String, cat: String, uri: Uri?) {
        _isUploading.value = true
        val id = database.child("studentStars").push().key ?: return
        if (uri != null) {
            uploadImage("stars", uri) { url ->
                val item = StudentStar(id, name, grade, achK, achE, url, cat)
                database.child("studentStars").child(id).setValue(item).addOnSuccessListener {
                    _uploadStatus.value = "Star Added!"; _isUploading.value = false
                }.addOnFailureListener { _isUploading.value = false }
            }
        } else {
            val item = StudentStar(id, name, grade, achK, achE, "", cat)
            database.child("studentStars").child(id).setValue(item).addOnSuccessListener {
                _uploadStatus.value = "Star Added!"; _isUploading.value = false
            }.addOnFailureListener { _isUploading.value = false }
        }
    }

    fun addNotice(tK: String, tE: String, mK: String, mE: String, urgent: Boolean) {
        val id = database.child("notices").push().key ?: return
        val dateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
        val item = Notice(id, tK, tE, mK, mE, dateStr, System.currentTimeMillis(), urgent)
        database.child("notices").child(id).setValue(item).addOnSuccessListener { _uploadStatus.value = "Notice Posted!" }
    }

    fun addEvent(tK: String, tE: String, dK: String, dE: String, date: String, time: String, loc: String, uri: Uri?) {
        _isUploading.value = true
        val id = database.child("events").push().key ?: return
        if (uri != null) {
            uploadImage("events", uri) { url ->
                val item = SchoolEvent(id, tK, tE, dK, dE, date, time, loc, url, System.currentTimeMillis())
                database.child("events").child(id).setValue(item).addOnSuccessListener {
                    _uploadStatus.value = "Event Saved!"; _isUploading.value = false
                }.addOnFailureListener { _isUploading.value = false }
            }
        } else {
            val item = SchoolEvent(id, tK, tE, dK, dE, date, time, loc, "", System.currentTimeMillis())
            database.child("events").child(id).setValue(item).addOnSuccessListener {
                _uploadStatus.value = "Event Saved!"; _isUploading.value = false
            }.addOnFailureListener { _isUploading.value = false }
        }
    }

    private fun createUpdate(tE: String, tK: String, dE: String, dK: String, url: String, type: String) {
        val id = database.child("updates").push().key ?: return
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val item = Update(id, tK, tE, dK, dE, dateStr, timeStr, url, type)
        database.child("updates").child(id).setValue(item)
    }

    fun deleteItem(path: String, id: String) {
        database.child(path).child(id).removeValue().addOnSuccessListener { _uploadStatus.value = "Removed" }
    }

    fun clearStatus() { _uploadStatus.value = null }
    
    fun seedDatabase() {
        _uploadStatus.value = "Auto-seed logic will trigger on restart if DB empty"
    }
}
