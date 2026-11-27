package com.example.ui.screens

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AiCategory
import com.example.domain.model.AiTool
import com.example.domain.model.LegalDocumentType
import com.example.ui.components.AiToolCard
import com.example.ui.components.GalaxySearchField
import com.example.ui.components.GlassCard
import com.example.ui.components.IndependenceBanner
import com.example.ui.components.openExternalUrl
import com.example.ui.state.AiGalaxyUiState
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.GalaxyViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: AiGalaxyUiState,
    onSearchSubmit: (String) -> Unit,
    onExploreClick: () -> Unit,
    onCategoryClick: (AiCategory) -> Unit,
    onToolDetailsClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onPricingClick: () -> Unit,
    onContactClick: () -> Unit,
    onAdminClick: () -> Unit,
    onLegalClick: (LegalDocumentType) -> Unit,
    onSaveNewsletterDraft: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var heroQuery by remember { mutableStateOf("") }
    var newsletterEmail by remember { mutableStateOf("") }
    var newsletterError by remember { mutableStateOf<String?>(null) }
    var newsletterSaved by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Active announcements
            if (uiState.activeAnnouncements.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 1100.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.activeAnnouncements.forEach { ann ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Campaign,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            ann.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_galaxy),
                        contentDescription = "AI Galaxy cosmic constellation hero artwork",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        DeepSpaceNavy.copy(alpha = 0.80f),
                                        DeepSpaceNavy.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isWide) 32.dp else 20.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GalaxyViolet.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.allTools.size} Verified AI Tools • 6 Categories",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Discover the Universe of AI",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Discover the Universe of Artificial Intelligence. Compare verified pricing, capabilities, and official links across leading chatbots, image studios, video, audio, coding, and productivity tools.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFCBD5E1)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        GalaxySearchField(
                            query = heroQuery,
                            onQueryChange = { heroQuery = it },
                            onSearchAction = { onSearchSubmit(heroQuery) }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (heroQuery.isNotBlank()) onSearchSubmit(heroQuery) else onExploreClick()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hero_explore_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GalaxyViolet,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Explore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Explore AI Tools")
                            }

                            AiCategory.entries.take(4).forEach { category ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onCategoryClick(category) },
                                    label = { Text(category.displayName, color = Color.White) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = category.icon,
                                            contentDescription = null,
                                            tint = category.accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Featured Tools
            item {
                SectionHeader(
                    title = "Featured Tools",
                    subtitle = "Standout platforms across core AI workflows",
                    actionLabel = "See All",
                    onAction = onExploreClick
                )
            }
            item {
                HorizontalToolShelf(
                    tools = uiState.featuredTools,
                    uiState = uiState,
                    onToggleFavorite = onToggleFavorite,
                    onToggleCompare = onToggleCompare,
                    onViewDetails = onToolDetailsClick,
                    onVisitWebsite = { openExternalUrl(context, it.officialUrl) }
                )
            }

            // Categories Grid
            item {
                SectionHeader(
                    title = "Browse Categories",
                    subtitle = "Jump directly into your domain",
                    actionLabel = "Explore",
                    onAction = onExploreClick
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val columns = if (isWide) 3 else 2
                    val rows = AiCategory.entries.chunked(columns)
                    rows.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCats.forEach { category ->
                                val count = uiState.allTools.count { it.category == category }
                                GlassCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_category_${category.id}"),
                                    accentBorder = category.accentColor.copy(alpha = 0.4f),
                                    contentPadding = PaddingValues(14.dp),
                                    onClick = { onCategoryClick(category) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = category.icon,
                                            contentDescription = null,
                                            tint = category.accentColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = category.accentColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "$count tools",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = category.accentColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = category.displayName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = category.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                            if (rowCats.size < columns) {
                                repeat(columns - rowCats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Trending & Recently Added
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Trending Now",
                    subtitle = "High-momentum AI tools explored by builders",
                    actionLabel = "Compare",
                    onAction = onExploreClick
                )
            }
            item {
                HorizontalToolShelf(
                    tools = uiState.trendingTools,
                    uiState = uiState,
                    onToggleFavorite = onToggleFavorite,
                    onToggleCompare = onToggleCompare,
                    onViewDetails = onToolDetailsClick,
                    onVisitWebsite = { openExternalUrl(context, it.officialUrl) }
                )
            }

            if (uiState.recentTools.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "Recently Added",
                        subtitle = "Newly indexed platforms in AI Galaxy",
                        actionLabel = "View Directory",
                        onAction = onExploreClick
                    )
                }
                item {
                    HorizontalToolShelf(
                        tools = uiState.recentTools,
                        uiState = uiState,
                        onToggleFavorite = onToggleFavorite,
                        onToggleCompare = onToggleCompare,
                        onViewDetails = onToolDetailsClick,
                        onVisitWebsite = { openExternalUrl(context, it.officialUrl) }
                    )
                }
            }

            // Why Choose AI Galaxy
            item {
                SectionHeader(
                    title = "Why Choose AI Galaxy",
                    subtitle = "Built for clarity, transparency, and zero-noise discovery"
                )
                Column(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WhyChooseCard(
                        icon = Icons.Rounded.Shield,
                        title = "Verified Links & Honest Pricing",
                        body = "Direct official URLs and transparent Free, Freemium, and Paid labels without fabricated claims."
                    )
                    WhyChooseCard(
                        icon = Icons.Rounded.CompareArrows,
                        title = "Side-by-Side Comparison",
                        body = "Evaluate up to 3 AI tools across features, platforms, and free-tier availability before subscribing."
                    )
                    WhyChooseCard(
                        icon = Icons.Rounded.Speed,
                        title = "Instant Local-First Speed",
                        body = "Search, filter, bookmark favorites, and organize personal collections offline with zero friction."
                    )
                }
            }

            // Membership Preview
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    GlassCard(
                        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Galaxy Pro Membership", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "Suggested launch tier: Rs. 499/month • Annual 20% off",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Free users get full directory access, search, official links, and basic favorites. Galaxy Pro adds unlimited collections, advanced comparison exports, and exclusive workflow guides (does not include third-party AI tool subscriptions).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onPricingClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_view_pricing_button")
                        ) {
                            Text("Explore Membership Plans")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Newsletter Section
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MailOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("AI Galaxy Weekly Dispatch", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Stay updated on newly verified tools and pricing changes. Emails are queued locally in Room until Supabase newsletter sync is connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newsletterEmail,
                            onValueChange = {
                                newsletterEmail = it
                                newsletterError = null
                                newsletterSaved = false
                            },
                            label = { Text("Email address") },
                            placeholder = { Text("you@domain.com") },
                            singleLine = true,
                            isError = newsletterError != null,
                            supportingText = newsletterError?.let { err -> { Text(err) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("newsletter_email_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val trimmed = newsletterEmail.trim()
                                    if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                                        newsletterError = "Please enter a valid email address."
                                    } else {
                                        onSaveNewsletterDraft(trimmed)
                                        newsletterEmail = ""
                                        newsletterSaved = true
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("newsletter_submit_button")
                            ) {
                                Text("Save Interest")
                            }
                            if (newsletterSaved || uiState.newsletterEmails.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldFree,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${uiState.newsletterEmails.size} local draft(s) saved",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldFree
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Independence & Footer Links
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .widthIn(max = 1100.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IndependenceBanner()
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Text(
                            text = "AI GALAXY • Discover the Universe of Artificial Intelligence",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(onClick = { onLegalClick(LegalDocumentType.ABOUT) }) { Text("About") }
                            TextButton(onClick = onContactClick) { Text("Contact") }
                            TextButton(onClick = { onLegalClick(LegalDocumentType.PRIVACY) }) { Text("Privacy") }
                            TextButton(onClick = { onLegalClick(LegalDocumentType.TERMS) }) { Text("Terms") }
                            TextButton(onClick = { onLegalClick(LegalDocumentType.REFUND) }) { Text("Refund Policy") }
                            TextButton(onClick = { onLegalClick(LegalDocumentType.DISCLAIMER) }) { Text("Disclaimer") }
                            TextButton(onClick = onAdminClick) { Text("Admin & Schema") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .widthIn(max = 1100.dp)
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun HorizontalToolShelf(
    tools: List<AiTool>,
    uiState: AiGalaxyUiState,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    onVisitWebsite: (AiTool) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .widthIn(max = 1100.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tools, key = { it.id }) { tool ->
            AiToolCard(
                tool = tool,
                isFavorite = tool.id in uiState.favoriteIds,
                isCompared = tool.id in uiState.compareToolIds,
                onToggleFavorite = { onToggleFavorite(tool.id) },
                onToggleCompare = { onToggleCompare(tool.id) },
                onViewDetails = { onViewDetails(tool.id) },
                onVisitWebsite = { onVisitWebsite(tool) },
                modifier = Modifier.width(305.dp)
            )
        }
    }
}

@Composable
private fun WhyChooseCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    GlassCard(contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
