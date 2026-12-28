package com.example.ui.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.data.localization.stringsFor
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.ui.screens.AboutHelpScreen
import com.example.ui.screens.DraftSubmissionScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyReviewsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.PlaceDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.WeekendPlannerScreen
import com.example.ui.theme.RajshahiVibesTheme
import com.example.ui.viewmodel.RajshahiViewModel
import kotlinx.coroutines.launch

@Composable
fun RajshahiApp(
    viewModel: RajshahiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.language)
    val darkTheme = when (state.prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    RajshahiVibesTheme(
        darkTheme = darkTheme,
        useBengaliFont = state.language == AppLanguage.BN
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        val bottomRoutes = remember { BottomNavTab.entries.map { it.route }.toSet() }
        val showBottomBar = currentRoute in bottomRoutes

        fun navigateTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = tab.labelOf(strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("bottom_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.HOME,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(NavRoutes.HOME) {
                    HomeScreen(
                        state = state,
                        strings = strings,
                        onSearchClick = { navigateTab(NavRoutes.EXPLORE) },
                        onCategoryClick = { cat ->
                            viewModel.selectCategory(cat)
                            navigateTab(NavRoutes.EXPLORE)
                        },
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) },
                        onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                        onOffersClick = { navigateTab(NavRoutes.OFFERS) },
                        onPlannerClick = { navController.navigate(NavRoutes.WEEKEND_PLANNER) },
                        onNotificationsClick = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onExploreAllClick = {
                            viewModel.resetFilters()
                            navigateTab(NavRoutes.EXPLORE)
                        }
                    )
                }

                composable(NavRoutes.EXPLORE) {
                    ExploreScreen(
                        state = state,
                        strings = strings,
                        onQueryChange = viewModel::updateSearchQuery,
                        onCommitSearch = viewModel::commitSearch,
                        onClearRecent = viewModel::clearRecentSearches,
                        onCategorySelect = viewModel::selectCategory,
                        onAreaSelect = viewModel::selectArea,
                        onSortSelect = viewModel::selectSort,
                        onMapModeChange = viewModel::setMapMode,
                        onResetFilters = viewModel::resetFilters,
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }

                composable(NavRoutes.OFFERS) {
                    OffersScreen(
                        state = state,
                        strings = strings,
                        onSaveCoupon = { id ->
                            viewModel.saveCoupon(id)
                            scope.launch { snackbarHostState.showSnackbar(strings.couponSaved) }
                        },
                        onMarkCouponUsed = { id ->
                            viewModel.markCouponUsed(id)
                            scope.launch { snackbarHostState.showSnackbar(strings.statusUsed) }
                        },
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) }
                    )
                }

                composable(NavRoutes.SAVED) {
                    SavedScreen(
                        state = state,
                        strings = strings,
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleSavedPlan = viewModel::toggleSavedPlan,
                        onExploreClick = { navigateTab(NavRoutes.EXPLORE) },
                        onPlannerClick = { navController.navigate(NavRoutes.WEEKEND_PLANNER) }
                    )
                }

                composable(NavRoutes.PROFILE) {
                    ProfileScreen(
                        state = state,
                        strings = strings,
                        onEditName = viewModel::updateGuestName,
                        onLanguageChange = viewModel::setLanguage,
                        onThemeChange = viewModel::setThemeMode,
                        onNotifToggle = viewModel::setNotificationsEnabled,
                        onOpenNotifications = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                        onOpenMyReviews = { navController.navigate(NavRoutes.MY_REVIEWS) },
                        onOpenBusinessReg = { navController.navigate(NavRoutes.REGISTER_BUSINESS) },
                        onOpenSubmitPlace = { navController.navigate(NavRoutes.SUBMIT_PLACE) },
                        onOpenAbout = { navController.navigate(NavRoutes.ABOUT_HELP) }
                    )
                }

                composable(
                    route = NavRoutes.PLACE_DETAIL,
                    arguments = listOf(navArgument("placeId") { type = NavType.StringType })
                ) { entry ->
                    val placeId = entry.arguments?.getString("placeId")
                    val place = placeId?.let { id -> state.places.find { it.id == id } }
                    if (place != null) {
                        PlaceDetailScreen(
                            place = place,
                            allPlaces = state.places,
                            reviews = state.allReviews.filter { it.placeId == place.id },
                            favoriteIds = state.prefs.favoritePlaceIds,
                            language = state.language,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) },
                            onSaveReview = { rating, comment, existingId ->
                                viewModel.saveReview(place.id, rating, comment, existingId)
                            },
                            onDeleteReview = viewModel::deleteReview
                        )
                    }
                }

                composable(NavRoutes.WEEKEND_PLANNER) {
                    WeekendPlannerScreen(
                        state = state,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onToggleSavePlan = { id ->
                            viewModel.toggleSavedPlan(id)
                            scope.launch { snackbarHostState.showSnackbar(strings.planSaved) }
                        },
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) }
                    )
                }

                composable(NavRoutes.NOTIFICATIONS) {
                    NotificationsScreen(
                        state = state,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onMarkRead = viewModel::markNotificationRead,
                        onMarkAllRead = viewModel::markAllNotificationsRead
                    )
                }

                composable(NavRoutes.MY_REVIEWS) {
                    MyReviewsScreen(
                        state = state,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onDeleteReview = viewModel::deleteReview,
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) }
                    )
                }

                composable(NavRoutes.REGISTER_BUSINESS) {
                    DraftSubmissionScreen(
                        title = strings.registerBusiness,
                        strings = strings,
                        language = state.language,
                        onBack = { navController.popBackStack() },
                        onSubmitDraft = viewModel::addDraftSubmission
                    )
                }

                composable(NavRoutes.SUBMIT_PLACE) {
                    DraftSubmissionScreen(
                        title = strings.submitPlace,
                        strings = strings,
                        language = state.language,
                        onBack = { navController.popBackStack() },
                        onSubmitDraft = viewModel::addDraftSubmission
                    )
                }

                composable(NavRoutes.ABOUT_HELP) {
                    AboutHelpScreen(
                        strings = strings,
                        language = state.language,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
