package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DocumentCategory
import com.example.ui.components.DocuButton
import com.example.ui.viewmodel.DocumentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    documentViewModel: DocumentViewModel,
    onStartAnalysis: (docTitle: String, fileType: String, cat: DocumentCategory?, localUri: String?) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<DocumentCategory?>(null) }
    var documentTitleInput by remember { mutableStateOf("") }
    var selectedFileType by remember { mutableStateOf("PDF") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileNameDisplay by remember { mutableStateOf<String?>(null) }
    var selectedMode by remember { mutableStateOf("CAMERA") } // "CAMERA", "GALLERY", "PDF"
    var flashEnabled by remember { mutableStateOf(false) }

    // Direct Camera Photo Capture Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val prefix = selectedCategory?.name?.lowercase() ?: "scan"
            val displayName = "${prefix}_${System.currentTimeMillis().toString().takeLast(4)}.jpg"
            try {
                val savedFile = java.io.File(context.filesDir, "scan_${System.currentTimeMillis()}.jpg")
                java.io.FileOutputStream(savedFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                selectedFileUri = Uri.fromFile(savedFile)
            } catch (e: Exception) {
                selectedFileUri = Uri.parse("file://camera_photo_captured")
            }
            selectedFileNameDisplay = displayName
            documentTitleInput = displayName
            selectedFileType = "JPG"
            Toast.makeText(context, "Photo prise en direct avec succès !", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera Permission Request Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                cameraLauncher.launch()
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur caméra: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Permission caméra requise pour prendre une photo", Toast.LENGTH_SHORT).show()
        }
    }

    val launchCameraWithPermissionCheck = {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            try {
                cameraLauncher.launch()
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur lors de l'ouverture de la caméra", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // System File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var displayName = "Document_Imported_${System.currentTimeMillis().toString().takeLast(4)}.pdf"
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIndex != -1) {
                        displayName = cursor.getString(nameIndex)
                    }
                }
            } catch (e: Exception) {
                // Fallback name
            }

            val extension = if (displayName.endsWith(".pdf", ignoreCase = true)) "pdf"
            else if (displayName.endsWith(".png", ignoreCase = true)) "png"
            else if (displayName.endsWith(".jpg", ignoreCase = true) || displayName.endsWith(".jpeg", ignoreCase = true)) "jpg"
            else if (displayName.endsWith(".docx", ignoreCase = true)) "docx"
            else "pdf"

            try {
                val savedFile = java.io.File(context.filesDir, "imported_${System.currentTimeMillis()}.$extension")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    java.io.FileOutputStream(savedFile).use { output ->
                        input.copyTo(output)
                    }
                }
                selectedFileUri = Uri.fromFile(savedFile)
            } catch (e: Exception) {
                selectedFileUri = uri
            }

            selectedFileNameDisplay = displayName
            documentTitleInput = displayName
            selectedFileType = extension.uppercase()
            Toast.makeText(context, "Fichier sélectionné : $displayName", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Numérisation & Import", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { flashEnabled = !flashEnabled }) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Flash",
                            tint = if (flashEnabled) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        modifier = modifier.testTag("scanner_screen")
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isWide = maxWidth > 600.dp
            val containerWidth = if (isWide) 580.dp else maxWidth

            Column(
                modifier = Modifier
                    .width(containerWidth)
                    .align(Alignment.Center)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mode selector (Camera Photo Direct, Galerie, PDF/Document)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = selectedMode == "CAMERA",
                            onClick = {
                                selectedMode = "CAMERA"
                                launchCameraWithPermissionCheck()
                            },
                            label = { Text("Prendre Photo", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedMode == "GALLERY",
                            onClick = {
                                selectedMode = "GALLERY"
                                filePickerLauncher.launch("image/*")
                            },
                            label = { Text("Galerie", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedMode == "PDF",
                            onClick = {
                                selectedMode = "PDF"
                                filePickerLauncher.launch("application/pdf")
                            },
                            label = { Text("Fichier PDF", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bounding Preview Frame / File Picked Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                        .clickable {
                            if (selectedMode == "CAMERA") launchCameraWithPermissionCheck()
                            else filePickerLauncher.launch("*/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedFileUri != null) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = if (selectedFileUri != null) Color(0xFF22C55E) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = selectedFileNameDisplay ?: "Prendre une photo en direct ou choisir un fichier",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (selectedFileUri != null) "Document prêt pour classification et analyse IA"
                            else "Formats supportés: Caméra photo, Images (JPG, PNG), PDF",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF22C55E), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "OCR DocuMind v2.4",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (selectedFileUri != null) {
                        IconButton(
                            onClick = {
                                selectedFileUri = null
                                selectedFileNameDisplay = null
                                documentTitleInput = ""
                                Toast.makeText(context, "Fichier/Photo supprimé", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer le fichier",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                // Action controls if a file/photo is selected
                if (selectedFileUri != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (selectedMode == "CAMERA") launchCameraWithPermissionCheck()
                                else if (selectedMode == "PDF") filePickerLauncher.launch("application/pdf")
                                else filePickerLauncher.launch("image/*")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedMode == "CAMERA") "Reprendre Photo" else "Changer le Fichier",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                selectedFileUri = null
                                selectedFileNameDisplay = null
                                documentTitleInput = ""
                                Toast.makeText(context, "Fichier/Photo supprimé", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Supprimer",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Choose Workflow Category Selection (All 16 Workflows)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Workflow / Catégorie de classement",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Auto IA (Détection auto)") }
                            )
                        }

                        items(DocumentCategory.entries.toTypedArray()) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    if (documentTitleInput.isBlank() || documentTitleInput.contains("_scan_") || documentTitleInput.startsWith("Document_Imported")) {
                                        val extension = selectedFileType.lowercase()
                                        documentTitleInput = "${cat.name.lowercase()}_document_${System.currentTimeMillis().toString().takeLast(4)}.$extension"
                                    }
                                },
                                label = { Text(cat.displayName) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = cat.getIcon(),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Document Title Input
                OutlinedTextField(
                    value = documentTitleInput,
                    onValueChange = { documentTitleInput = it },
                    label = { Text("Nom du document") },
                    placeholder = { Text("Ex: Facture_Juillet_2026.pdf") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                DocuButton(
                    text = "Lancer l'Analyse IA & Enregistrer",
                    icon = Icons.Default.AutoAwesome,
                    onClick = {
                        val finalTitle = documentTitleInput.ifBlank {
                            "Document_${System.currentTimeMillis().toString().takeLast(4)}.${selectedFileType.lowercase()}"
                        }
                        onStartAnalysis(finalTitle, selectedFileType, selectedCategory, selectedFileUri?.toString())
                    },
                    testTag = "start_analysis_btn"
                )
            }
        }
    }
}

