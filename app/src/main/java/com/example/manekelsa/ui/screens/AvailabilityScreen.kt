package com.example.manekelsa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvailabilityScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCalendar: () -> Unit
) {
    var isAvailable by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Switch Dashboard")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { /* Handle Home */ }) {
                        Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = onNavigateToCalendar) {
                        Icon(Icons.Default.DateRange, contentDescription = "Calendar")
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = stringResource(id = R.string.available_today),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Switch(
                checked = isAvailable,
                onCheckedChange = {
                    isAvailable = it
                    // Update Firestore
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "mock_worker_id"
                    db.collection("workers").document(userId)
                        .update("isAvailableToday", it)
                },
                modifier = Modifier.size(80.dp) // Just to make it large visually although it might need custom sizing
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isAvailable) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = Color(0xFF43A047))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.active_status),
                        color = Color(0xFF43A047),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                
                Text(
                    text = "ಗೃಹಕರು ನಿಮ್ಮನ್ನು ಈಗ ಸಂಪರ್ಕಿಸಬಹುದು",
                    modifier = Modifier.padding(top = 8.dp),
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Earnings", tint = MaterialTheme.colorScheme.primary) },
                    title = "ಇಂದಿನ ಗಳಿಕೆ",
                    value = "₹೧,೩೧೦"
                )
                StatCard(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Time", tint = MaterialTheme.colorScheme.primary) },
                    title = "ಕೆಲಸದ ಸಮಯ",
                    value = "೩೧ ಗಂಟೆ"
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "ಇತ್ತೀಚಿನ ಗೃಹಕರು",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Employer",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("ರಾಮಪ್ಪ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("ತೋಟದ ಕೆಲಸ", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(icon: @Composable () -> Unit, title: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.width(140.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
