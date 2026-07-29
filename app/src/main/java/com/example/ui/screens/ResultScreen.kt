package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import coil.compose.AsyncImage
import com.example.data.model.DocumentItem
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DocuButton
import com.example.ui.viewmodel.DocumentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    documentId: String,
    documentViewModel: DocumentViewModel,
    onNavigateToNewAnalysis: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var document by remember { mutableStateOf<DocumentItem?>(null) }
    var showDocumentViewer by remember { mutableStateOf(false) }

    LaunchedEffect(documentId) {
        document = documentViewModel.getDocumentById(documentId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Résultat d'Analyse IA", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        },
        modifier = modifier.testTag("result_screen")
    ) { padding ->
        val currentDoc = document
        if (currentDoc == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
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
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header Main Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryBadge(categoryName = currentDoc.category)

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF15803D),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Traitement Réussi",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = currentDoc.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Format: ${currentDoc.fileType} • Taille: ${currentDoc.fileSize} • Daté: ${currentDoc.uploadDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // AI Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Synthèse IA DocuMind",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = currentDoc.summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Expiration & Due Date Alert Banner
                    val metadataPairs = parseMetadataJson(currentDoc.metadataJson)
                    val expiryPair = metadataPairs.find { it.first.contains("Expiration", ignoreCase = true) || it.first.contains("Échéance", ignoreCase = true) }
                    val expiryVal = expiryPair?.second ?: "1 jour après importation"
                    val daysRemaining = calculateDaysRemaining(expiryVal)
                    val daysLabel = if (daysRemaining <= 1) "1 jour" else "$daysRemaining jours"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFD97706),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "⏰ Alerte Expiration (Expire dans $daysLabel)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFB45309)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Date d'échéance : $expiryVal\nUne alerte de rappel est configurée pour ce document.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }

                    // Open / View Document Primary Button
                    DocuButton(
                        text = "Ouvrir & Visualiser le Document",
                        icon = Icons.Default.Psychology,
                        onClick = { showDocumentViewer = true },
                        testTag = "open_document_btn"
                    )

                    // Extracted Metadata Section
                    Text(
                        text = "Métadonnées Extraintes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            val metadataPairs = parseMetadataJson(currentDoc.metadataJson)
                            metadataPairs.forEachIndexed { index, (key, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.weight(1.2f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (index < metadataPairs.size - 1) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }

                    // Workflow Actions (Share, Download, New Analysis)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Document DocuMind: ${currentDoc.title}")
                                    putExtra(Intent.EXTRA_TEXT, "DocuMind Synthèse: ${currentDoc.summaryText}\nCatégorie: ${currentDoc.category}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Partager le document"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Partager", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                val summaryContent = "DOCUMIND REPORT\nTitre: ${currentDoc.title}\nCatégorie Workflow: ${currentDoc.category}\nDaté: ${currentDoc.uploadDate}\nSynthèse IA: ${currentDoc.summaryText}"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Téléchargement - ${currentDoc.title}")
                                    putExtra(Intent.EXTRA_TEXT, summaryContent)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Enregistrer / Télécharger le fichier"))
                                Toast.makeText(context, "Téléchargement de '${currentDoc.title}' prêt !", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Télécharger", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    DocuButton(
                        text = "Nouvelle Analyse",
                        icon = Icons.Default.Add,
                        onClick = onNavigateToNewAnalysis,
                        testTag = "result_new_analysis_btn"
                    )
                }
            }

            // Fullscreen Document Viewer Modal
            if (showDocumentViewer && currentDoc != null) {
                val isPdf = currentDoc.fileType.equals("PDF", ignoreCase = true)
                val isImage = currentDoc.fileType.uppercase() in listOf("JPG", "JPEG", "PNG", "WEBP", "IMAGE")
                val headerIcon = when {
                    isPdf -> "📄"
                    isImage -> "🖼️"
                    else -> "📁"
                }

                var zoomScale by remember { mutableStateOf(1f) }

                AlertDialog(
                    onDismissRequest = { showDocumentViewer = false },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "$headerIcon Visionneuse : ${currentDoc.title}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { showDocumentViewer = false }) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Fermer")
                            }
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 480.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Document Header Bar with Zoom Controls
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isPdf) Color(0xFF991B1B) else if (isImage) Color(0xFF1E40AF) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isPdf) Icons.Default.PictureAsPdf else if (isImage) Icons.Default.Image else Icons.Default.OpenInNew,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isPdf) "DOCUMENT PDF (1 PAGE)" else if (isImage) "IMAGE / SCAN HD" else "DOCUMENT",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }

                                    // Zoom Controls
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (zoomScale > 0.6f) zoomScale -= 0.2f },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.ZoomOut, contentDescription = "Dézoomer", tint = Color.White)
                                        }
                                        Text(
                                            text = "${(zoomScale * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { if (zoomScale < 2.0f) zoomScale += 0.2f },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.ZoomIn, contentDescription = "Zoomer", tint = Color.White)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Document File Preview Engine
                            val docFile = remember(currentDoc.id, currentDoc.localUri) {
                                getOrGenerateFileForDoc(context, currentDoc)
                            }

                            if (isImage) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 200.dp, max = 400.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        AsyncImage(
                                            model = docFile,
                                            contentDescription = currentDoc.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .scale(zoomScale)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // If PDF, render real PDF pages via native PdfRenderer
                            if (isPdf) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.PictureAsPdf,
                                                    contentDescription = null,
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "DOCUMENT PDF ORIGINAL",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFFDC2626)
                                                )
                                            }
                                            Text(
                                                text = "A4 • PDF RENDERER",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                            )
                                        }
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF3F4F6))

                                        PdfRendererView(
                                            file = docFile,
                                            zoomScale = zoomScale,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // Extracted Text / Content Block if not PDF and not Image (or text summary)
                            if (!isPdf && !isImage) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = currentDoc.extractedText.ifBlank { currentDoc.summaryText },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                lineHeight = 18.sp
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // External Opening Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        openExternalDocument(
                                            context = context,
                                            doc = currentDoc
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPdf) Color(0xFFDC2626) else if (isImage) Color(0xFF2563EB) else MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ouvrir sur le téléphone",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        shareDocumentText(context = context, doc = currentDoc)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Partager",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clipData = android.content.ClipData.newPlainText("Document Text", currentDoc.extractedText)
                                clipboardManager.setPrimaryClip(clipData)
                                Toast.makeText(context, "Texte du document copié !", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Copier Texte")
                        }
                    },
                    dismissButton = {
                        Button(onClick = { showDocumentViewer = false }) {
                            Text("Fermer")
                        }
                    }
                )
            }
        }
    }
}

