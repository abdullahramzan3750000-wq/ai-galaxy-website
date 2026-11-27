package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.example.data.SupabaseSchemaBlueprint
import com.example.domain.model.AiCategory
import com.example.domain.model.AiTool
import com.example.domain.model.PricingModel
import com.example.ui.components.GlassCard
import com.example.ui.state.AiGalaxyUiState

@Composable
fun AdminScreen(
    uiState: AiGalaxyUiState,
    onBack: () -> Unit,
    onSaveTool: (AiTool) -> Unit,
    onDeleteTool: (String) -> Unit,
    onRestoreCatalog: () -> Unit,
    onAddAnnouncement: (String, String) -> Unit,
    onToggleAnnouncement: (Long, Boolean) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingTool by remember { mutableStateOf<AiTool?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var annTitle by remember { mutableStateOf("") }
    var annMessage by remember { mutableStateOf("") }
    var showSqlSchema by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1000.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Admin & Architecture Console", style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(10.dp))
                        Text("Local Preview Mode • Server Auth Required in Production", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Edits here persist in your local Room database for testing. When deployed with Supabase, admin writes require server-side role verification (`profiles.role = 'admin'`).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("Tools", "${uiState.allTools.size}", Modifier.weight(1f))
                    StatCard("Featured", "${uiState.featuredTools.size}", Modifier.weight(1f))
                    StatCard("Favorites", "${uiState.favoriteIds.size}", Modifier.weight(1f))
                    StatCard("Draft Subs", "${uiState.newsletterEmails.size}", Modifier.weight(1f))
                }
            }

            // Sponsorship & Affiliate Readiness
            item {
                GlassCard {
                    Text("Sponsorship & Affiliate Slots", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Status: No active sponsorships or fake ads. Each tool supports optional `affiliateUrl` and `isSponsored` fields, which automatically display a clear \"Sponsored\" badge when enabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Announcements Manager
            item {
                GlassCard {
                    Text("Announcements Banner Manager", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = annTitle,
                        onValueChange = { annTitle = it },
                        label = { Text("Announcement title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = annMessage,
                        onValueChange = { annMessage = it },
                        label = { Text("Announcement message") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (annTitle.isNotBlank() && annMessage.isNotBlank()) {
                                onAddAnnouncement(annTitle, annMessage)
                                annTitle = ""
                                annMessage = ""
                            }
                        },
                        enabled = annTitle.isNotBlank() && annMessage.isNotBlank()
                    ) {
                        Text("Publish Local Announcement")
                    }

                    if (uiState.announcements.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        uiState.announcements.forEach { ann ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ann.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = ann.isActive,
                                        onCheckedChange = { onToggleAnnouncement(ann.id, it) }
                                    )
                                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete announcement")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Supabase SQL Schema & Env Blueprint
            item {
                GlassCard {
                    Text("Supabase Schema & Zero-Budget Deployment", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Includes 10 PostgreSQL tables (`users`, `profiles`, `ai_tools`, `categories`, `favorites`, `collections`, `subscriptions`, `payments`, `newsletter_subscribers`, `blog_posts`) with RLS policies.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showSqlSchema = !showSqlSchema }) {
                            Text(if (showSqlSchema) "Hide SQL" else "View SQL Schema")
                        }
                        Button(
                            onClick = {
                                copyToClipboard(context, "AI Galaxy Supabase SQL", SupabaseSchemaBlueprint.sqlSchema)
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy SQL")
                        }
                    }
                    if (showSqlSchema) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = SupabaseSchemaBlueprint.sqlSchema,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Catalog CRUD Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Catalog Tools (${uiState.allTools.size})", style = MaterialTheme.typography.headlineMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onRestoreCatalog) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset")
                        }
                        Button(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("admin_add_tool_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add Tool")
                        }
                    }
                }
            }

            items(uiState.allTools, key = { it.id }) { tool ->
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tool.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${tool.category.displayName} • ${tool.pricingModel.label} • ${if (tool.isFeatured) "Featured" else "Standard"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(onClick = { editingTool = tool }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${tool.name}")
                            }
                            IconButton(onClick = { onDeleteTool(tool.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete ${tool.name}")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingTool != null) {
        ToolEditorDialog(
            initial = editingTool,
            onSave = { saved ->
                onSaveTool(saved)
                showCreateDialog = false
                editingTool = null
            },
            onDismiss = {
                showCreateDialog = false
                editingTool = null
            }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToolEditorDialog(
    initial: AiTool?,
    onSave: (AiTool) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var developer by remember { mutableStateOf(initial?.developer ?: "") }
    var tagline by remember { mutableStateOf(initial?.tagline ?: "") }
    var url by remember { mutableStateOf(initial?.officialUrl ?: "https://") }
    var pricingSummary by remember { mutableStateOf(initial?.verifiedPricingSummary ?: "Verify current pricing on official site.") }
    var category by remember { mutableStateOf(initial?.category ?: AiCategory.CHATBOTS) }
    var pricingModel by remember { mutableStateOf(initial?.pricingModel ?: PricingModel.FREEMIUM) }
    var isFeatured by remember { mutableStateOf(initial?.isFeatured ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add AI Tool" else "Edit ${initial.name}") },
        text = {
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tool Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = developer, onValueChange = { developer = it }, label = { Text("Developer / Company") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Short Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Official HTTPS URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pricingSummary, onValueChange = { pricingSummary = it }, label = { Text("Verified Pricing Summary") }, modifier = Modifier.fillMaxWidth())

                    Spacer(Modifier.height(8.dp))
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AiCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.displayName) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text("Pricing Model", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PricingModel.entries.forEach { pm ->
                            FilterChip(
                                selected = pricingModel == pm,
                                onClick = { pricingModel = pm },
                                label = { Text(pm.label) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                        Text("Featured Listing", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.isNotBlank()) {
                        val slug = initial?.id ?: cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                        val initials = cleanName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "AI" }
                        onSave(
                            AiTool(
                                id = slug.ifBlank { "tool-${System.currentTimeMillis()}" },
                                name = cleanName,
                                developer = developer.trim().ifBlank { "Independent" },
                                tagline = tagline.trim().ifBlank { "AI tool listed in AI Galaxy." },
                                description = initial?.description ?: tagline.trim().ifBlank { "AI tool entry managed via local catalog." },
                                category = category,
                                pricingModel = pricingModel,
                                verifiedPricingSummary = pricingSummary.trim(),
                                hasFreeTier = pricingModel != PricingModel.PAID,
                                officialUrl = url.trim().let { if (it.startsWith("http")) it else "https://$it" },
                                isFeatured = isFeatured,
                                isTrending = initial?.isTrending ?: false,
                                isRecentlyAdded = true,
                                isCustomEntry = true,
                                features = initial?.features ?: listOf("Listed in AI Galaxy local catalog"),
                                useCases = initial?.useCases ?: listOf(category.displayName),
                                platforms = initial?.platforms ?: listOf("Web"),
                                badgeInitials = initial?.badgeInitials ?: initials,
                                accentHex = initial?.accentHex ?: 0xFF8B5CF6
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied to clipboard", Toast.LENGTH_SHORT).show()
}
