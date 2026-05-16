package com.example.shalenammapride.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.shalenammapride.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolLifeScreen(
    viewModel: ShaleNammaViewModel,
    onNavigate: (String) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val isKannada by viewModel.isKannada.collectAsState()
    val updates by viewModel.updates.collectAsState()
    val notices by viewModel.notices.collectAsState()

    val urgentNotice = notices.find { it.isUrgent }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Shale-Namma",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        Text(
                            text = if (isKannada) "ನಮ್ಮ ಶಾಲೆ, ನಮ್ಮ ಹೆಮ್ಮೆ" else "Our School, Our Pride",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextGray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = BluePrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate("notifications") }) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = BluePrimary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = White)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(White),
            contentPadding = PaddingValues(bottom = 100.dp) // Space for Bottom Nav and FAB
        ) {
            if (urgentNotice != null) {
                item { UrgentNoticeBanner(urgentNotice, isKannada) }
            }

            item { HomeBannerUI(isKannada) }
            item { QuickActionsGridUI(isKannada, onNavigate) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKannada) "ಇತ್ತೀಚಿನ ಅಪ್ಡೇಟ್ಗಳು" else "Latest Updates",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onNavigate("updates") }) {
                        Text(if (isKannada) "ಎಲ್ಲವನ್ನೂ ನೋಡಿ" else "View All", color = BluePrimary)
                    }
                }
            }
            if (updates.isEmpty()) {
                item {
                    Text(
                        if (isKannada) "ಯಾವುದೇ ಅಪ್ಡೇಟ್ಗಳಿಲ್ಲ" else "No updates yet",
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        textAlign = TextAlign.Center,
                        color = TextGray
                    )
                }
            } else {
                items(updates.take(3)) { update ->
                    UpdateItemCardUI(update, isKannada) { onNavigate("updates") }
                }
            }
            
            item { FooterBannerUI(isKannada) }
        }
    }
}

@Composable
fun HomeBannerUI(isKannada: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightBlueBg.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "ನಮ್ಮ ಶಾಲೆ, ನಮ್ಮ ಹೆಮ್ಮೆ ❤️",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary
            )
            Text(
                "Our School, Our Pride",
                fontSize = 14.sp,
                color = TextGray
            )
            Spacer(modifier = Modifier.height(12.dp))
            AsyncImage(
                model = "https://img.freepik.com/free-vector/back-school-background_23-2149051047.jpg",
                contentDescription = null,
                modifier = Modifier.height(150.dp).fillMaxWidth(),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
    }
}

@Composable
fun QuickActionsGridUI(isKannada: Boolean, onNavigate: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionCardItem(
                title = if (isKannada) "ಬಿಸಿಯೂಟ" else "Daily Meal Update",
                subtitle = if (isKannada) "ಇಂದಿನ ಮೆನು ನೋಡಿ" else "See today's mid-day meal and menu",
                icon = Icons.Default.SoupKitchen,
                color = Color(0xFFFFF9C4),
                iconColor = Color(0xFFFBC02D),
                modifier = Modifier.weight(1f)
            ) { onNavigate("meal") }
            
            ActionCardItem(
                title = if (isKannada) "ಪ್ರವಾಸ" else "Facility Tour",
                subtitle = if (isKannada) "ಸೌಲಭ್ಯಗಳನ್ನು ನೋಡಿ" else "Explore our labs, library, classrooms and more",
                icon = Icons.Default.Explore,
                color = Color(0xFFE8F5E9),
                iconColor = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f)
            ) { onNavigate("facilities") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionCardItem(
                title = if (isKannada) "ಸಾಧಕರು" else "Student Stars",
                subtitle = if (isKannada) "ನಮ್ಮ ಸಾಧಕರು" else "Celebrating our achievers and champions",
                icon = Icons.Default.EmojiEvents,
                color = Color(0xFFE3F2FD),
                iconColor = Color(0xFF1976D2),
                modifier = Modifier.weight(1f)
            ) { onNavigate("stars") }
            
            ActionCardItem(
                title = if (isKannada) "ಸಲಹಾ ಪೆಟ್ಟಿಗೆ" else "Feedback Box",
                subtitle = if (isKannada) "ನಿಮ್ಮ ಸಲಹೆ ನೀಡಿ" else "Your suggestions help us improve better",
                icon = Icons.Default.ChatBubble,
                color = Color(0xFFF3E5F5),
                iconColor = Color(0xFF9C27B0),
                modifier = Modifier.weight(1f)
            ) { onNavigate("feedback") }
        }
    }
}

@Composable
fun FooterBannerUI(isKannada: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PurplePrimary.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isKannada) "ಒಟ್ಟಾಗಿ, ಉತ್ತಮ ಭವಿಷ್ಯವನ್ನು ನಿರ್ಮಿಸೋಣ!" else "Together, let's build a better tomorrow!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = BluePrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Shale-Namma",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BluePrimary
                )
                Text(
                    if (isKannada) "ನಮ್ಮ ಶಾಲೆ, ನಮ್ಮ ಹೆಮ್ಮೆ" else "Our School, Our Pride",
                    fontSize = 12.sp,
                    color = TextGray
                )
            }
            AsyncImage(
                model = "https://img.freepik.com/free-vector/hand-drawn-school-building-illustration_23-2148918235.jpg",
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }
    }
}
