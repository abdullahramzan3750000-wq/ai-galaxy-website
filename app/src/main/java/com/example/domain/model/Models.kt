package com.example.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class AiCategory(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val accentColor: Color,
    val icon: ImageVector
) {
    CHATBOTS(
        id = "chatbots",
        displayName = "Chatbots",
        subtitle = "Conversational assistants, reasoning & search",
        accentColor = Color(0xFF38BDF8),
        icon = Icons.Rounded.Forum
    ),
    IMAGE_AI(
        id = "image-ai",
        displayName = "Image AI",
        subtitle = "Image generation, design & visual editing",
        accentColor = Color(0xFFA855F7),
        icon = Icons.Rounded.Image
    ),
    VIDEO_AI(
        id = "video-ai",
        displayName = "Video AI",
        subtitle = "Text-to-video, motion & cinematic synthesis",
        accentColor = Color(0xFFF43F5E),
        icon = Icons.Rounded.Movie
    ),
    AUDIO_AI(
        id = "audio-ai",
        displayName = "Audio AI",
        subtitle = "Voice synthesis, dubbing & AI music creation",
        accentColor = Color(0xFF10B981),
        icon = Icons.Rounded.GraphicEq
    ),
    CODING(
        id = "coding",
        displayName = "Coding",
        subtitle = "AI code editors, autocomplete & dev agents",
        accentColor = Color(0xFF6366F1),
        icon = Icons.Rounded.Code
    ),
    PRODUCTIVITY(
        id = "productivity",
        displayName = "Productivity",
        subtitle = "Writing, knowledge bases & workflow assistants",
        accentColor = Color(0xFFF59E0B),
        icon = Icons.Rounded.AutoAwesome
    );

    companion object {
        fun fromId(id: String): AiCategory =
            entries.firstOrNull { it.id == id } ?: CHATBOTS
    }
}

enum class PricingModel(
    val id: String,
    val label: String
) {
    FREE("free", "Free"),
    FREEMIUM("freemium", "Freemium"),
    PAID("paid", "Paid");

    companion object {
        fun fromId(id: String): PricingModel =
            entries.firstOrNull { it.id == id } ?: FREEMIUM
    }
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    NAME_ASC("Name (A–Z)"),
    NAME_DESC("Name (Z–A)"),
    RECENTLY_ADDED("Recently Added")
}

enum class ThemeMode(val label: String) {
    DARK("Dark Galaxy"),
    LIGHT("Light Slate"),
    SYSTEM("System Default")
}

enum class LegalDocumentType(val title: String) {
    ABOUT("About AI Galaxy"),
    PRIVACY("Privacy Policy (Draft)"),
    TERMS("Terms of Service (Draft)"),
    REFUND("Refund & Cancellation Policy (Draft)"),
    DISCLAIMER("Independence & Pricing Disclaimer")
}

data class AiTool(
    val id: String,
    val name: String,
    val developer: String,
    val tagline: String,
    val description: String,
    val category: AiCategory,
    val pricingModel: PricingModel,
    val verifiedPricingSummary: String,
    val hasFreeTier: Boolean,
    val officialUrl: String,
    val affiliateUrl: String? = null,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val isSponsored: Boolean = false,
    val isCustomEntry: Boolean = false,
    val features: List<String>,
    val useCases: List<String>,
    val platforms: List<String>,
    val badgeInitials: String,
    val accentHex: Long
)

data class ToolCollection(
    val id: Long,
    val name: String,
    val description: String,
    val toolIds: List<String>
)

data class Announcement(
    val id: Long,
    val title: String,
    val message: String,
    val isActive: Boolean,
    val createdAt: Long
)
