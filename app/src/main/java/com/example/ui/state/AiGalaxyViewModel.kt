package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGalaxyRepository
import com.example.data.local.AiGalaxyDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.model.AiCategory
import com.example.domain.model.AiTool
import com.example.domain.model.Announcement
import com.example.domain.model.PricingModel
import com.example.domain.model.SortOption
import com.example.domain.model.ThemeMode
import com.example.domain.model.ToolCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FilterState(
    val query: String = "",
    val selectedCategory: AiCategory? = null,
    val selectedPricing: PricingModel? = null,
    val sortOption: SortOption = SortOption.FEATURED
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            query.takeIf { it.isNotBlank() },
            selectedCategory,
            selectedPricing
        ).size
}

data class AiGalaxyUiState(
    val allTools: List<AiTool> = emptyList(),
    val filteredTools: List<AiTool> = emptyList(),
    val featuredTools: List<AiTool> = emptyList(),
    val trendingTools: List<AiTool> = emptyList(),
    val recentTools: List<AiTool> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val collections: List<ToolCollection> = emptyList(),
    val compareToolIds: List<String> = listOf("chatgpt", "google-gemini", "claude"),
    val announcements: List<Announcement> = emptyList(),
    val newsletterEmails: List<String> = emptyList(),
    val filterState: FilterState = FilterState(),
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isAnnualBilling: Boolean = true
) {
    val compareTools: List<AiTool>
        get() = compareToolIds.mapNotNull { id -> allTools.firstOrNull { it.id == id } }

    val favoriteTools: List<AiTool>
        get() = allTools.filter { it.id in favoriteIds }

    val activeAnnouncements: List<Announcement>
        get() = announcements.filter { it.isActive }
}

class AiGalaxyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AiGalaxyRepository(
        database = AiGalaxyDatabase.getInstance(application),
        prefs = UserPreferencesRepository(application)
    )

    private val _filterState = MutableStateFlow(FilterState())

    private val catalogFlow = combine(
        repository.tools,
        repository.favoriteIds,
        repository.collections,
        repository.compareIds,
        _filterState
    ) { tools, favorites, collections, compareIds, filters ->
        CatalogSnapshot(tools, favorites, collections, compareIds, filters)
    }

    private val metaFlow = combine(
        repository.announcements,
        repository.newsletterEmails,
        repository.themeMode,
        repository.isAnnualBilling
    ) { announcements, newsletterEmails, themeMode, isAnnual ->
        MetaSnapshot(announcements, newsletterEmails, themeMode, isAnnual)
    }

    val uiState: StateFlow<AiGalaxyUiState> = combine(catalogFlow, metaFlow) { catalog, meta ->
        val filtered = filterAndSortTools(catalog.tools, catalog.filters)
        AiGalaxyUiState(
            allTools = catalog.tools,
            filteredTools = filtered,
            featuredTools = catalog.tools.filter { it.isFeatured },
            trendingTools = catalog.tools.filter { it.isTrending },
            recentTools = catalog.tools.filter { it.isRecentlyAdded },
            favoriteIds = catalog.favorites,
            collections = catalog.collections,
            compareToolIds = catalog.compareIds,
            announcements = meta.announcements,
            newsletterEmails = meta.newsletterEmails,
            filterState = catalog.filters,
            themeMode = meta.themeMode,
            isAnnualBilling = meta.isAnnual
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AiGalaxyUiState()
    )

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategory(category: AiCategory?) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun selectPricing(pricing: PricingModel?) {
        _filterState.value = _filterState.value.copy(selectedPricing = pricing)
    }

    fun selectSort(sortOption: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sortOption)
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    fun toggleFavorite(toolId: String) {
        val isFav = toolId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavorite(toolId, isFav)
        }
    }

    fun createCollection(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCollection(name, description)
        }
    }

    fun deleteCollection(id: Long) {
        viewModelScope.launch {
            repository.deleteCollection(id)
        }
    }

    fun toggleToolInCollection(collectionId: Long, toolId: String) {
        val collection = uiState.value.collections.firstOrNull { it.id == collectionId } ?: return
        val isMember = toolId in collection.toolIds
        viewModelScope.launch {
            repository.toggleToolInCollection(collectionId, toolId, isMember)
        }
    }

    fun toggleCompareTool(toolId: String): Boolean {
        val current = uiState.value.compareToolIds
        return if (toolId in current) {
            val next = current.filterNot { it == toolId }
            viewModelScope.launch { repository.setCompareIds(next) }
            true
        } else if (current.size < 3) {
            val next = current + toolId
            viewModelScope.launch { repository.setCompareIds(next) }
            true
        } else {
            false
        }
    }

    fun setCompareSlot(slotIndex: Int, toolId: String?) {
        val current = uiState.value.compareToolIds.toMutableList()
        if (toolId == null) {
            if (slotIndex in current.indices) {
                current.removeAt(slotIndex)
            }
        } else {
            val withoutDuplicate = current.filterNot { it == toolId }.toMutableList()
            if (slotIndex < withoutDuplicate.size) {
                withoutDuplicate[slotIndex] = toolId
            } else {
                withoutDuplicate.add(toolId)
            }
            current.clear()
            current.addAll(withoutDuplicate.take(3))
        }
        viewModelScope.launch { repository.setCompareIds(current) }
    }

    fun clearCompare() {
        viewModelScope.launch { repository.setCompareIds(emptyList()) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setAnnualBilling(annual: Boolean) {
        viewModelScope.launch { repository.setAnnualBilling(annual) }
    }

    fun saveTool(tool: AiTool) {
        viewModelScope.launch { repository.upsertTool(tool) }
    }

    fun deleteTool(toolId: String) {
        viewModelScope.launch { repository.deleteTool(toolId) }
    }

    fun restoreDefaultCatalog() {
        viewModelScope.launch { repository.restoreDefaultCatalog() }
    }

    fun addAnnouncement(title: String, message: String) {
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch { repository.addAnnouncement(title, message) }
    }

    fun toggleAnnouncement(id: Long, active: Boolean) {
        viewModelScope.launch { repository.toggleAnnouncement(id, active) }
    }

    fun deleteAnnouncement(id: Long) {
        viewModelScope.launch { repository.deleteAnnouncement(id) }
    }

    fun saveNewsletterDraft(email: String) {
        viewModelScope.launch { repository.saveNewsletterDraft(email) }
    }

    private data class CatalogSnapshot(
        val tools: List<AiTool>,
        val favorites: Set<String>,
        val collections: List<ToolCollection>,
        val compareIds: List<String>,
        val filters: FilterState
    )

    private data class MetaSnapshot(
        val announcements: List<Announcement>,
        val newsletterEmails: List<String>,
        val themeMode: ThemeMode,
        val isAnnual: Boolean
    )

    companion object {
        fun filterAndSortTools(tools: List<AiTool>, filters: FilterState): List<AiTool> {
            val normalizedQuery = filters.query.trim().lowercase()
            val matched = tools.filter { tool ->
                val matchesQuery = normalizedQuery.isEmpty() ||
                    tool.name.lowercase().contains(normalizedQuery) ||
                    tool.developer.lowercase().contains(normalizedQuery) ||
                    tool.tagline.lowercase().contains(normalizedQuery) ||
                    tool.description.lowercase().contains(normalizedQuery) ||
                    tool.category.displayName.lowercase().contains(normalizedQuery)

                val matchesCategory = filters.selectedCategory == null ||
                    tool.category == filters.selectedCategory

                val matchesPricing = filters.selectedPricing == null ||
                    tool.pricingModel == filters.selectedPricing

                matchesQuery && matchesCategory && matchesPricing
            }

            return when (filters.sortOption) {
                SortOption.FEATURED -> matched.sortedWith(
                    compareByDescending<AiTool> { it.isFeatured }
                        .thenByDescending { it.isTrending }
                        .thenBy { it.name.lowercase() }
                )
                SortOption.NAME_ASC -> matched.sortedBy { it.name.lowercase() }
                SortOption.NAME_DESC -> matched.sortedByDescending { it.name.lowercase() }
                SortOption.RECENTLY_ADDED -> matched.sortedWith(
                    compareByDescending<AiTool> { it.isRecentlyAdded || it.isCustomEntry }
                        .thenBy { it.name.lowercase() }
                )
            }
        }
    }
}
