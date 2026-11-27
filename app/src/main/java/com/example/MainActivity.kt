package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.LegalDocumentType
import com.example.domain.model.ThemeMode
import com.example.ui.components.GalaxyLogoMark
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.screens.ToolDetailScreen
import com.example.ui.state.AiGalaxyViewModel
import com.example.ui.theme.AiGalaxyTheme
import kotlinx.coroutines.launch

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val topLevelItems = listOf(
    TopLevelNavItem(Routes.HOME, "Home", Icons.Rounded.Home, "nav_home"),
    TopLevelNavItem(Routes.EXPLORE, "Explore", Icons.Rounded.Explore, "nav_explore"),
    TopLevelNavItem(Routes.COMPARE, "Compare", Icons.Rounded.CompareArrows, "nav_compare"),
    TopLevelNavItem(Routes.PRICING, "Pricing", Icons.Rounded.WorkspacePremium, "nav_pricing"),
    TopLevelNavItem(Routes.HUB, "Account", Icons.Rounded.Person, "nav_hub")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AiGalaxyViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val useDarkTheme = when (uiState.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            AiGalaxyTheme(darkTheme = useDarkTheme) {
                AiGalaxyAppShell(
                    viewModel = viewModel,
                    isDarkTheme = useDarkTheme
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiGalaxyAppShell(
    viewModel: AiGalaxyViewModel,
    isDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val handleToggleCompare: (String) -> Unit = { toolId ->
        val updated = viewModel.toggleCompareTool(toolId)
        if (!updated) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Compare matrix supports up to 3 tools. Remove one in Compare first.")
            }
        }
    }

    val isTopLevelRoute = topLevelItems.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isTopLevelRoute) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GalaxyLogoMark(size = 30.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "AI GALAXY",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        },
                        actions = {
                            if (currentRoute != Routes.EXPLORE) {
                                FilledTonalButton(
                                    onClick = { navigateTopLevel(Routes.EXPLORE) },
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .testTag("topbar_explore_button")
                                ) {
                                    Text("Explore AI")
                                }
                            }
                            IconButton(
                                onClick = {
                                    viewModel.setThemeMode(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                        )
                    )
                }
            },
            bottomBar = {
                if (!useRail && isTopLevelRoute) {
                    NavigationBar {
                        topLevelItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    if (item.route == Routes.COMPARE && uiState.compareToolIds.isNotEmpty()) {
                                        BadgedBox(badge = { Badge { Text("${uiState.compareToolIds.size}") } }) {
                                            Icon(item.icon, contentDescription = item.label)
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            val ambientBrush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ambientBrush)
                    .padding(innerPadding)
            ) {
                if (useRail && isTopLevelRoute) {
                    NavigationRail {
                        topLevelItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    if (item.route == Routes.COMPARE && uiState.compareToolIds.isNotEmpty()) {
                                        BadgedBox(badge = { Badge { Text("${uiState.compareToolIds.size}") } }) {
                                            Icon(item.icon, contentDescription = item.label, modifier = Modifier.size(22.dp))
                                        }
                                    } else {
                                        Icon(item.icon, contentDescription = item.label, modifier = Modifier.size(22.dp))
                                    }
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onSearchSubmit = { query ->
                                    viewModel.updateSearchQuery(query)
                                    navigateTopLevel(Routes.EXPLORE)
                                },
                                onExploreClick = { navigateTopLevel(Routes.EXPLORE) },
                                onCategoryClick = { category ->
                                    viewModel.selectCategory(category)
                                    navigateTopLevel(Routes.EXPLORE)
                                },
                                onToolDetailsClick = { toolId ->
                                    navController.navigate(Routes.toolDetail(toolId))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = handleToggleCompare,
                                onPricingClick = { navigateTopLevel(Routes.PRICING) },
                                onContactClick = { navController.navigate(Routes.CONTACT) },
                                onAdminClick = { navController.navigate(Routes.ADMIN) },
                                onLegalClick = { doc -> navController.navigate(Routes.legal(doc)) },
                                onSaveNewsletterDraft = viewModel::saveNewsletterDraft
                            )
                        }

                        composable(Routes.EXPLORE) {
                            ExploreScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onPricingSelect = viewModel::selectPricing,
                                onSortSelect = viewModel::selectSort,
                                onClearFilters = viewModel::clearFilters,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = handleToggleCompare,
                                onViewDetails = { toolId ->
                                    navController.navigate(Routes.toolDetail(toolId))
                                }
                            )
                        }

                        composable(Routes.COMPARE) {
                            CompareScreen(
                                uiState = uiState,
                                onSetCompareSlot = viewModel::setCompareSlot,
                                onClearCompare = viewModel::clearCompare,
                                onViewDetails = { toolId ->
                                    navController.navigate(Routes.toolDetail(toolId))
                                }
                            )
                        }

                        composable(Routes.PRICING) {
                            PricingScreen(
                                isAnnualBilling = uiState.isAnnualBilling,
                                onBillingChange = viewModel::setAnnualBilling
                            )
                        }

                        composable(Routes.HUB) {
                            HubScreen(
                                uiState = uiState,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = handleToggleCompare,
                                onViewDetails = { toolId ->
                                    navController.navigate(Routes.toolDetail(toolId))
                                },
                                onCreateCollection = viewModel::createCollection,
                                onDeleteCollection = viewModel::deleteCollection,
                                onThemeChange = viewModel::setThemeMode,
                                onAdminClick = { navController.navigate(Routes.ADMIN) },
                                onContactClick = { navController.navigate(Routes.CONTACT) },
                                onLegalClick = { doc -> navController.navigate(Routes.legal(doc)) }
                            )
                        }

                        composable(
                            route = Routes.TOOL_DETAIL,
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                        ) { entry ->
                            val toolId = entry.arguments?.getString("toolId").orEmpty()
                            ToolDetailScreen(
                                toolId = toolId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleCompare = handleToggleCompare,
                                onToggleToolInCollection = viewModel::toggleToolInCollection,
                                onCreateCollection = viewModel::createCollection,
                                onOpenTool = { nextId ->
                                    navController.navigate(Routes.toolDetail(nextId))
                                }
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onSaveTool = viewModel::saveTool,
                                onDeleteTool = viewModel::deleteTool,
                                onRestoreCatalog = viewModel::restoreDefaultCatalog,
                                onAddAnnouncement = viewModel::addAnnouncement,
                                onToggleAnnouncement = viewModel::toggleAnnouncement,
                                onDeleteAnnouncement = viewModel::deleteAnnouncement
                            )
                        }

                        composable(Routes.CONTACT) {
                            ContactScreen(onBack = { navController.popBackStack() })
                        }

                        composable(
                            route = Routes.LEGAL,
                            arguments = listOf(navArgument("docType") { type = NavType.StringType })
                        ) { entry ->
                            val raw = entry.arguments?.getString("docType").orEmpty()
                            val docType = LegalDocumentType.entries.firstOrNull { it.name == raw }
                                ?: LegalDocumentType.ABOUT
                            LegalDocumentScreen(
                                documentType = docType,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