private fun generatePdfFile(context: android.content.Context, doc: DocumentItem): java.io.File {
    val pdfDocument = android.graphics.pdf.PdfDocument()
    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas

    val bgPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.WHITE
    }
    canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

    val headerPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#DC2626")
    }
    canvas.drawRect(0f, 0f, 595f, 50f, headerPaint)

    val titlePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 18f
        isFakeBoldText = true
        isAntiAlias = true
    }
    canvas.drawText("DOCUMENT NUMÉRISÉ PDF", 30f, 32f, titlePaint)

    val docTitlePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 18f
        isFakeBoldText = true
        isAntiAlias = true
    }
    canvas.drawText(doc.title, 30f, 90f, docTitlePaint)

    val metaPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#4B5563")
        textSize = 12f
        isAntiAlias = true
    }
    canvas.drawText("Catégorie : ${doc.category}  |  Format : PDF  |  Date : ${doc.uploadDate}", 30f, 115f, metaPaint)

    val linePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#E5E7EB")
        strokeWidth = 2f
    }
    canvas.drawLine(30f, 130f, 565f, 130f, linePaint)

    val bodyPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#1F2937")
        textSize = 11f
        isAntiAlias = true
    }

    val contentText = doc.extractedText.ifBlank { doc.summaryText }
    val lines = contentText.split("\n")
    var yPos = 160f
    for (rawLine in lines) {
        if (yPos > 800f) break
        val words = rawLine.split(" ")
        var currentLine = ""
        for (word in words) {
            if (bodyPaint.measureText("$currentLine $word") < 535f) {
                currentLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            } else {
                canvas.drawText(currentLine, 30f, yPos, bodyPaint)
                yPos += 18f
                currentLine = word
                if (yPos > 800f) break
            }
        }
        if (currentLine.isNotEmpty() && yPos <= 800f) {
            canvas.drawText(currentLine, 30f, yPos, bodyPaint)
            yPos += 20f
        }
    }

    pdfDocument.finishPage(page)

    val sanitizedTitle = doc.title.replace(Regex("[^a-zA-Z0-9_]"), "_")
    val cacheFile = java.io.File(context.cacheDir, "${sanitizedTitle}_doc.pdf")
    java.io.FileOutputStream(cacheFile).use { out ->
        pdfDocument.writeTo(out)
    }
    pdfDocument.close()
    return cacheFile
}

