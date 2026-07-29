package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentItem
import com.example.ui.components.DocuButton
import com.example.ui.viewmodel.AnalysisState
import com.example.ui.viewmodel.DocumentViewModel

@Composable
fun AnalysisScreen(
    documentViewModel: DocumentViewModel,
    onAnalysisFinished: (documentId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val analysisState by documentViewModel.analysisState.collectAsState()

    val rotationTransition = rememberInfiniteTransition(label = "spin")
    val rotation by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LaunchedEffect(analysisState) {
        if (analysisState is AnalysisState.Completed) {
            val doc = (analysisState as AnalysisState.Completed).document
            onAnalysisFinished(doc.id)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .testTag("analysis_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(120.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(110.dp)
                        .rotate(rotation)
                ) {}

                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Analyse Intelligente en cours",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val currentStepText = when (val state = analysisState) {
                is AnalysisState.Processing -> state.stepName
                is AnalysisState.Completed -> "Analyse terminée avec succès !"
                else -> "Traitement du document par le réseau neuronal..."
            }

            Text(
                text = currentStepText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            val progressValue = when (val state = analysisState) {
                is AnalysisState.Processing -> state.progress
                is AnalysisState.Completed -> 1.0f
                else -> 0.2f
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progression",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${(progressValue * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    AnalysisStepItem(
                        title = "1. Extraction de texte OCR Vision",
                        isDone = progressValue >= 0.35f,
                        isCurrent = progressValue < 0.35f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AnalysisStepItem(
                        title = "2. Classification par modèle IA",
                        isDone = progressValue >= 0.65f,
                        isCurrent = progressValue >= 0.35f && progressValue < 0.65f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AnalysisStepItem(
                        title = "3. Structuration & Métadonnées",
                        isDone = progressValue >= 0.90f,
                        isCurrent = progressValue >= 0.65f && progressValue < 0.90f
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalysisStepItem(
    title: String,
    isDone: Boolean,
    isCurrent: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isDone) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF22C55E),
                modifier = Modifier.size(18.dp)
            )
        } else if (isCurrent) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Normal,
                color = if (isDone) Color(0xFF22C55E) else if (isCurrent) MaterialTheme.colorScheme.primary else Color.Gray
            )
        )
    }
}
