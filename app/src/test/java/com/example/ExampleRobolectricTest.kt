package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogSeed
import com.example.domain.model.AiCategory
import com.example.domain.model.PricingModel
import com.example.domain.model.SortOption
import com.example.ui.state.AiGalaxyViewModel
import com.example.ui.state.FilterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context matches AI Galaxy`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AI Galaxy", appName)
    }

    @Test
    fun `seed catalog contains all 20 required tools and 6 categories`() {
        val tools = CatalogSeed.initialTools
        assertEquals(20, tools.size)
        val categoriesPresent = tools.map { it.category }.toSet()
        assertEquals(AiCategory.entries.toSet(), categoriesPresent)
        assertTrue(tools.all { it.officialUrl.startsWith("https://") })
    }

    @Test
    fun `combined search category pricing and alphabetical filters work accurately`() {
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

        val emptyResult = AiGalaxyViewModel.filterAndSortTools(
            tools = tools,
            filters = FilterState(query = "nonexistent-tool-xyz")
        )
        assertTrue(emptyResult.isEmpty())
    }
}
