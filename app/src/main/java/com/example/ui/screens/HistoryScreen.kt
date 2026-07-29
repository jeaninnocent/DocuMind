package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentCategory
import com.example.data.model.DocumentItem
import com.example.ui.components.DocumentItemRow
import com.example.ui.viewmodel.DocumentViewModel

@Composable
fun HistoryScreen(
    documentViewModel: DocumentViewModel,
    onSelectDocument: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val documents by documentViewModel.documents.collectAsState()
    val selectedCategory by documentViewModel.selectedCategoryFilter.collectAsState()
    var searchInput by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }

    val filteredList = documents.filter { doc ->
        val matchesCategory = selectedCategory == null || doc.category == selectedCategory!!.name
        val matchesFavorites = !onlyFavorites || doc.isFavorite
        val matchesSearch = searchInput.isBlank() ||
                doc.title.contains(searchInput, ignoreCase = true) ||
                doc.summaryText.contains(searchInput, ignoreCase = true) ||
                doc.category.contains(searchInput, ignoreCase = true)

        matchesCategory && matchesFavorites && matchesSearch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
            .testTag("history_screen")
    ) {
        Text(
            text = "Historique des Documents",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Text(
            text = "Consultez, filtrez et organisez vos documents classés par l'IA",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchInput,
            onValueChange = { searchInput = it },
            placeholder = { Text("Rechercher un document...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !onlyFavorites,
                    onClick = {
                        documentViewModel.setCategoryFilter(null)
                        onlyFavorites = false
                    },
                    label = { Text("Tous (${documents.size})") }
                )
            }

            item {
                FilterChip(
                    selected = onlyFavorites,
                    onClick = { onlyFavorites = !onlyFavorites },
                    label = { Text("Favoris") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (onlyFavorites) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            items(DocumentCategory.entries.toTypedArray()) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        if (selectedCategory == category) {
                            documentViewModel.setCategoryFilter(null)
                        } else {
                            documentViewModel.setCategoryFilter(category)
                        }
                    },
                    label = { Text(category.displayName) },
                    leadingIcon = {
                        Icon(
                            imageVector = category.getIcon(),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Aucun document ne correspond à vos filtres.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList, key = { it.id }) { doc ->
                    DocumentItemRow(
                        document = doc,
                        onClick = { onSelectDocument(doc.id) },
                        onFavoriteToggle = {
                            documentViewModel.toggleFavorite(doc.id, doc.isFavorite)
                        }
                    )
                }
            }
        }
    }
}
