package com.example.manekelsa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.R
import com.example.manekelsa.model.Worker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var worker by remember { mutableStateOf<Worker?>(null) }
    var thumbsUpCount by remember { mutableStateOf(0) }

    LaunchedEffect(workerId) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        db.collection("workers").document(workerId).get().addOnSuccessListener { doc ->
            if (doc.exists()) {
                val fetchedWorker = doc.toObject(Worker::class.java)?.copy(id = doc.id)
                if (fetchedWorker != null) {
                    worker = fetchedWorker
                    thumbsUpCount = fetchedWorker.thumbsUp
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ವಿವರಗಳು") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Handle share */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        val currentWorker = worker
        if (currentWorker == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentWorker.photoUrl.isNotEmpty()) {
                    coil.compose.AsyncImage(
                        model = currentWorker.photoUrl,
                        contentDescription = "Photo",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Photo",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = currentWorker.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Location", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = currentWorker.area, color = Color.Gray, fontSize = 16.sp)
                }
                
                Button(
                    onClick = {
                        thumbsUpCount++
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        db.collection("workers").document(workerId)
                            .update("thumbsUp", com.google.firebase.firestore.FieldValue.increment(1))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("👍 $thumbsUpCount ರೇಟ್")
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Skill details grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SkillCard("ಕೌಶಲ್ಯ", currentWorker.skillType)
                    SkillCard("ಅನುಭವ", "೫ ವರ್ಷ")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SkillCard("ಎಲ್ಲ ಕೆಲಸ", "ಹೌದು")
                    SkillCard("ಹೊಸ ಬಳಕೆ", "ಸುಲಭ")
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("ನನ್ನ ಸೇವೆಗಳು", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ನಾನು ಎಲ್ಲಾ ರೀತಿಯ ಮನೆ ಕೆಲಸಗಳನ್ನು ಅತ್ಯಂತ ಶ್ರದ್ಧೆಯಿಂದ ಮಾಡುತ್ತೇನೆ. ಅಡುಗೆ, ಕಸ ಗುಡಿಸುವುದು, ಪಾತ್ರೆ ತೊಳೆಯುವುದು ಇತ್ಯಾದಿ ಕೆಲಸಗಳಲ್ಲಿ ಅನುಭವವಿದೆ. ಸಮಯಕ್ಕೆ ಸರಿಯಾಗಿ ಕೆಲಸ ಮುಗಿಸುವುದು ನನ್ನ ಆದ್ಯತೆ.",
                        color = Color.DarkGray,
                        lineHeight = 24.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Map placeholder -> Real Google Map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    val location = com.google.android.gms.maps.model.LatLng(12.9716, 77.5946) // Default Bangalore
                    val cameraPositionState = com.google.maps.android.compose.rememberCameraPositionState {
                        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(location, 12f)
                    }
                    com.google.maps.android.compose.GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState
                    ) {
                        com.google.maps.android.compose.Marker(
                            state = com.google.maps.android.compose.MarkerState(position = location),
                            title = currentWorker.area,
                            snippet = currentWorker.name
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${currentWorker.phone}")
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("📞 ಕರೆ ಮಾಡಿ", fontSize = 18.sp)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                OutlinedButton(
                    onClick = { /* Message action */ },
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = "Message")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
    }
}
@Composable
fun SkillCard(title: String, value: String) {
    Card(
        modifier = Modifier.width(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
    }
}
