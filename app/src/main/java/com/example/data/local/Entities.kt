package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteToolEntity(
    @PrimaryKey val toolId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "collection_tools",
    primaryKeys = ["collectionId", "toolId"]
)
data class CollectionToolCrossRef(
    val collectionId: Long,
    val toolId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_tools")
data class CustomToolEntity(
    @PrimaryKey val id: String,
    val name: String,
    val developer: String,
    val tagline: String,
    val description: String,
    val categoryId: String,
    val pricingModelId: String,
    val verifiedPricingSummary: String,
    val hasFreeTier: Boolean,
    val officialUrl: String,
    val affiliateUrl: String?,
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val isRecentlyAdded: Boolean,
    val isSponsored: Boolean,
    val featuresDelimited: String,
    val useCasesDelimited: String,
    val platformsDelimited: String,
    val badgeInitials: String,
    val accentHex: Long
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "newsletter_drafts")
data class NewsletterDraftEntity(
    @PrimaryKey val email: String,
    val createdAt: Long = System.currentTimeMillis()
)
