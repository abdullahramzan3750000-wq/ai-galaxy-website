package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.domain.model.AiCategory
import com.example.domain.model.PricingModel
import com.example.domain.model.SortOption
import com.example.ui.components.AiToolCard
import com.example.ui.components.EmptyResultsCard
import com.example.ui.components.GalaxySearchField
import com.example.ui.components.IndependenceBanner
import com.example.ui.components.openExternalUrl
import com.example.ui.state.AiGalaxyUiState

@Composable
fun ExploreScreen(
    uiState: AiGalaxyUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (AiCategory?) -> Unit,
    onPricingSelect: (PricingModel?) -> Unit,
    onSortSelect: (SortOption) -> Unit,
    onClearFilters: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val filters = uiState.filterState
    var showSortMenu by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = when {
            maxWidth >= 980.dp -> 3
            maxWidth >= 620.dp -> 2
            else -> 1
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .widthIn(max = 1150.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(columns) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Explore AI Tools",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Showing ${uiState.filteredTools.size} of ${uiState.allTools.size} verified AI tools",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    GalaxySearchField(
                        query = filters.query,
                        onQueryChange = onQueryChange
                    )

                    // Category filter row
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filters.selectedCategory == null,
                                onClick = { onCategorySelect(null) },
                                label = { Text("All Categories") },
                                modifier = Modifier.testTag("filter_cat_all")
                            )
                        }
                        items(AiCategory.entries) { cat ->
                            FilterChip(
                                selected = filters.selectedCategory == cat,
                                onClick = {
                                    onCategorySelect(if (filters.selectedCategory == cat) null else cat)
                                },
                                label = { Text(cat.displayName) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        tint = cat.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("filter_cat_${cat.id}")
                            )
                        }
                    }

                    // Pricing + Sort + Clear row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = filters.selectedPricing == null,
                                    onClick = { onPricingSelect(null) },
                                    label = { Text("All Pricing") }
                                )
                            }
                            items(PricingModel.entries) { model ->
                                FilterChip(
                                    selected = filters.selectedPricing == model,
                                    onClick = {
                                        onPricingSelect(if (filters.selectedPricing == model) null else model)
                                    },
                                    label = { Text(model.label) },
                                    modifier = Modifier.testTag("filter_pricing_${model.id}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box {
                            OutlinedButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sort_dropdown_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort tools",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(filters.sortOption.label, maxLines = 1)
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            onSortSelect(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (filters.activeFilterCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${filters.activeFilterCount} active filter(s)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            TextButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("clear_all_filters_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ClearAll,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Clear Filters")
                            }
                        }
                    }
                }
            }

            if (uiState.filteredTools.isEmpty()) {
                item(span = { GridItemSpan(columns) }) {
                    EmptyResultsCard(
                        title = "No matching AI tools",
                        subtitle = "Try broadening your search query or resetting category and pricing filters.",
                        actionLabel = "Clear All Filters",
                        onAction = onClearFilters,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                items(uiState.filteredTools, key = { it.id }) { tool ->
                    AiToolCard(
                        tool = tool,
                        isFavorite = tool.id in uiState.favoriteIds,
                        isCompared = tool.id in uiState.compareToolIds,
                        onToggleFavorite = { onToggleFavorite(tool.id) },
                        onToggleCompare = { onToggleCompare(tool.id) },
                        onViewDetails = { onViewDetails(tool.id) },
                        onVisitWebsite = { openExternalUrl(context, tool.officialUrl) }
                    )
                }
            }

            item(span = { GridItemSpan(columns) }) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    IndependenceBanner()
                }
            }
        }
    }
}