private fun generateImageFile(context: android.content.Context, doc: DocumentItem): java.io.File {
    val width = 800
    val height = 1100
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    canvas.drawColor(android.graphics.Color.WHITE)

    val headerPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#2563EB")
    }
    canvas.drawRect(0f, 0f, width.toFloat(), 70f, headerPaint)

    val titlePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 24f
        isFakeBoldText = true
        isAntiAlias = true
    }
    canvas.drawText("IMAGE NUMÉRISÉE HD", 40f, 45f, titlePaint)

    val docTitlePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.BLACK
        textSize = 24f
        isFakeBoldText = true
        isAntiAlias = true
    }
    canvas.drawText(doc.title, 40f, 130f, docTitlePaint)

    val metaPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#4B5563")
        textSize = 16f
        isAntiAlias = true
    }
    canvas.drawText("Catégorie : ${doc.category}  |  Format : ${doc.fileType}  |  Date : ${doc.uploadDate}", 40f, 170f, metaPaint)

    val linePaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#E5E7EB")
        strokeWidth = 3f
    }
    canvas.drawLine(40f, 190f, (width - 40).toFloat(), 190f, linePaint)

    val bodyPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#1F2937")
        textSize = 16f
        isAntiAlias = true
    }

    val contentText = doc.extractedText.ifBlank { doc.summaryText }
    val lines = contentText.split("\n")
    var yPos = 230f
    for (rawLine in lines) {
        if (yPos > height - 60) break
        val words = rawLine.split(" ")
        var currentLine = ""
        for (word in words) {
            if (bodyPaint.measureText("$currentLine $word") < (width - 80)) {
                currentLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            } else {
                canvas.drawText(currentLine, 40f, yPos, bodyPaint)
                yPos += 24f
                currentLine = word
                if (yPos > height - 60) break
            }
        }
        if (currentLine.isNotEmpty() && yPos <= height - 60) {
            canvas.drawText(currentLine, 40f, yPos, bodyPaint)
            yPos += 28f
        }
    }

    val sanitizedTitle = doc.title.replace(Regex("[^a-zA-Z0-9_]"), "_")
    val cacheFile = java.io.File(context.cacheDir, "${sanitizedTitle}_doc.jpg")
    java.io.FileOutputStream(cacheFile).use { out ->
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
    }
    return cacheFile
}

