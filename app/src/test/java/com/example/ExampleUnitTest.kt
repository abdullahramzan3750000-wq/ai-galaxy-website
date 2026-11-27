package com.example

import com.example.data.CatalogSeed
import com.example.data.SupabaseSchemaBlueprint
import com.example.domain.model.AiCategory
import com.example.domain.model.PricingModel
import com.example.domain.model.SortOption
import com.example.ui.state.AiGalaxyViewModel
import com.example.ui.state.FilterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `seed catalog contains all 20 required tools across 6 categories`() {
        val tools = CatalogSeed.initialTools
        assertEquals(20, tools.size)
        assertEquals(AiCategory.entries.toSet(), tools.map { it.category }.toSet())
        assertTrue(tools.all { it.officialUrl.startsWith("https://") })
        assertTrue(tools.none { it.isSponsored })
    }

    @Test
    fun `search and combined filters return accurate results`() {
        val tools = CatalogSeed.initialTools

        val freeChatbots = AiGalaxyViewModel.filterAndSortTools(
            tools = tools,
            filters = FilterState(
                selectedCategory = AiCategory.CHATBOTS,
                selectedPricing = PricingModel.FREE
            )
        )
        assertEquals(listOf("DeepSeek"), freeChatbots.map { it.name })

        val sortedImageTools = AiGalaxyViewModel.filterAndSortTools(
            tools = tools,
            filters = FilterState(
                selectedCategory = AiCategory.IMAGE_AI,
                sortOption = SortOption.NAME_ASC
            )
        )
        assertEquals(
            listOf("Adobe Firefly", "Canva AI", "Ideogram", "Leonardo AI", "Midjourney"),
            sortedImageTools.map { it.name }
        )

        val queryMatch = AiGalaxyViewModel.filterAndSortTools(
            tools = tools,
            filters = FilterState(query = "voice")
        )
        assertTrue(queryMatch.any { it.id == "elevenlabs" })

        val emptyResult = AiGalaxyViewModel.filterAndSortTools(
            tools = tools,
            filters = FilterState(query = "nonexistent-tool-xyz")
        )
        assertTrue(emptyResult.isEmpty())
    }

    @Test
    fun `supabase schema blueprint defines all 10 required tables`() {
        val sql = SupabaseSchemaBlueprint.sqlSchema
        val expectedTables = listOf(
            "auth.users",
            "public.profiles",
            "public.categories",
            "public.ai_tools",
            "public.favorites",
            "public.collections",
            "public.subscriptions",
            "public.payments",
            "public.newsletter_subscribers",
            "public.blog_posts"
        )
        expectedTables.forEach { table ->
            assertTrue("Missing table $table", sql.contains(table))
        }
    }
}
