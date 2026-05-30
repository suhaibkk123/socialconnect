package com.socialconnect.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.socialconnect.app.MainViewModel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(vm: MainViewModel, navController: NavController) {
    var content by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isPosting by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Post", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close") } },
                actions = {
                    if (isPosting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp).padding(end = 16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        TextButton(onClick = {
                            if ((content.isNotBlank() || imageUri != null)) {
                                isPosting = true
                                
                                scope.launch {
                                    val imageBytes = imageUri?.let { uri ->
                                        try {
                                            val inputStream = context.contentResolver.openInputStream(uri)
                                            val originalBitmap = BitmapFactory.decodeStream(inputStream)
                                            
                                            // Compress image
                                            val outputStream = ByteArrayOutputStream()
                                            originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                                            outputStream.toByteArray()
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }

                                    vm.createPost(content, imageBytes)
                                    isPosting = false
                                    navController.popBackStack()
                                }
                            }
                        }, enabled = (content.isNotBlank() || imageUri != null)) {
                            Text("Share", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                // Post Preview / Image Picker
                Box(
                    modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)).materialClickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        AsyncImage(model = imageUri, contentDescription = null, contentScale = ContentScale.Crop)
                    } else {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxSize()) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Add Photo", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                
                Spacer(Modifier.width(12.dp))
                
                TextField(
                    value = content, onValueChange = { content = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Write a caption...") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        disabledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                        unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    )
                )
            }
            
            Divider(thickness = 0.5.dp)
            
            ListItem(
                headlineContent = { Text("Tag People") },
                modifier = Modifier.materialClickable {}
            )
            Divider(thickness = 0.5.dp)
            ListItem(
                headlineContent = { Text("Add Location") },
                modifier = Modifier.materialClickable {}
            )
            Divider(thickness = 0.5.dp)
        }
    }
}

// Helper to avoid duplicate name error if clickable is used
private fun Modifier.materialClickable(onClick: () -> Unit) = this.clickable(onClick = onClick)
