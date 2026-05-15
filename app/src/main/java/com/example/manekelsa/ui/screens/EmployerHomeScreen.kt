package com.example.manekelsa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.R
import com.example.manekelsa.model.Worker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployerHomeScreen(
    onWorkerSelected: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToCalendar: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    
    var workers by remember { mutableStateOf<List<Worker>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("workers")
            .whereEqualTo("isAvailableToday", true)
            .orderBy("area")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val updatedWorkers = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Worker::class.java)?.copy(id = doc.id)
                    }
                    if (updatedWorkers.isNotEmpty()) {
                        workers = updatedWorkers
                    } else {
                        // Fallback to mock data if empty
                        workers = listOf(
                            Worker(id = "1", name = "ಗೌರಮ್ಮ", skillType = "ಮನೆ ಕೆಲಸ", area = "ಜಯನಗರ", dailyRate = 400),
                            Worker(id = "2", name = "ರಮೇಶ್", skillType = "ತೋಟದ ಕೆಲಸ", area = "ಜಯನಗರ", dailyRate = 500),
                            Worker(id = "3", name = "ಲಕ್ಷ್ಮಿ", skillType = "ಅಡುಗೆ", area = "ಮಲ್ಲೇಶ್ವರಂ", dailyRate = 600)
                        )
                    }
                }
            }
    }
    val groupedWorkers = workers.groupBy { it.area }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.app_name)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Switch Dashboard")
                    }
                },
                actions = {
                    // Removed useless notifications
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Add post */ },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        },
        bottomBar = {
            BottomAppBar(containerColor = Color.White, tonalElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { }) { Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = onNavigateToSearch) { Icon(Icons.Default.Search, contentDescription = "Search") }
                    IconButton(onClick = onNavigateToCalendar) { Icon(Icons.Default.DateRange, contentDescription = "Calendar") }
                    IconButton(onClick = { }) { Icon(Icons.Default.Person, contentDescription = "Profile") }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(id = R.string.search_hint)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(8.dp)),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
            
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedWorkers.forEach { (area, areaWorkers) ->
                    item {
                        Text(
                            text = "$area - ಇಲ್ಲಿ ಲಭ್ಯ ಜನರು",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp, top = 8.dp)
                        )
                    }
                    items(areaWorkers) { worker ->
                        WorkerCard(worker, onClick = { onWorkerSelected(worker.id) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerCard(worker: Worker, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (worker.photoUrl.isNotEmpty()) {
                coil.compose.AsyncImage(
                    model = worker.photoUrl,
                    contentDescription = "Photo",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Photo", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = worker.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = worker.skillType, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Available", tint = Color(0xFF43A047), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "ಲಭ್ಯ", color = Color(0xFF43A047), fontSize = 12.sp)
                }
                Text(text = "ದೈನಿಕ ದರ ₹${worker.dailyRate}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("ಅರಿಸಿ")
            }
        }
    }
}
