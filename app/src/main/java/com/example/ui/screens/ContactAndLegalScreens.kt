package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.domain.model.LegalDocumentType
import com.example.ui.components.GlassCard

@Composable
fun ContactScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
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
                    Text("Contact AI Galaxy", style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                GlassCard {
                    Text("Send a Tool Suggestion or Inquiry", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "To avoid faking server delivery, submitting opens your device's email app with your validated message pre-filled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorText = null },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorText = null },
                        label = { Text("Your Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it; errorText = null },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it; errorText = null },
                        label = { Text("Message") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorText?.let { err ->
                        Spacer(Modifier.height(8.dp))
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val trimmedEmail = email.trim()
                            when {
                                name.isBlank() -> errorText = "Please enter your name."
                                !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> errorText = "Please enter a valid email address."
                                subject.isBlank() -> errorText = "Please enter a subject."
                                message.trim().length < 10 -> errorText = "Please enter at least 10 characters in your message."
                                else -> {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:hello@aigalaxy.example")
                                        putExtra(Intent.EXTRA_SUBJECT, "[AI Galaxy] ${subject.trim()}")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "From: ${name.trim()} ($trimmedEmail)\n\n${message.trim()}"
                                        )
                                    }
                                    runCatching { context.startActivity(intent) }.onFailure {
                                        Toast.makeText(context, "No email app found on this device.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Compose in Email App")
                    }
                }
            }
        }
    }
}

@Composable
fun LegalDocumentScreen(
    documentType: LegalDocumentType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = remember(documentType) { getDocumentSections(documentType) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(documentType.title, style = MaterialTheme.typography.headlineMedium)
                }
            }

            sections.forEach { (heading, body) ->
                item {
                    GlassCard {
                        Text(heading, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun getDocumentSections(type: LegalDocumentType): List<Pair<String, String>> = when (type) {
    LegalDocumentType.ABOUT -> listOf(
        "Mission" to "AI Galaxy ('Discover the Universe of Artificial Intelligence') is an independent AI tools discovery directory designed to help creators, students, developers, and teams find, filter, and compare leading AI software without marketing clutter.",
        "Transparency" to "We list verified official websites and honest Free, Freemium, and Paid pricing labels. We never fabricate features, logos, or third-party partnerships."
    )
    LegalDocumentType.PRIVACY -> listOf(
        "Draft Notice" to "This is an editable draft Privacy Policy prepared for pre-launch review before connecting production cloud backends.",
        "Local Storage" to "Favorites, custom collections, and theme settings are stored locally on your device using Android Room and DataStore Preferences.",
        "Future Cloud Sync" to "When Supabase Auth and newsletter sync are enabled, account emails and saved collections will be governed by user-scoped Row Level Security policies."
    )
    LegalDocumentType.TERMS -> listOf(
        "Draft Notice" to "This is an editable draft Terms of Service document. Review with legal counsel prior to commercial launch.",
        "Directory Usage" to "AI Galaxy provides informational summaries and external links to third-party AI platforms. Use of third-party AI tools is subject to each provider's own terms."
    )
    LegalDocumentType.REFUND -> listOf(
        "Draft Notice" to "This is an editable draft Refund & Cancellation Policy for future Galaxy Pro subscriptions.",
        "Cancellation & Refunds" to "Once Safepay billing is activated, monthly and annual Galaxy Pro memberships can be canceled before renewal. Galaxy Pro covers AI Galaxy platform tools only and never includes third-party AI subscriptions."
    )
    LegalDocumentType.DISCLAIMER -> listOf(
        "Independent Directory" to "AI Galaxy is an independent platform and is NOT affiliated with, sponsored by, or endorsed by OpenAI, Google, Anthropic, Microsoft, Midjourney, Adobe, Runway, ElevenLabs, GitHub, Cursor, Notion, Grammarly, or any other listed company.",
        "Pricing Accuracy" to "AI provider pricing tiers and free allowances change frequently. Always verify current plans and terms directly on the official provider website before purchasing.",
        "Sponsorship Disclosure" to "Any future sponsored placements or affiliate links will be clearly labeled as Sponsored."
    )
}
