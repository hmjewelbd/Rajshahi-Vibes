package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.RajshahiFirestoreRepository
import com.example.data.firebase.SUPER_ADMIN_EMAIL
import com.example.data.firebase.SubmissionKind
import com.example.data.localization.stringsFor
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromFirebase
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
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.screens.UniversalSearchScreen
import com.example.ui.screens.WeekendPlannerScreen
import com.example.ui.screens.WelcomeStartScreen
import com.example.ui.theme.RajshahiVibesTheme
import com.example.ui.viewmodel.RajshahiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun RajshahiApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { UserPreferencesRepository(context.applicationContext) }
    val welcomePrefs by prefsRepo.prefsFlow.collectAsStateWithLifecycle(initialValue = null)
    var hasEnteredApp by rememberSaveable { mutableStateOf(false) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    AnimatedContent(
        targetState = hasEnteredApp,
        transitionSpec = {
            if (targetState) {
                (fadeIn(tween(300)) + slideInVertically(tween(320)) { it / 16 })
                    .togetherWith(fadeOut(tween(240)))
            } else {
                fadeIn(tween(250)).togetherWith(fadeOut(tween(250)))
            }
        },
        label = "welcome_to_app"
    ) { entered ->
        if (!entered) {
            val lang = welcomePrefs?.language ?: AppLanguage.BN
            val themeMode = welcomePrefs?.themeMode ?: ThemeMode.LIGHT
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            RajshahiVibesTheme(
                darkTheme = isDark,
                useBengaliFont = lang == AppLanguage.BN
            ) {
                WelcomeStartScreen(
                    language = lang,
                    isDarkTheme = isDark,
                    onToggleLanguage = {
                        scope.launch {
                            prefsRepo.setLanguage(if (lang == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN)
                        }
                    },
                    onToggleTheme = {
                        scope.launch {
                            prefsRepo.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                        }
                    },
                    onEnterApp = { hasEnteredApp = true }
                )
            }
        } else {
            val user = currentUser
            val uid = user?.uid ?: "guest"
            val email = user?.email ?: ""
            val isSuperAdmin = user != null && email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified

            key(uid) {
                val firestoreRepo = remember(context) { RajshahiFirestoreRepository(context.applicationContext) }
                val vm: RajshahiViewModel = viewModel(
                    key = uid,
                    factory = RajshahiViewModel.factory(
                        appContext = context.applicationContext,
                        firestoreRepo = firestoreRepo,
                        currentUserId = user?.uid.orEmpty(),
                        currentUserEmail = email,
                        isSuperAdmin = isSuperAdmin
                    )
                )
                RajshahiShell(viewModel = vm)
            }
        }
    }
}

@Composable
private fun RajshahiShell(viewModel: RajshahiViewModel) {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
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

        LaunchedEffect(viewModel) {
            viewModel.toastMessage.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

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
                        isDarkTheme = darkTheme,
                        onToggleDayNight = viewModel::toggleDayNight,
                        onOpenSuperAdmin = { navController.navigate(NavRoutes.SUPER_ADMIN) },
                        onSearchClick = { navController.navigate(NavRoutes.UNIVERSAL_SEARCH) },
                        onCategoryClick = { cat ->
                            viewModel.selectCategory(cat)
                            navigateTab(NavRoutes.EXPLORE)
                        },
                        onPlaceClick = { id -> navController.navigate(NavRoutes.placeDetail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onOffersClick = { navigateTab(NavRoutes.OFFERS) },
                        onPlannerClick = { navController.navigate(NavRoutes.WEEKEND_PLANNER) },
                        onNotificationsClick = { navController.navigate(NavRoutes.NOTIFICATIONS) },
                        onToggleLanguage = viewModel::toggleLanguage,
                        onExploreAllClick = {
                            viewModel.resetFilters()
                            navigateTab(NavRoutes.EXPLORE)
                        }
                    )
                }

                composable(NavRoutes.UNIVERSAL_SEARCH) {
                    UniversalSearchScreen(
                        state = state,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onCommitSearch = viewModel::commitSearch,
                        onClearRecent = viewModel::clearRecentSearches,
                        onSelectHit = { hit ->
                            when (hit.targetId) {
                                "offers_tab" -> navigateTab(NavRoutes.OFFERS)
                                "saved_tab" -> navigateTab(NavRoutes.SAVED)
                                "profile" -> navigateTab(NavRoutes.PROFILE)
                                "planner" -> navController.navigate(NavRoutes.WEEKEND_PLANNER)
                                "notifications" -> navController.navigate(NavRoutes.NOTIFICATIONS)
                                "register_business" -> navController.navigate(NavRoutes.REGISTER_BUSINESS)
                                "submit_place" -> navController.navigate(NavRoutes.SUBMIT_PLACE)
                                "about_help" -> navController.navigate(NavRoutes.ABOUT_HELP)
                                "pro_auth" -> navController.navigate(NavRoutes.AUTH)
                                "super_admin" -> navController.navigate(NavRoutes.SUPER_ADMIN)
                                else -> navController.navigate(NavRoutes.placeDetail(hit.targetId))
                            }
                        }
                    )
                }

                composable(NavRoutes.SUPER_ADMIN) {
                    SuperAdminScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleVisibility = viewModel::adminToggleVisibility,
                        onSaveOverride = viewModel::adminSaveOverride,
                        onResetOverride = viewModel::adminResetOverride,
                        onUpdateAppSettings = viewModel::adminUpdateAppSettings,
                        onUpdateSubmissionStatus = viewModel::adminUpdateSubmissionStatus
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
                        onOpenAbout = { navController.navigate(NavRoutes.ABOUT_HELP) },
                        onOpenSuperAdmin = { navController.navigate(NavRoutes.SUPER_ADMIN) },
                        onOpenProSignIn = { navController.navigate(NavRoutes.AUTH) },
                        onSignOut = {
                            signOutFromFirebase(credentialManager, scope)
                        }
                    )
                }

                composable(NavRoutes.AUTH) {
                    AuthScreen(
                        language = state.language,
                        isDarkTheme = darkTheme,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onToggleTheme = viewModel::toggleDayNight,
                        onBack = { navController.popBackStack() },
                        onAuthSuccess = {
                            // AuthStateListener updates currentUser and recreates key(uid) cleanly.
                        }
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
                        isSignedIn = state.isSignedIn,
                        onSignInClick = { navController.navigate(NavRoutes.AUTH) },
                        onBack = { navController.popBackStack() },
                        onSubmitDraft = { name, cat, area, phone, desc ->
                            viewModel.submitToCloud(SubmissionKind.BUSINESS, name, cat, area, phone, desc)
                        }
                    )
                }

                composable(NavRoutes.SUBMIT_PLACE) {
                    DraftSubmissionScreen(
                        title = strings.submitPlace,
                        strings = strings,
                        language = state.language,
                        isSignedIn = state.isSignedIn,
                        onSignInClick = { navController.navigate(NavRoutes.AUTH) },
                        onBack = { navController.popBackStack() },
                        onSubmitDraft = { name, cat, area, phone, desc ->
                            viewModel.submitToCloud(SubmissionKind.PLACE, name, cat, area, phone, desc)
                        }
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
