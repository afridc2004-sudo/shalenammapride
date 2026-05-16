package com.example.shalenammapride.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.shalenammapride.models.*
import com.example.shalenammapride.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Meal", "Updates", "Facilities", "Stars", "Gallery", "Notices", "Events", "Feedback")
    val isUploading by viewModel.isUploading.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Admin Panel") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.seedDatabase() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Seed Data", tint = White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BluePrimary,
                        titleContentColor = White,
                        navigationIconContentColor = White
                    )
                )
                ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> MealTab(viewModel)
                1 -> UpdatesTab(viewModel)
                2 -> FacilitiesTab(viewModel)
                3 -> StarsTab(viewModel)
                4 -> GalleryTab(viewModel)
                5 -> NoticesTab(viewModel)
                6 -> EventsTab(viewModel)
                7 -> FeedbackTab(viewModel)
            }
            
            // Loading Overlay
            if (isUploading) {
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = White)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Uploading to Firebase...", color = White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            val status by viewModel.uploadStatus.collectAsState()
            status?.let {
                Snackbar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearStatus() }) {
                            Text("OK", color = Color.White)
                        }
                    }
                ) { Text(it) }
            }
        }
    }
}

@Composable
fun MealTab(viewModel: AdminViewModel) {
    var menuKan by remember { mutableStateOf("") }
    var menuEng by remember { mutableStateOf("") }
    var tomorrowK by remember { mutableStateOf("") }
    var tomorrowE by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(
        modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Update Daily Meal", style = MaterialTheme.typography.titleLarge)
        
        // Image Picker Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LightBlueBg)
                .border(1.dp, BluePrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(4.dp)
                ) {
                    Text("Change Photo", color = Color.White, fontSize = 12.sp)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Add Meal Photo", color = BluePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = menuKan, 
            onValueChange = { menuKan = it }, 
            label = { Text("Menu (Kannada) - Comma separated") }, 
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. Rice, Sambar...") }
        )
        OutlinedTextField(
            value = menuEng, 
            onValueChange = { menuEng = it }, 
            label = { Text("Menu (English) - Comma separated") }, 
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. Rice, Sambar...") }
        )
        OutlinedTextField(
            value = tomorrowK, 
            onValueChange = { tomorrowK = it }, 
            label = { Text("Tomorrow's Menu (Kannada)") }, 
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tomorrowE, 
            onValueChange = { tomorrowE = it }, 
            label = { Text("Tomorrow's Menu (English)") }, 
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.updateDailyMeal(menuKan, menuEng, tomorrowK, tomorrowE, imageUri) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = menuKan.isNotBlank() && menuEng.isNotBlank()
        ) {
            Icon(Icons.Default.Upload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Update Today's Meal")
        }
    }
}

@Composable
fun UpdatesTab(viewModel: AdminViewModel) {
    val updates by viewModel.updates.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Manage Updates Feed", 
            style = MaterialTheme.typography.titleLarge, 
            modifier = Modifier.padding(16.dp)
        )
        
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(updates) { item ->
                ListItem(
                    headlineContent = { Text(item.titleEng) },
                    supportingContent = { Text(item.date) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteItem("updates", item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                )
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun FacilitiesTab(viewModel: AdminViewModel) {
    val facilities by viewModel.facilities.collectAsState()
    var nameKan by remember { mutableStateOf("") }
    var nameEng by remember { mutableStateOf("") }
    var descKan by remember { mutableStateOf("") }
    var descEng by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Add New Facility", style = MaterialTheme.typography.titleLarge)
            
            // Image Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LightGreenBg)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(40.dp))
                }
            }

            OutlinedTextField(value = nameKan, onValueChange = { nameKan = it }, label = { Text("Name (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nameEng, onValueChange = { nameEng = it }, label = { Text("Name (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descKan, onValueChange = { descKan = it }, label = { Text("Description (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descEng, onValueChange = { descEng = it }, label = { Text("Description (English)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { 
                    viewModel.addFacility(nameKan, nameEng, descKan, descEng, imageUri)
                    nameKan = ""; nameEng = ""; descKan = ""; descEng = ""; imageUri = null
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = nameKan.isNotBlank() && nameEng.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) { Text("Add Facility") }
            
            HorizontalDivider()
            Text("Existing Facilities", style = MaterialTheme.typography.titleMedium)
        }
        
        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(facilities) { item ->
                ListItem(
                    headlineContent = { Text(item.nameEnglish) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteItem("facilities", item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun StarsTab(viewModel: AdminViewModel) {
    val stars by viewModel.studentStars.collectAsState()
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var achKan by remember { mutableStateOf("") }
    var achEng by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Student of the Week") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Add Student Star", style = MaterialTheme.typography.titleLarge)
            
            // Image Picker
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(60.dp))
                    .background(LightYellowBg)
                    .align(Alignment.CenterHorizontally)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = YellowPrimary, modifier = Modifier.size(40.dp))
                }
            }

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = grade, onValueChange = { grade = it }, label = { Text("Grade") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = achKan, onValueChange = { achKan = it }, label = { Text("Achievement (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = achEng, onValueChange = { achEng = it }, label = { Text("Achievement (English)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { 
                    viewModel.addStudentStar(name, grade, achKan, achEng, category, imageUri)
                    name = ""; grade = ""; achKan = ""; achEng = ""; imageUri = null
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = YellowPrimary, contentColor = Color.Black)
            ) { Text("Add Student Star") }
            
            HorizontalDivider()
            Text("Existing Stars", style = MaterialTheme.typography.titleMedium)
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(stars) { item ->
                ListItem(
                    headlineContent = { Text(item.name) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteItem("studentStars", item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun GalleryTab(viewModel: AdminViewModel) {
    val images by viewModel.galleryImages.collectAsState()
    var captionKan by remember { mutableStateOf("") }
    var captionEng by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Add to Gallery", style = MaterialTheme.typography.titleLarge)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LightBlueBg)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.Collections, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(40.dp))
                }
            }

            OutlinedTextField(value = captionKan, onValueChange = { captionKan = it }, label = { Text("Caption (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = captionEng, onValueChange = { captionEng = it }, label = { Text("Caption (English)") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { 
                    viewModel.addGalleryImage(captionKan, captionEng, imageUri)
                    captionKan = ""; captionEng = ""; imageUri = null
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = imageUri != null
            ) { Text("Upload to Gallery") }
            
            HorizontalDivider()
            Text("Existing Photos", style = MaterialTheme.typography.titleMedium)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).padding(8.dp),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(images) { item ->
                Box(modifier = Modifier.aspectRatio(1f)) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    IconButton(
                        onClick = { viewModel.deleteItem("gallery", item.id) },
                        modifier = Modifier.align(Alignment.TopEnd).background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(4.dp)).size(24.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun NoticesTab(viewModel: AdminViewModel) {
    val notices by viewModel.notices.collectAsState()
    var titleKan by remember { mutableStateOf("") }
    var titleEng by remember { mutableStateOf("") }
    var msgKan by remember { mutableStateOf("") }
    var msgEng by remember { mutableStateOf("") }
    var isUrgent by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Add School Notice", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = titleKan, onValueChange = { titleKan = it }, label = { Text("Title (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEng, onValueChange = { titleEng = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = msgKan, onValueChange = { msgKan = it }, label = { Text("Message (Kannada)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            OutlinedTextField(value = msgEng, onValueChange = { msgEng = it }, label = { Text("Message (English)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isUrgent, onCheckedChange = { isUrgent = it })
                Text("Mark as Urgent")
            }

            Button(
                onClick = { 
                    viewModel.addNotice(titleKan, titleEng, msgKan, msgEng, isUrgent)
                    titleKan = ""; titleEng = ""; msgKan = ""; msgEng = ""; isUrgent = false
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = titleEng.isNotBlank() && msgEng.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
            ) { Text("Post Notice") }
            
            HorizontalDivider()
            Text("Past Notices", style = MaterialTheme.typography.titleMedium)
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(notices) { item ->
                ListItem(
                    headlineContent = { Text(item.titleEng) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteItem("notices", item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun EventsTab(viewModel: AdminViewModel) {
    val events by viewModel.events.collectAsState()
    var titleKan by remember { mutableStateOf("") }
    var titleEng by remember { mutableStateOf("") }
    var descKan by remember { mutableStateOf("") }
    var descEng by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Add School Event", style = MaterialTheme.typography.titleLarge)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LightYellowBg)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.EventNote, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(40.dp))
                }
            }

            OutlinedTextField(value = titleKan, onValueChange = { titleKan = it }, label = { Text("Event Title (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEng, onValueChange = { titleEng = it }, label = { Text("Event Title (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descKan, onValueChange = { descKan = it }, label = { Text("Description (Kannada)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descEng, onValueChange = { descEng = it }, label = { Text("Description (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. 25 May 2025)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 10:00 AM)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { 
                    viewModel.addEvent(titleKan, titleEng, descKan, descEng, date, time, location, imageUri)
                    titleKan = ""; titleEng = ""; descKan = ""; descEng = ""; date = ""; time = ""; location = ""; imageUri = null
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = titleEng.isNotBlank() && date.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) { Text("Add Event") }
            
            HorizontalDivider()
            Text("Upcoming Events", style = MaterialTheme.typography.titleMedium)
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(events) { item ->
                ListItem(
                    headlineContent = { Text(item.titleEng) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteItem("events", item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun FeedbackTab(viewModel: AdminViewModel) {
    val feedbacks by viewModel.feedbacks.collectAsState()
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Parent Feedback", style = MaterialTheme.typography.titleLarge) }
        items(feedbacks) { fb ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (fb.isAnonymous) "Anonymous Parent" else "Parent",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                        IconButton(onClick = { viewModel.deleteItem("feedback", fb.id) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = fb.message, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = sdf.format(Date(fb.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
