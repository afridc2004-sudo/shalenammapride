package com.example.shalenammapride.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.shalenammapride.models.*
import com.example.shalenammapride.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DailyMealScreen(meal: DailyMeal?, isKannada: Boolean, onBack: () -> Unit) {
    SubScreenScaffold(
        title = if (isKannada) "ಬಿಸಿಯೂಟದ ಮಾಹಿತಿ" else "Daily Meal Update",
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = meal?.date ?: "Monday, 12 May 2025",
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    AsyncImage(
                        model = if (meal?.imageUrl?.isNotEmpty() == true) meal.imageUrl else "https://img.freepik.com/free-photo/delicious-indian-food-tray_23-2148723505.jpg",
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isKannada) "ಇಂದಿನ ಮೆನು" else "Today's Menu",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val menu = if (isKannada) meal?.menuKannada else meal?.menuEnglish
                            val displayMenu = if (menu.isNullOrEmpty()) listOf("Paneer Pulav", "Sambar", "Boiled Egg", "Banana") else menu
                            displayMenu.forEach { item ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(text = "•", color = BluePrimary, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(end = 12.dp))
                                    Text(text = item, style = MaterialTheme.typography.bodyLarge, color = TextDark, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        Icon(
                            Icons.Default.SoupKitchen,
                            contentDescription = null,
                            tint = BlueSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(70.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).background(GreenPrimary, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isKannada) "ಆರೋಗ್ಯಕರ ಆಹಾರ, ಉಜ್ವಲ ಭವಿಷ್ಯ!" else "Healthy Food, Bright Future!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = GreenPrimary
                        )
                        Text(
                            text = if (isKannada) "ನಾವು ಪ್ರತಿದಿನ ಪೌಷ್ಟಿಕ ಮತ್ತು ಸಮತೋಲಿತ ಊಟವನ್ನು ನೀಡುತ್ತೇವೆ." else "We serve nutritious and balanced meals every day.",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BluePrimary.copy(alpha = 0.15f)),
                colors = CardDefaults.outlinedCardColors(containerColor = White)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isKannada) "ನಾಳೆಯ ಮೆನು (13 May 2025)" else "Tomorrow's Menu (13 May 2025)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BluePrimary
                        )
                        Text(
                            text = if (isKannada) meal?.tomorrowMenuKan ?: "ಲೆಮನ್ ರೈಸ್, ತರಕಾರಿ ಕುರ್ಮಾ..." else meal?.tomorrowMenuEng ?: "Lemon Rice, Vegetable Kurma, Boiled Egg, Apple",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BluePrimary)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(24.dp).background(GreenPrimary, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(if(isKannada) "ಇಂದಿನ ಊಟದ ವಿವರವನ್ನು ಅಪ್‌ಡೇಟ್ ಮಾಡಲಾಗಿದೆ" else "Today's meal details has been updated", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GreenPrimary)
                        Text(if(isKannada) "ನೀವು ವಿವರಗಳನ್ನು ದಿನಕ್ಕೆ ಒಮ್ಮೆ ಮಾತ್ರ ಅಪ್‌ಡೇಟ್ ಮಾಡಬಹುದು." else "You can update details only once a day.", fontSize = 11.sp, color = TextGray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun FacilityTourScreen(facilities: List<Facility>, isKannada: Boolean, onBack: () -> Unit) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val currentFacility = if (facilities.isNotEmpty() && selectedIndex < facilities.size) facilities[selectedIndex] else null

    SubScreenScaffold(
        title = if (isKannada) "ಶಾಲಾ ಪ್ರವಾಸ" else "Facility Tour",
        containerColor = GreenPrimary,
        onBack = onBack
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(White).verticalScroll(rememberScrollState())) {
            Box(modifier = Modifier.fillMaxWidth().height(280.dp).padding(16.dp)) {
                AsyncImage(
                    model = currentFacility?.imageUrls?.firstOrNull() ?: "https://img.freepik.com/free-photo/empty-classroom-school_23-2148705055.jpg",
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                
                // Left Arrow
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp)
                        .size(36.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        .clickable { if (selectedIndex > 0) selectedIndex-- else if(facilities.isNotEmpty()) selectedIndex = facilities.size - 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev", tint = White)
                }

                // Right Arrow
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(36.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        .clickable { if (facilities.isNotEmpty() && selectedIndex < facilities.size - 1) selectedIndex++ else selectedIndex = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = White)
                }
                
                // Pagination Dots
                Row(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)) {
                    val count = if(facilities.isNotEmpty()) facilities.size else 6
                    repeat(count) { i ->
                        Box(modifier = Modifier.padding(3.dp).size(if(i == selectedIndex) 10.dp else 7.dp).background(if(i == selectedIndex) White else White.copy(0.5f), CircleShape))
                    }
                }
            }
            
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = if (isKannada) currentFacility?.nameKannada ?: "ಸೌಲಭ್ಯ" else currentFacility?.nameEnglish ?: "Science Lab",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isKannada) currentFacility?.descriptionKannada ?: "" else currentFacility?.descriptionEnglish ?: "Well equipped lab for students to learn and explore.",
                    color = TextGray,
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val iconList = listOf(
                "Science Lab" to Icons.Default.Science,
                "Computer Lab" to Icons.Default.Computer,
                "Library" to Icons.AutoMirrored.Filled.MenuBook,
                "Classrooms" to Icons.Default.Class,
                "Toilets" to Icons.Default.Wc,
                "Playground" to Icons.Default.SportsBasketball
            )
            
            Box(modifier = Modifier.height(200.dp).padding(horizontal = 16.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    userScrollEnabled = false
                ) {
                    itemsIndexed(iconList) { index, item ->
                        FacilityIconItem(
                            name = item.first,
                            icon = item.second,
                            isSelected = index == selectedIndex
                        ) { if(facilities.isNotEmpty()) selectedIndex = index % facilities.size }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isKannada) "ನಮ್ಮ ಸೌಲಭ್ಯಗಳು" else "Our Facilities", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(if (isKannada) "ನಾವು ನಮ್ಮ ಮೂಲಸೌಕರ್ಯದ ಬಗ್ಗೆ ಹೆಮ್ಮೆಪಡುತ್ತೇವೆ ಮತ್ತು ಪ್ರತಿ ಮಗುವಿನ ಕಲಿಕೆಗೆ ಸುರಕ್ಷಿತ ಪರಿಸರವನ್ನು ನೀಡುತ್ತೇವೆ." else "We are proud of our infrastructure and provide a safe and friendly environment for every student to learn and grow.", fontSize = 12.sp, color = TextGray)
                    }
                    AsyncImage(
                        model = "https://img.freepik.com/free-vector/school-building-concept-illustration_114360-8435.jpg",
                        contentDescription = null,
                        modifier = Modifier.size(90.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun FacilityIconItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) White else Color(0xFFF5F5F5))
                .border(1.dp, if (isSelected) GreenPrimary else Color(0xFFEEEEEE), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = name, tint = if (isSelected) GreenPrimary else Color(0xFFBDBDBD), modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = name, fontSize = 12.sp, color = if (isSelected) GreenPrimary else TextGray, textAlign = TextAlign.Center, fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun StudentStarsScreen(stars: List<StudentStar>, isKannada: Boolean, onBack: () -> Unit, onToggleLanguage: () -> Unit) {
    SubScreenScaffold(
        title = if (isKannada) "ನಮ್ಮ ಸಾಧಕರು" else "Student Stars",
        containerColor = YellowPrimary,
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(White)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = if (isKannada) "ಅಭಿನಂದನೆಗಳು!" else "Congratulations!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = BluePrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = YellowPrimary, modifier = Modifier.size(110.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(if (isKannada) "ನಮ್ಮ ಸಾಧಕರ ಬಗ್ಗೆ ನಮಗೆ ಹೆಮ್ಮೆ ಇದೆ!" else "We are proud of our stars!", color = TextGray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            val displayStars = if (stars.isNotEmpty()) stars else listOf(
                StudentStar("1", "Ananya B. K.", "8th Standard", "ಅತ್ಯುತ್ತಮ ಪ್ರದರ್ಶನ", "For her excellent performance in academics and discipline.", "https://randomuser.me/api/portraits/women/44.jpg", "Student of the Week"),
                StudentStar("2", "Kabaddi Team - Winners", "District Level", "ಜಿಲ್ಲಾ ಮಟ್ಟದ ವಿಜೇತರು", "District Level Competition 2025", "https://img.freepik.com/free-photo/group-kids-playing-sports-together_23-2148902534.jpg", "Sports Winner")
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                displayStars.forEach { star ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7).copy(alpha = 0.4f)),
                        elevation = CardDefaults.cardElevation(0.dp),
                        border = BorderStroke(1.dp, YellowPrimary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(text = star.category, color = TextDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = star.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.size(90.dp).clip(CircleShape).border(2.dp, YellowPrimary.copy(alpha = 0.5f), CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(20.dp))
                                Column {
                                    Text(text = star.name, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = BluePrimary)
                                    Text(text = star.grade, color = TextGray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isKannada) star.achievementKannada else star.achievementEnglish,
                                        fontSize = 14.sp,
                                        color = TextDark,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier.padding(horizontal = 32.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Text(
                    text = "\"Every Student is a Star and Deserves to Shine!\"",
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = Color.DarkGray,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(50.dp))
            
            Card(
                modifier = Modifier.padding(24.dp).fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(4.dp),
                border = BorderStroke(1.dp, Color(0xFFEEEEEE))
            ) {
                Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onToggleLanguage, modifier = Modifier.weight(1f)) {
                        Text("ಕನ್ನಡ", color = if(isKannada) BluePrimary else Color.Gray, fontWeight = if(isKannada) FontWeight.ExtraBold else FontWeight.Normal, fontSize = 16.sp)
                    }
                    Box(modifier = Modifier.width(1.dp).height(35.dp).background(Color(0xFFEEEEEE)))
                    Icon(Icons.Default.Language, contentDescription = null, tint = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp).size(24.dp))
                    Box(modifier = Modifier.width(1.dp).height(35.dp).background(Color(0xFFEEEEEE)))
                    TextButton(onClick = onToggleLanguage, modifier = Modifier.weight(1f)) {
                        Text("English", color = if(!isKannada) BluePrimary else Color.Gray, fontWeight = if(!isKannada) FontWeight.ExtraBold else FontWeight.Normal, fontSize = 16.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun FeedbackBoxScreen(isKannada: Boolean, onBack: () -> Unit, onSubmit: (String, Boolean) -> Unit) {
    var text by remember { mutableStateOf("") }
    var isAnon by remember { mutableStateOf(true) }

    SubScreenScaffold(
        title = if (isKannada) "ಸಲಹಾ ಪೆಟ್ಟಿಗೆ" else "Feedback Box",
        containerColor = PurplePrimary,
        onBack = onBack
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(White).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isKannada) "ಅನಾಮಧೇಯವಾಗಿ ಸಲ್ಲಿಸಿ" else "Submit Anonymously", 
                    fontWeight = FontWeight.Bold, 
                    color = TextDark, 
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Switch(
                    checked = isAnon, 
                    onCheckedChange = { isAnon = it }, 
                    colors = SwitchDefaults.colors(checkedThumbColor = White, checkedTrackColor = PurplePrimary),
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
            
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                placeholder = { Text(if (isKannada) "ನಿಮ್ಮ ಸಲಹೆ ಅಥವಾ ಅಭಿಪ್ರಾಯವನ್ನು ಇಲ್ಲಿ ಬರೆಯಿರಿ..." else "Write your suggestion or feedback here...", color = Color.LightGray) },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary, unfocusedBorderColor = Color(0xFFEEEEEE))
            )
            
            Button(
                onClick = { 
                    if (text.isNotBlank()) {
                        onSubmit(text, isAnon)
                        text = ""
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                enabled = text.isNotBlank()
            ) {
                Text(if (isKannada) "ಸಲ್ಲಿಸಿ" else "Submit", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                AsyncImage(
                    model = "https://img.freepik.com/free-vector/happy-children-jumping-joy-illustration_23-2148152345.jpg",
                    contentDescription = null,
                    modifier = Modifier.size(130.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    if (isKannada) "ನಿಮ್ಮ ಪ್ರತಿಕ್ರಿಯೆ ನಮ್ಮನ್ನು ಮತ್ತಷ್ಟು ಉತ್ತಮಗೊಳಿಸಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ." else "Your feedback helps us to become even better.",
                    fontSize = 13.sp,
                    color = TextGray,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
        }
    }
}

@Composable
fun NotificationsScreen(notices: List<Notice>, isKannada: Boolean, onBack: () -> Unit) {
    SubScreenScaffold(title = if (isKannada) "ಲೈವ್ ಅಪ್ಡೇಟ್ಗಳು" else "Live Updates", containerColor = BluePrimary, onBack = onBack) { padding ->
        if (notices.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.NotificationsOff, null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No new updates", color = TextGray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().background(White),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(notices) { notice ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = White),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(52.dp).background(if(notice.isUrgent) Color(0xFFFFEBEE) else Color(0xFFE3F2FD), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(if(notice.isUrgent) Icons.Default.Campaign else Icons.Default.NotificationsActive, null, tint = if(notice.isUrgent) Color.Red else BluePrimary, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.width(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isKannada) notice.titleKan else notice.titleEng, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(if (isKannada) notice.messageKan else notice.messageEng, fontSize = 14.sp, color = TextGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notice.date, fontSize = 11.sp, color = TextGray.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryScreen(images: List<GalleryImage>, isKannada: Boolean, onBack: () -> Unit) {
    var fullScreenImage by remember { mutableStateOf<GalleryImage?>(null) }

    SubScreenScaffold(
        title = if (isKannada) "ಶಾಲಾ ಗ್ಯಾಲರಿ" else "School Gallery",
        containerColor = BlueSecondary,
        onBack = onBack
    ) { padding ->
        if (images.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PhotoLibrary, null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(if (isKannada) "ಚಿತ್ರಗಳಿಲ್ಲ" else "No images found", color = TextGray)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding).fillMaxSize().background(White),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(images) { image ->
                    Card(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable { fullScreenImage = image },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        AsyncImage(model = image.imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                }
            }
        }
    }

    fullScreenImage?.let { image ->
        FullScreenImageDialog(image, isKannada) { fullScreenImage = null }
    }
}

@Composable
fun FullScreenImageDialog(image: GalleryImage, isKannada: Boolean, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black).clickable { onDismiss() }) {
            AsyncImage(model = image.imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.6f)).padding(24.dp)) {
                Text(if (isKannada) image.captionKan else image.captionEng, color = White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                Text(sdf.format(Date(image.timestamp)), color = White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = White, modifier = Modifier.size(36.dp).background(Color.Black.copy(0.3f), CircleShape))
            }
        }
    }
}

@Composable
fun NoticesScreen(notices: List<Notice>, isKannada: Boolean, onBack: () -> Unit) {
    SubScreenScaffold(title = if (isKannada) "ಸೂಚನಾ ಫಲಕ" else "Notice Board", containerColor = Color(0xFFF44336), onBack = onBack) { padding ->
        if (notices.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentAlignment = Alignment.Center) {
                Text(if (isKannada) "ಯಾವುದೇ ಸೂಚನೆಗಳಿಲ್ಲ" else "No notices available", color = TextGray)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(notices) { notice ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = if (notice.isUrgent) Color(0xFFFFEBEE) else White),
                        border = if (notice.isUrgent) BorderStroke(1.5.dp, Color.Red) else BorderStroke(1.dp, Color(0xFFEEEEEE)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (notice.isUrgent) Icons.Default.Campaign else Icons.Default.Info, null, tint = if (notice.isUrgent) Color.Red else BluePrimary, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(if (isKannada) notice.titleKan else notice.titleEng, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (notice.isUrgent) Color.Red else TextDark, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(notice.date, style = MaterialTheme.typography.labelSmall, color = TextGray)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(if (isKannada) notice.messageKan else notice.messageEng, style = MaterialTheme.typography.bodyMedium, color = TextDark, lineHeight = 20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsScreen(events: List<SchoolEvent>, isKannada: Boolean, onBack: () -> Unit) {
    SubScreenScaffold(title = if (isKannada) "ಕಾರ್ಯಕ್ರಮಗಳು" else "School Events", containerColor = Color(0xFFFF9800), onBack = onBack) { padding ->
        if (events.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.EventBusy, null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No upcoming events", color = TextGray)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                items(events) { event ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White), elevation = CardDefaults.cardElevation(3.dp)) {
                        Column {
                            if (event.imageUrl.isNotBlank()) {
                                AsyncImage(model = event.imageUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop)
                            } else {
                                Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(Color(0xFFFFF3E0)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Event, null, tint = Color(0xFFFF9800).copy(alpha = 0.3f), modifier = Modifier.size(60.dp))
                                }
                            }
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(if (isKannada) event.titleKan else event.titleEng, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccessTime, null, tint = TextGray, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${event.date} | ${event.time}", style = MaterialTheme.typography.labelLarge, color = TextGray)
                                }
                                if (event.location.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        Icon(Icons.Default.Place, null, tint = TextGray, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(event.location, style = MaterialTheme.typography.labelLarge, color = TextGray)
                                    }
                                }
                                Text(if (isKannada) event.descriptionKan else event.descriptionEng, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp), color = TextDark, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpdatesListScreen(updates: List<Update>, isKannada: Boolean, onBack: () -> Unit) {
    SubScreenScaffold(title = if (isKannada) "ಅಪ್ಡೇಟ್ಗಳು" else "Updates", onBack = onBack) { padding ->
        if (updates.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize().background(White), contentAlignment = Alignment.Center) {
                Text(if(isKannada) "ಯಾವುದೇ ಅಪ್ಡೇಟ್ಗಳಿಲ್ಲ" else "No updates available", color = TextGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().background(White),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(updates) { update ->
                    UpdateItemCardUI(update, isKannada) { /* Action if needed */ }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun AdminLoginScreen(onBack: () -> Unit, onLoginSuccess: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    SubScreenScaffold(title = "Admin Login", onBack = onBack) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(White).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(100.dp), tint = BluePrimary)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Admin Authentication", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 22.sp)
            Text("Authorized Personnel Only", color = TextGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(40.dp))
            
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 4) pin = it },
                label = { Text("Enter 4-Digit PIN") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = error,
                shape = RoundedCornerShape(12.dp)
            )
            
            if (error) {
                Text("Invalid PIN. Please contact support.", color = Color.Red, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    if (pin == "1234") { 
                        onLoginSuccess()
                    } else {
                        error = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Login to Dashboard", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileScreen(isKannada: Boolean, onBack: () -> Unit, onLogout: () -> Unit) {
    SubScreenScaffold(title = if (isKannada) "ಪ್ರೊಫೈಲ್" else "Profile", onBack = onBack) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(White).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(120.dp).clip(CircleShape).background(Color(0xFFF0F7FF)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(100.dp), tint = BluePrimary)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text("Admin / Principal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Text("Govt. Primary School, Bangalore", color = TextGray, fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(40.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                border = BorderStroke(1.dp, Color(0xFFEEEEEE))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    ProfileItem(Icons.Default.Info, if (isKannada) "ಶಾಲೆಯ ಬಗ್ಗೆ" else "About School", if (isKannada) "ನಮ್ಮ ಶಾಲೆಯು 1995 ರಲ್ಲಿ ಸ್ಥಾಪನೆಯಾಯಿತು ಮತ್ತು ಸಮಗ್ರ ಶಿಕ್ಷಣವನ್ನು ನೀಡುತ್ತಿದೆ." else "Established in 1995, our school provides quality education and holistic development for all students.")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFEEEEEE))
                    ProfileItem(Icons.Default.Phone, if (isKannada) "ಸಂಪರ್ಕ" else "Contact", "+91 80 1234 5678")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFEEEEEE))
                    ProfileItem(Icons.Default.Email, if (isKannada) "ಇಮೇಲ್" else "Email", "school@example.com")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFEEEEEE))
                    ProfileItem(Icons.Default.LocationOn, if (isKannada) "ವಿಳಾಸ" else "Address", "Main Road, Gandhi Nagar, Bangalore - 560001")
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE), contentColor = Color.Red),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.2f))
            ) {
                Text(if (isKannada) "ಲಾಗ್ ಔಟ್" else "Logout Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ProfileItem(icon: ImageVector, label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(18.dp))
        Column {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextGray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, color = TextDark, fontWeight = FontWeight.Medium)
        }
    }
}
