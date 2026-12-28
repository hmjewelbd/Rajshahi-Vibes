package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.localization.AppStrings

object NavRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val OFFERS = "offers"
    const val SAVED = "saved"
    const val PROFILE = "profile"
    const val PLACE_DETAIL = "place_detail/{placeId}"
    const val WEEKEND_PLANNER = "weekend_planner"
    const val NOTIFICATIONS = "notifications"
    const val MY_REVIEWS = "my_reviews"
    const val REGISTER_BUSINESS = "register_business"
    const val SUBMIT_PLACE = "submit_place"
    const val ABOUT_HELP = "about_help"
    const val UNIVERSAL_SEARCH = "universal_search"
    const val SUPER_ADMIN = "super_admin"
    const val AUTH = "auth"

    fun placeDetail(placeId: String) = "place_detail/$placeId"
}

enum class BottomNavTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelOf: (AppStrings) -> String
) {
    HOME(NavRoutes.HOME, Icons.Rounded.Home, Icons.Outlined.Home, { it.navHome }),
    EXPLORE(NavRoutes.EXPLORE, Icons.Rounded.Explore, Icons.Outlined.Explore, { it.navExplore }),
    OFFERS(NavRoutes.OFFERS, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer, { it.navOffers }),
    SAVED(NavRoutes.SAVED, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, { it.navSaved }),
    PROFILE(NavRoutes.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person, { it.navProfile }),
}
