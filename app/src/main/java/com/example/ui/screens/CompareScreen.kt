package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AiTool
import com.example.ui.components.EmptyResultsCard
import com.example.ui.components.GlassCard
import com.example.ui.components.IndependenceBanner
import com.example.ui.components.PricingBadge
import com.example.ui.components.ToolMonogramBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.state.AiGalaxyUiState

@Composable
fun CompareScreen(
    uiState: AiGalaxyUiState,
    onSetCompareSlot: (Int, String?) -> Unit,
    onClearCompare: () -> Unit,
    onViewDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTools = uiState.compareTools
    var pickingSlot by remember { mutableStateOf<Int?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1100.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Compare AI Tools", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Side-by-side matrix of features, verified pricing, and platforms (up to 3 tools).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedTools.isNotEmpty()) {
                        TextButton(onClick = onClearCompare) { Text("Clear All") }
                    }
                }
            }

            // Slot Selector Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (slot in 0 until 3) {
                        val tool = selectedTools.getOrNull(slot)
                        OutlinedButton(
                            onClick = { pickingSlot = slot },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("compare_slot_$slot"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (tool == null) Icons.Rounded.Add else Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tool?.name ?: "Add Tool",
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (selectedTools.isEmpty()) {
                item {
                    EmptyResultsCard(
                        title = "No Tools Selected",
                        subtitle = "Choose up to 3 AI tools above to compare pricing, capabilities, and platforms side by side.",
                        actionLabel = "Select First Tool",
                        onAction = { pickingSlot = 0 }
                    )
                }
            } else {
                item {
                    val horizontalScroll = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalScroll),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        selectedTools.forEachIndexed { index, tool ->
                            CompareColumnCard(
                                tool = tool,
                                onSwap = { pickingSlot = index },
                                onRemove = { onSetCompareSlot(index, null) },
                                onViewDetails = { onViewDetails(tool.id) },
                                onVisitWebsite = { openExternalUrl(context, tool.officialUrl) }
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

    pickingSlot?.let { slot ->
        ToolPickerDialog(
            allTools = uiState.allTools,
            currentlySelectedIds = uiState.compareToolIds.toSet(),
            onSelect = { chosenId ->
                onSetCompareSlot(slot, chosenId)
                pickingSlot = null
            },
            onDismiss = { pickingSlot = null }
        )
    }
}

@Composable
private fun CompareColumnCard(
    tool: AiTool,
    onSwap: () -> Unit,
    onRemove: () -> Unit,
    onViewDetails: () -> Unit,
    onVisitWebsite: () -> Unit
) {
    GlassCard(
        modifier = Modifier.width(275.dp),
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                ToolMonogramBadge(tool = tool, size = 40.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(tool.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        tool.developer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onRemove, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Rounded.Close, contentDescription = "Remove ${tool.name}")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Spacer(modifier = Modifier.height(10.dp))

        CompareRow("Category", tool.category.displayName)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Pricing Tier", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        PricingBadge(pricingModel = tool.pricingModel)
        Spacer(modifier = Modifier.height(8.dp))
        CompareRow("Free Tier", if (tool.hasFreeTier) "Yes (Verified)" else "No (Paid Required)")
        Spacer(modifier = Modifier.height(8.dp))
        CompareRow("Verified Pricing", tool.verifiedPricingSummary)
        Spacer(modifier = Modifier.height(8.dp))
        CompareRow("Platforms", tool.platforms.joinToString(", "))
        Spacer(modifier = Modifier.height(8.dp))
        CompareRow("Key Features", tool.features.joinToString("\n• ", prefix = "• "))
        Spacer(modifier = Modifier.height(8.dp))
        CompareRow("Best Use Cases", tool.useCases.joinToString(", "))

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onSwap,
                modifier = Modifier.weight(1f)
            ) {
                Text("Swap")
            }
            OutlinedButton(
                onClick = onViewDetails,
                modifier = Modifier.weight(1f)
            ) {
                Text("Details")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onVisitWebsite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Visit Official Site")
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun CompareRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ToolPickerDialog(
    allTools: List<AiTool>,
    currentlySelectedIds: Set<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Tool to Compare") },
        text = {
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(allTools, key = { it.id }) { tool ->
                    val alreadyIn = tool.id in currentlySelectedIds
                    TextButton(
                        onClick = { onSelect(tool.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${tool.name} (${tool.category.displayName})")
                            if (alreadyIn) {
                                Text(
                                    "Selected",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
