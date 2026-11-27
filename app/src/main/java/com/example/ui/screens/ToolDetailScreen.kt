package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AiToolCard
import com.example.ui.components.EmptyResultsCard
import com.example.ui.components.GlassCard
import com.example.ui.components.IndependenceBanner
import com.example.ui.components.PricingBadge
import com.example.ui.components.ToolMonogramBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.state.AiGalaxyUiState
import com.example.ui.theme.EmeraldFree

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolDetailScreen(
    toolId: String,
    uiState: AiGalaxyUiState,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onToggleToolInCollection: (Long, String) -> Unit,
    onCreateCollection: (String, String) -> Unit,
    onOpenTool: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tool = uiState.allTools.firstOrNull { it.id == toolId }
    var showCollectionDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (tool == null) {
            Column(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .padding(16.dp)
            ) {
                OutlinedButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Back")
                }
                Spacer(Modifier.height(16.dp))
                EmptyResultsCard(
                    title = "Tool Not Found",
                    subtitle = "This entry may have been removed from your local catalog.",
                    actionLabel = "Go Back",
                    onAction = onBack
                )
            }
            return
        }

        val isFavorite = tool.id in uiState.favoriteIds
        val isCompared = tool.id in uiState.compareToolIds
        val similarTools = uiState.allTools.filter { it.category == tool.category && it.id != tool.id }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tool.category.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = tool.category.accentColor
                    )
                }
            }

            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ToolMonogramBadge(tool = tool, size = 60.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tool.name, style = MaterialTheme.typography.headlineLarge)
                            Text(
                                text = "Developed by ${tool.developer}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PricingBadge(pricingModel = tool.pricingModel)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = tool.description,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { openExternalUrl(context, tool.affiliateUrl ?: tool.officialUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("detail_visit_official_button")
                    ) {
                        Text("Visit Official Website (${tool.officialUrl.removePrefix("https://")})")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onToggleFavorite(tool.id) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFavorite) "Saved" else "Favorite")
                        }
                        OutlinedButton(
                            onClick = { showCollectionDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CreateNewFolder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Collections")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { onToggleCompare(tool.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isCompared) "Added to Compare Matrix" else "Add to Compare Matrix (Max 3)")
                    }
                }
            }

            item {
                GlassCard {
                    Text("Verified Pricing & Access", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PricingBadge(pricingModel = tool.pricingModel)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (tool.hasFreeTier) "Includes free tier / trial" else "Paid plan required",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (tool.hasFreeTier) EmeraldFree else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tool.verifiedPricingSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tool.platforms.forEach { platform ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = platform,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Text("Key Capabilities", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tool.features.forEach { feature ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = feature, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Common Use Cases", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tool.useCases.forEach { useCase ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = useCase,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (similarTools.isNotEmpty()) {
                item {
                    Text(
                        text = "Similar ${tool.category.displayName} Tools",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(similarTools, key = { it.id }) { similar ->
                            AiToolCard(
                                tool = similar,
                                isFavorite = similar.id in uiState.favoriteIds,
                                isCompared = similar.id in uiState.compareToolIds,
                                onToggleFavorite = { onToggleFavorite(similar.id) },
                                onToggleCompare = { onToggleCompare(similar.id) },
                                onViewDetails = { onOpenTool(similar.id) },
                                onVisitWebsite = { openExternalUrl(context, similar.officialUrl) },
                                modifier = Modifier.width(290.dp)
                            )
                        }
                    }
                }
            }

            item {
                IndependenceBanner()
            }
        }
    }

    if (showCollectionDialog && tool != null) {
        CollectionPickerDialog(
            toolName = tool.name,
            toolId = tool.id,
            uiState = uiState,
            onToggleMember = onToggleToolInCollection,
            onCreateCollection = onCreateCollection,
            onDismiss = { showCollectionDialog = false }
        )
    }
}

@Composable
private fun CollectionPickerDialog(
    toolName: String,
    toolId: String,
    uiState: AiGalaxyUiState,
    onToggleMember: (Long, String) -> Unit,
    onCreateCollection: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save $toolName to Collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (uiState.collections.isEmpty()) {
                    Text(
                        "No collections yet. Create one below to organize your AI stack.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.collections.forEach { collection ->
                        val checked = toolId in collection.toolIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { onToggleMember(collection.id, toolId) }
                            )
                            Text(
                                text = "${collection.name} (${collection.toolIds.size})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("New collection name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newName.isNotBlank()) {
                        onCreateCollection(newName, "Custom AI stack")
                        newName = ""
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(if (newName.isNotBlank()) "Create" else "Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
