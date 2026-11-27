package com.example.data

import com.example.data.local.AiGalaxyDatabase
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionToolCrossRef
import com.example.data.local.CustomToolEntity
import com.example.data.local.FavoriteToolEntity
import com.example.data.local.NewsletterDraftEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.model.AiCategory
import com.example.domain.model.AiTool
import com.example.domain.model.Announcement
import com.example.domain.model.PricingModel
import com.example.domain.model.ThemeMode
import com.example.domain.model.ToolCollection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class AiGalaxyRepository(
    private val database: AiGalaxyDatabase,
    private val prefs: UserPreferencesRepository
) {
    private val favoriteDao = database.favoriteDao()
    private val collectionDao = database.collectionDao()
    private val customToolDao = database.customToolDao()
    private val announcementDao = database.announcementDao()
    private val newsletterDraftDao = database.newsletterDraftDao()

    val tools: Flow<List<AiTool>> = combine(
        customToolDao.observeCustomTools(),
        prefs.deletedSeedIds
    ) { customEntities, deletedSeedIds ->
        val overrides = customEntities.associateBy { it.id }
        val baseTools = CatalogSeed.initialTools
            .filterNot { it.id in deletedSeedIds }
            .map { seed -> overrides[seed.id]?.toDomain() ?: seed }
        val seedIds = CatalogSeed.initialTools.map { it.id }.toSet()
        val addedCustom = customEntities
            .filter { it.id !in seedIds }
            .map { it.toDomain() }
        baseTools + addedCustom
    }

    val favoriteIds: Flow<Set<String>> = favoriteDao.observeFavorites()
        .map { list -> list.map { it.toolId }.toSet() }

    val collections: Flow<List<ToolCollection>> = combine(
        collectionDao.observeCollections(),
        collectionDao.observeCollectionRefs()
    ) { collections, refs ->
        val grouped = refs.groupBy { it.collectionId }
        collections.map { entity ->
            ToolCollection(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                toolIds = grouped[entity.id]?.map { it.toolId }.orEmpty()
            )
        }
    }

    val announcements: Flow<List<Announcement>> = announcementDao.observeAnnouncements()
        .map { list ->
            list.map {
                Announcement(
                    id = it.id,
                    title = it.title,
                    message = it.message,
                    isActive = it.isActive,
                    createdAt = it.createdAt
                )
            }
        }

    val newsletterEmails: Flow<List<String>> = newsletterDraftDao.observeDrafts()
        .map { list -> list.map { it.email } }

    val themeMode: Flow<ThemeMode> = prefs.themeMode
    val isAnnualBilling: Flow<Boolean> = prefs.isAnnualBilling
    val compareIds: Flow<List<String>> = prefs.compareIds

    suspend fun toggleFavorite(toolId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteDao.removeFavorite(toolId)
        } else {
            favoriteDao.addFavorite(FavoriteToolEntity(toolId = toolId))
        }
    }

    suspend fun createCollection(name: String, description: String): Long {
        return collectionDao.insertCollection(
            CollectionEntity(name = name.trim(), description = description.trim())
        )
    }

    suspend fun deleteCollection(id: Long) {
        collectionDao.deleteRefsForCollection(id)
        collectionDao.deleteCollection(id)
    }

    suspend fun toggleToolInCollection(collectionId: Long, toolId: String, isMember: Boolean) {
        if (isMember) {
            collectionDao.removeToolFromCollection(collectionId, toolId)
        } else {
            collectionDao.addToolToCollection(
                CollectionToolCrossRef(collectionId = collectionId, toolId = toolId)
            )
        }
    }

    suspend fun upsertTool(tool: AiTool) {
        customToolDao.upsertTool(tool.toEntity())
    }

    suspend fun deleteTool(toolId: String) {
        val isSeed = CatalogSeed.initialTools.any { it.id == toolId }
        if (isSeed) {
            prefs.markSeedDeleted(toolId)
        }
        customToolDao.deleteTool(toolId)
    }

    suspend fun restoreDefaultCatalog() {
        prefs.restoreSeedCatalog()
    }

    suspend fun addAnnouncement(title: String, message: String) {
        announcementDao.insertAnnouncement(
            AnnouncementEntity(title = title.trim(), message = message.trim(), isActive = true)
        )
    }

    suspend fun toggleAnnouncement(id: Long, active: Boolean) {
        announcementDao.setAnnouncementActive(id, active)
    }

    suspend fun deleteAnnouncement(id: Long) {
        announcementDao.deleteAnnouncement(id)
    }

    suspend fun saveNewsletterDraft(email: String) {
        newsletterDraftDao.saveDraft(NewsletterDraftEntity(email = email.trim().lowercase()))
    }

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setAnnualBilling(annual: Boolean) = prefs.setAnnualBilling(annual)
    suspend fun setCompareIds(ids: List<String>) = prefs.setCompareIds(ids)

    private fun CustomToolEntity.toDomain(): AiTool = AiTool(
        id = id,
        name = name,
        developer = developer,
        tagline = tagline,
        description = description,
        category = AiCategory.fromId(categoryId),
        pricingModel = PricingModel.fromId(pricingModelId),
        verifiedPricingSummary = verifiedPricingSummary,
        hasFreeTier = hasFreeTier,
        officialUrl = officialUrl,
        affiliateUrl = affiliateUrl,
        isFeatured = isFeatured,
        isTrending = isTrending,
        isRecentlyAdded = isRecentlyAdded,
        isSponsored = isSponsored,
        isCustomEntry = true,
        features = featuresDelimited.split("|").filter { it.isNotBlank() },
        useCases = useCasesDelimited.split("|").filter { it.isNotBlank() },
        platforms = platformsDelimited.split("|").filter { it.isNotBlank() },
        badgeInitials = badgeInitials,
        accentHex = accentHex
    )

    private fun AiTool.toEntity(): CustomToolEntity = CustomToolEntity(
        id = id,
        name = name,
        developer = developer,
        tagline = tagline,
        description = description,
        categoryId = category.id,
        pricingModelId = pricingModel.id,
        verifiedPricingSummary = verifiedPricingSummary,
        hasFreeTier = hasFreeTier,
        officialUrl = officialUrl,
        affiliateUrl = affiliateUrl,
        isFeatured = isFeatured,
        isTrending = isTrending,
        isRecentlyAdded = isRecentlyAdded,
        isSponsored = isSponsored,
        featuresDelimited = features.joinToString("|"),
        useCasesDelimited = useCases.joinToString("|"),
        platformsDelimited = platforms.joinToString("|"),
        badgeInitials = badgeInitials,
        accentHex = accentHex
    )
}
