package com.example.ui.screens

import android.util.Patterns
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.model.LegalDocumentType
import com.example.domain.model.ThemeMode
import com.example.ui.components.AiToolCard
import com.example.ui.components.EmptyResultsCard
import com.example.ui.components.GlassCard
import com.example.ui.components.openExternalUrl
import com.example.ui.state.AiGalaxyUiState

private enum class AuthFormMode(val label: String) {
    LOGIN("Login"),
    SIGN_UP("Sign Up"),
    FORGOT("Forgot Password")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HubScreen(
    uiState: AiGalaxyUiState,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    onCreateCollection: (String, String) -> Unit,
    onDeleteCollection: (Long) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onAdminClick: () -> Unit,
    onContactClick: () -> Unit,
    onLegalClick: (LegalDocumentType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Saved & Collections", "Account & Auth", "Settings & Info")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 1000.dp)
                .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1) },
                        modifier = Modifier.testTag("hub_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> SavedAndCollectionsTab(
                    uiState = uiState,
                    onToggleFavorite = onToggleFavorite,
                    onToggleCompare = onToggleCompare,
                    onViewDetails = onViewDetails,
                    onVisitWebsite = { openExternalUrl(context, it) },
                    onCreateCollection = onCreateCollection,
                    onDeleteCollection = onDeleteCollection
                )
                1 -> AccountAuthReadinessTab()
                2 -> SettingsAndLegalTab(
                    themeMode = uiState.themeMode,
                    onThemeChange = onThemeChange,
                    onAdminClick = onAdminClick,
                    onContactClick = onContactClick,
                    onLegalClick = onLegalClick
                )
            }
        }
    }
}

@Composable
private fun SavedAndCollectionsTab(
    uiState: AiGalaxyUiState,
    onToggleFavorite: (String) -> Unit,
    onToggleCompare: (String) -> Unit,
    onViewDetails: (String) -> Unit,
    onVisitWebsite: (String) -> Unit,
    onCreateCollection: (String, String) -> Unit,
    onDeleteCollection: (Long) -> Unit
) {
    var collectionName by remember { mutableStateOf("") }
    var collectionDesc by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Text("Custom Collections (Local Room Storage)", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = collectionName,
                    onValueChange = { collectionName = it },
                    label = { Text("Collection Name (e.g., Content Studio)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = collectionDesc,
                    onValueChange = { collectionDesc = it },
                    label = { Text("Short description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (collectionName.isNotBlank()) {
                            onCreateCollection(collectionName, collectionDesc)
                            collectionName = ""
                            collectionDesc = ""
                        }
                    },
                    enabled = collectionName.isNotBlank(),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Create Collection")
                }
            }
        }

        if (uiState.collections.isNotEmpty()) {
            item {
                Text("Your Collections (${uiState.collections.size})", style = MaterialTheme.typography.headlineMedium)
            }
            items(uiState.collections, key = { it.id }) { collection ->
                val toolNames = collection.toolIds.mapNotNull { id ->
                    uiState.allTools.firstOrNull { it.id == id }?.name
                }
                GlassCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(collection.name, style = MaterialTheme.typography.titleMedium)
                                if (collection.description.isNotBlank()) {
                                    Text(
                                        collection.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteCollection(collection.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete collection")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (toolNames.isEmpty()) "No tools added yet. Open any tool detail page to add it here." else "Tools: ${toolNames.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Favorite Tools (${uiState.favoriteTools.size})", style = MaterialTheme.typography.headlineMedium)
            }
        }

        if (uiState.favoriteTools.isEmpty()) {
            item {
                EmptyResultsCard(
                    title = "No Favorites Saved Yet",
                    subtitle = "Tap the bookmark icon on any AI tool card to save it locally for quick access."
                )
            }
        } else {
            items(uiState.favoriteTools, key = { it.id }) { tool ->
                AiToolCard(
                    tool = tool,
                    isFavorite = true,
                    isCompared = tool.id in uiState.compareToolIds,
                    onToggleFavorite = { onToggleFavorite(tool.id) },
                    onToggleCompare = { onToggleCompare(tool.id) },
                    onViewDetails = { onViewDetails(tool.id) },
                    onVisitWebsite = { onVisitWebsite(tool.officialUrl) }
                )
            }
        }
    }
}

@Composable
private fun AccountAuthReadinessTab() {
    var mode by remember { mutableStateOf(AuthFormMode.LOGIN) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Session: Local Guest Mode", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Supabase Auth status: Not connected (Requires SUPABASE_URL & SUPABASE_ANON_KEY)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Your favorites, collections, and theme settings persist locally on this device. Cloud sign-in, password reset, and multi-device sync remain disabled until Supabase Auth credentials are configured—no fake authentication is performed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            GlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuthFormMode.entries.forEach { entry ->
                        FilterChip(
                            selected = mode == entry,
                            onClick = {
                                mode = entry
                                feedback = null
                            },
                            label = { Text(entry.label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (mode == AuthFormMode.SIGN_UP) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        feedback = null
                    },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (mode != AuthFormMode.FORGOT) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            feedback = null
                        },
                        label = { Text("Password (min 8 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                        feedback = when {
                            mode == AuthFormMode.SIGN_UP && fullName.isBlank() -> "Please enter your full name."
                            !validEmail -> "Please enter a valid email address."
                            mode != AuthFormMode.FORGOT && password.length < 8 -> "Password must be at least 8 characters."
                            else -> "Input validated. Live ${mode.label} is disabled until Supabase Auth credentials are configured in your environment."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${mode.label} (Requires Supabase Config)")
                }
                feedback?.let { msg ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsAndLegalTab(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onAdminClick: () -> Unit,
    onContactClick: () -> Unit,
    onLegalClick: (LegalDocumentType) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Text("Appearance", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("theme_chip_${mode.name}")
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                onClick = onAdminClick
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Admin Console & SQL Schema", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Manage local catalog tools, announcements, and inspect Supabase schema",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Text("Company, Support & Legal", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onContactClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Contact AI Galaxy")
                }
                Spacer(Modifier.height(8.dp))
                LegalDocumentType.entries.forEach { doc ->
                    TextButton(
                        onClick = { onLegalClick(doc) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(doc.title)
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
