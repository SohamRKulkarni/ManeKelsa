package com.example.manekelsa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var skillType by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var isGovWorker by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val photoPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.profile_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Handle settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    coil.compose.AsyncImage(
                        model = imageUri,
                        contentDescription = "Selected Profile Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Upload Photo",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("ಫೋಟೋ ಅಪ್ಲೋಡ್ ಮಾಡಿ", color = MaterialTheme.colorScheme.primary)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("ಹೆಸರು") },
                placeholder = { Text("ನಿಮ್ಮ ಪೂರ್ಣ ಹೆಸರು ಇಲ್ಲಿ") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // For simplicity using a TextField instead of a real Dropdown in this demo
            OutlinedTextField(
                value = skillType,
                onValueChange = { skillType = it },
                label = { Text("ಕೆಲಸದ ವಿಧ") },
                placeholder = { Text("Cleaning/Cooking/Gardening/Plumbing/Other") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                label = { Text("ಪ್ರದೇಶ/ವಿಳಾಸ") },
                trailingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = dailyRate,
                onValueChange = { dailyRate = it },
                label = { Text("ದಿನದ ಕೂಲಿ ₹") },
                placeholder = { Text("ಉದಾ: 500") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isGovWorker,
                    onCheckedChange = { isGovWorker = it }
                )
                Text("ಸರ್ಕಾರಿ ಇದ್ದಾಗ ಮಾರ್ಪಡಿಸಬಹುದಾ")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "mock_worker_id"
                    
                    val saveWorkerToFirestore = { photoUrl: String ->
                        val worker = hashMapOf(
                            "id" to userId,
                            "name" to name,
                            "skillType" to skillType,
                            "area" to area,
                            "dailyRate" to (dailyRate.toIntOrNull() ?: 0),
                            "photoUrl" to photoUrl,
                            "isAvailableToday" to false,
                            "thumbsUp" to 0
                        )
                        db.collection("workers").document(userId).set(worker)
                            .addOnSuccessListener {
                                onSaveSuccess()
                            }
                            .addOnFailureListener { e ->
                                android.widget.Toast.makeText(context, "Error saving: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                                onSaveSuccess()
                            }
                    }

                    if (imageUri != null) {
                        val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
                        val imageRef = storageRef.child("profiles/${userId}.jpg")
                        imageRef.putFile(imageUri!!)
                            .addOnSuccessListener {
                                imageRef.downloadUrl.addOnSuccessListener { uri ->
                                    saveWorkerToFirestore(uri.toString())
                                }
                            }
                            .addOnFailureListener { e ->
                                android.widget.Toast.makeText(context, "Image upload failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                                saveWorkerToFirestore("")
                            }
                    } else {
                        saveWorkerToFirestore("")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("💾 " + stringResource(id = R.string.save_button), fontSize = 18.sp)
            }
        }
    }
}