private fun getOrGenerateFileForDoc(context: android.content.Context, doc: DocumentItem): java.io.File {
    if (!doc.localUri.isNullOrBlank()) {
        try {
            val u = android.net.Uri.parse(doc.localUri)
            if (u.scheme == "file") {
                val f = java.io.File(u.path ?: "")
                if (f.exists() && f.length() > 0) return f
            } else if (u.scheme == "content") {
                val ext = if (doc.fileType.equals("PDF", ignoreCase = true)) "pdf" else "jpg"
                val tempFile = java.io.File(context.cacheDir, "cached_${doc.id}.$ext")
                if (tempFile.exists() && tempFile.length() > 0) return tempFile
                context.contentResolver.openInputStream(u)?.use { input ->
                    java.io.FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (tempFile.exists() && tempFile.length() > 0) return tempFile
            }
        } catch (_: Exception) {}
    }

    val isPdf = doc.fileType.equals("PDF", ignoreCase = true)
    val isImage = doc.fileType.uppercase() in listOf("JPG", "JPEG", "PNG", "WEBP", "IMAGE")
    return when {
        isPdf -> generatePdfFile(context, doc)
        isImage -> generateImageFile(context, doc)
        else -> {
            val sanitizedTitle = doc.title.replace(Regex("[^a-zA-Z0-9_]"), "_")
            val f = java.io.File(context.filesDir, "${sanitizedTitle}_doc.txt")
            f.writeText("DOCUMENT : ${doc.title}\nCatégorie : ${doc.category}\n\n${doc.extractedText.ifBlank { doc.summaryText }}")
            f
        }
    }
}

private fun openExternalDocument(context: android.content.Context, doc: DocumentItem) {
    val fileToOpen = getOrGenerateFileForDoc(context, doc)
    val fileType = doc.fileType.uppercase()
    val isPdf = fileType == "PDF"
    val isImage = fileType in listOf("JPG", "JPEG", "PNG", "WEBP", "IMAGE")

    val mimeType = when {
        isPdf -> "application/pdf"
        isImage -> "image/jpeg"
        fileType in listOf("DOC", "DOCX") -> "application/msword"
        fileType == "TXT" -> "text/plain"
        else -> "*/*"
    }

    try {
        val contentUri: android.net.Uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            fileToOpen
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(intent, "Ouvrir '${doc.title}' avec...")
        val resInfoList = context.packageManager.queryIntentActivities(chooser, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        for (resolveInfo in resInfoList) {
            val packageName = resolveInfo.activityInfo.packageName
            context.grantUriPermission(packageName, contentUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(chooser)
    } catch (e: Exception) {
        shareDocumentText(context, doc)
    }
}

@Composable
fun PdfRendererView(
    file: java.io.File,
    zoomScale: Float,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(file, zoomScale) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var pageCount by remember(file) { mutableIntStateOf(1) }
    var currentPage by remember { mutableIntStateOf(0) }
    var renderError by remember { mutableStateOf(false) }

    LaunchedEffect(file, currentPage, zoomScale) {
        withContext(Dispatchers.IO) {
            try {
                if (file.exists() && file.length() > 0) {
                    val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    val pdfRenderer = PdfRenderer(pfd)
                    pageCount = pdfRenderer.pageCount
                    val safePage = currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                    val page = pdfRenderer.openPage(safePage)

                    val renderWidth = (page.width * 2 * zoomScale).toInt().coerceAtLeast(100)
                    val renderHeight = (page.height * 2 * zoomScale).toInt().coerceAtLeast(100)

                    val bmp = android.graphics.Bitmap.createBitmap(renderWidth, renderHeight, android.graphics.Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bmp)
                    canvas.drawColor(android.graphics.Color.WHITE)

                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    pdfRenderer.close()
                    pfd.close()
                    bitmap = bmp
                    renderError = false
                } else {
                    renderError = true
                }
            } catch (e: Exception) {
                renderError = true
            }
        }
    }

    if (bitmap != null && !renderError) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                shadowElevation = 4.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Page du PDF",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
            }

            if (pageCount > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { if (currentPage > 0) currentPage-- },
                        enabled = currentPage > 0
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Page précédente")
                    }
                    Text(
                        text = "Page ${currentPage + 1} / $pageCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(
                        onClick = { if (currentPage < pageCount - 1) currentPage++ },
                        enabled = currentPage < pageCount - 1
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Page suivante")
                    }
                }
            }
        }
    }
}

private fun shareDocumentText(context: android.content.Context, doc: DocumentItem) {
    try {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, doc.title)
            putExtra(
                Intent.EXTRA_TEXT,
                "📄 *${doc.title}*\nFormat: ${doc.fileType} | Catégorie: ${doc.category}\n\n${doc.extractedText.ifBlank { doc.summaryText }}"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Partager '${doc.title}' via..."))
    } catch (_: Exception) {
        Toast.makeText(context, "Impossible de partager le document", Toast.LENGTH_SHORT).show()
    }
}

private fun calculateDaysRemaining(expiryDateStr: String): Long {
    return try {
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRENCH)
        val expiryDate = sdf.parse(expiryDateStr) ?: return 1L
        val todayCal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val expiryCal = java.util.Calendar.getInstance().apply {
            time = expiryDate
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val diffInMillis = expiryCal.timeInMillis - todayCal.timeInMillis
        val days = diffInMillis / (1000 * 60 * 60 * 24)
        if (days < 0) 0L else days
    } catch (e: Exception) {
        1L
    }
}

private fun parseMetadataJson(jsonStr: String): List<Pair<String, String>> {
    return try {
        val clean = jsonStr.trim().removePrefix("{").removeSuffix("}")
        if (clean.isBlank()) return emptyList()
        clean.split(",").mapNotNull { part ->
            val kv = part.split(":")
            if (kv.size == 2) {
                val key = kv[0].trim().removeSurrounding("\"")
                val value = kv[1].trim().removeSurrounding("\"")
                Pair(key, value)
            } else null
        }
    } catch (e: Exception) {
        listOf(Pair("Statut", "Données traitées"))
    }
}
