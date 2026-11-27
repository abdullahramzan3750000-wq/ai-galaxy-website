package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.GalaxyViolet

@Composable
fun PricingScreen(
    isAnnualBilling: Boolean,
    onBillingChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val proPriceText = if (isAnnualBilling) "Rs. 4,790 / year" else "Rs. 499 / month"
    val proSubText = if (isAnnualBilling) "Equivalent to Rs. 399/month (20% annual discount)" else "Billed monthly • Suggested launch rate"

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_galaxy_pro_banner),
                        contentDescription = "Galaxy Pro futuristic prism artwork",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(DeepSpaceNavy.copy(alpha = 0.72f), DeepSpaceNavy.copy(alpha = 0.92f))
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI Galaxy Membership",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Start free forever with our full verified AI directory, or upgrade to Galaxy Pro for power-user curation, deep comparisons, and curated educational guides.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = !isAnnualBilling,
                                onClick = { onBillingChange(false) },
                                label = { Text("Monthly") },
                                modifier = Modifier.testTag("billing_monthly_chip")
                            )
                            FilterChip(
                                selected = isAnnualBilling,
                                onClick = { onBillingChange(true) },
                                label = { Text("Annual (Save 20%)") },
                                modifier = Modifier.testTag("billing_annual_chip")
                            )
                        }
                    }
                }
            }

            // Free Tier Card
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Free Explorer", style = MaterialTheme.typography.headlineMedium)
                            Text("Always Rs. 0 • No credit card required", style = MaterialTheme.typography.bodySmall, color = EmeraldFree)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldFree.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Active Locally",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldFree,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val freeFeatures = listOf(
                        "Full AI Galaxy directory (20+ verified tools & 6 categories)",
                        "Instant search, category, pricing, and alphabetical filters",
                        "Detailed tool pages & direct official website links",
                        "Basic favorites & side-by-side comparison"
                    )
                    freeFeatures.forEach { FeatureRow(it) }
                }
            }

            // Galaxy Pro Card
            item {
                GlassCard(accentBorder = GalaxyViolet.copy(alpha = 0.75f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Galaxy Pro", style = MaterialTheme.typography.headlineMedium)
                            Text(proPriceText, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.secondary)
                            Text(proSubText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Suggested Tier",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    val proFeatures = listOf(
                        "Unlimited favorites & custom AI stack collections",
                        "Advanced multi-tool comparisons & saved comparison presets",
                        "Exclusive step-by-step AI workflow tutorials & prompt guides",
                        "Curated stack recommendations tailored to your domain",
                        "Personalized dashboard & priority educational updates"
                    )
                    proFeatures.forEach { FeatureRow(it) }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Important: Galaxy Pro unlocks AI Galaxy platform features and learning resources only. It does NOT include paid subscriptions to third-party tools like ChatGPT Plus, Midjourney, or Cursor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("galaxy_pro_checkout_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Upgrade Disabled (Safepay Merchant Setup Pending)")
                    }
                }
            }

            // Safepay Integration Architecture Card
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Safepay Payment Readiness", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Checkout, webhook verification, subscription status, renewals, cancellations, and payment history are modeled in the Supabase schema (`subscriptions` & `payments` tables). Live billing remains disabled until Safepay merchant onboarding, `SAFEPAY_SECRET_KEY`, and server-side webhook verification are deployed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Comparison Table
            item {
                GlassCard {
                    Text("Plan Comparison", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    ComparisonTableRow("AI Tools Directory & Search", "Included", "Included", isHeader = false)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ComparisonTableRow("Official Links & Pricing Notes", "Included", "Included")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ComparisonTableRow("Favorites & Collections", "Basic", "Unlimited")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ComparisonTableRow("Exclusive Tutorials & Guides", "Preview", "Full Access")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ComparisonTableRow("3rd-Party AI Subscriptions", "Not Included", "Not Included")
                }
            }

            // FAQs
            item {
                GlassCard {
                    Text("Frequently Asked Questions", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(10.dp))
                    FaqItem(
                        question = "Does Galaxy Pro give me free access to ChatGPT Plus or Midjourney?",
                        answer = "No. AI Galaxy is an independent discovery and education platform. Third-party AI subscriptions must be purchased directly on each provider's official website."
                    )
                    FaqItem(
                        question = "Why is the Upgrade button currently disabled?",
                        answer = "Per our strict security policy, payments are never faked client-side. Checkout will be enabled only after Safepay merchant verification and server-side webhook validation are live."
                    )
                    FaqItem(
                        question = "Can I cancel anytime once live billing launches?",
                        answer = "Yes. Monthly and annual Galaxy Pro memberships will support self-serve cancellation at period end via your Account dashboard and Safepay billing hooks."
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ComparisonTableRow(
    feature: String,
    freeValue: String,
    proValue: String,
    isHeader: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1.4f)
        )
        Text(
            text = freeValue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = proValue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.8f)
        )
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
