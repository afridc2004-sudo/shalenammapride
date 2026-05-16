package com.example.shalenammapride

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shalenammapride.ui.*
import com.example.shalenammapride.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShalenammaprideTheme {
                val viewModel: ShaleNammaViewModel = viewModel()
                val isKannada by viewModel.isKannada.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()
                
                var currentScreen by remember { mutableStateOf("home") }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // Screens that show the persistent bottom bar
                val isMainScreen = currentScreen in listOf("home", "updates", "gallery", "profile")

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = isMainScreen,
                    drawerContent = {
                        ModalDrawerSheet {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (isKannada) "ಮುಖ್ಯ ಮೆನು" else "Main Menu",
                                modifier = Modifier.padding(24.dp),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = BluePrimary
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                            Spacer(Modifier.height(12.dp))
                            
                            NavigationDrawerItem(
                                label = { Text(if (isKannada) "ಮುಖಪುಟ" else "Home") },
                                selected = currentScreen == "home",
                                icon = { Icon(Icons.Default.Home, null) },
                                onClick = { currentScreen = "home"; scope.launch { drawerState.close() } },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                label = { Text(if (isKannada) "ಸೂಚನಾ ಫಲಕ" else "Notice Board") },
                                selected = currentScreen == "notices",
                                icon = { Icon(Icons.Default.Campaign, null) },
                                onClick = { currentScreen = "notices"; scope.launch { drawerState.close() } },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                label = { Text(if (isKannada) "ಕಾರ್ಯಕ್ರಮಗಳು" else "Events") },
                                selected = currentScreen == "events",
                                icon = { Icon(Icons.Default.Event, null) },
                                onClick = { currentScreen = "events"; scope.launch { drawerState.close() } },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            NavigationDrawerItem(
                                label = { Text(if (isKannada) "ಅಪ್ಡೇಟ್ಗಳು" else "Updates") },
                                selected = currentScreen == "updates",
                                icon = { Icon(Icons.AutoMirrored.Filled.Article, null) },
                                onClick = { currentScreen = "updates"; scope.launch { drawerState.close() } },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            Spacer(Modifier.weight(1f))
                            NavigationDrawerItem(
                                label = { Text(if (isKannada) "ನಿರ್ವಹಣೆ" else "Admin Panel") },
                                selected = currentScreen == "admin" || currentScreen == "admin_login",
                                icon = { Icon(Icons.Default.Settings, null) },
                                onClick = { currentScreen = "admin_login"; scope.launch { drawerState.close() } },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                ) {
                    Scaffold(
                        bottomBar = {
                            if (isMainScreen) {
                                AppBottomNavigationBarUI(
                                    currentScreen = currentScreen,
                                    onNavigate = { currentScreen = it }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            if (isLoading) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = BluePrimary)
                                }
                            } else {
                                when (currentScreen) {
                                    "home" -> SchoolLifeScreen(
                                        viewModel = viewModel,
                                        onNavigate = { currentScreen = it },
                                        onOpenDrawer = { scope.launch { drawerState.open() } }
                                    )
                                    "meal" -> {
                                        val meal by viewModel.dailyMeal.collectAsState()
                                        DailyMealScreen(meal, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "facilities" -> {
                                        val facilities by viewModel.facilities.collectAsState()
                                        FacilityTourScreen(facilities, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "stars" -> {
                                        val stars by viewModel.studentStars.collectAsState()
                                        StudentStarsScreen(stars, isKannada, onBack = { currentScreen = "home" }, onToggleLanguage = { viewModel.toggleLanguage() })
                                    }
                                    "feedback" -> {
                                        FeedbackBoxScreen(
                                            isKannada = isKannada,
                                            onBack = { currentScreen = "home" },
                                            onSubmit = { msg, anon ->
                                                viewModel.submitFeedback(msg, anon)
                                                Toast.makeText(this@MainActivity, if (isKannada) "ಧನ್ಯವಾದಗಳು!" else "Thank you!", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                    "admin_login" -> AdminLoginScreen(
                                        onBack = { currentScreen = "home" },
                                        onLoginSuccess = { currentScreen = "admin" }
                                    )
                                    "admin" -> AdminScreen(onBack = { currentScreen = "home" })
                                    "updates" -> {
                                        val updates by viewModel.updates.collectAsState()
                                        UpdatesListScreen(updates, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "notices" -> {
                                        val notices by viewModel.notices.collectAsState()
                                        NoticesScreen(notices, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "events" -> {
                                        val events by viewModel.events.collectAsState()
                                        EventsScreen(events, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "notifications" -> {
                                        val notices by viewModel.notices.collectAsState()
                                        NotificationsScreen(notices, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "gallery" -> {
                                        val images by viewModel.galleryImages.collectAsState()
                                        GalleryScreen(images, isKannada, onBack = { currentScreen = "home" })
                                    }
                                    "profile" -> ProfileScreen(
                                        isKannada = isKannada,
                                        onBack = { currentScreen = "home" },
                                        onLogout = {
                                            Toast.makeText(this@MainActivity, "Logged out", Toast.LENGTH_SHORT).show()
                                            currentScreen = "home"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomNavigationBarUI(currentScreen: String, onNavigate: (String) -> Unit) {
    Surface(
        color = White,
        tonalElevation = 8.dp,
        shadowElevation = 16.dp,
        modifier = Modifier.height(75.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavItem(Icons.Default.Home, "Home", currentScreen == "home") { onNavigate("home") }
            BottomNavItem(Icons.AutoMirrored.Filled.Article, "Updates", currentScreen == "updates") { onNavigate("updates") }
            
            // Center "Add" Button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(GreenPrimary, CircleShape)
                    .clickable { /* Action or navigate */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = White, modifier = Modifier.size(32.dp))
            }
            
            BottomNavItem(Icons.Default.GridView, "Gallery", currentScreen == "gallery") { onNavigate("gallery") }
            BottomNavItem(Icons.Default.Person, "Profile", currentScreen == "profile") { onNavigate("profile") }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            icon, 
            null, 
            tint = if (isSelected) BluePrimary else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            label, 
            fontSize = 10.sp, 
            color = if (isSelected) BluePrimary else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
