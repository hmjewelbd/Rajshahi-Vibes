package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.localization.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.PlaceCategory
import com.example.data.model.WeekendPlan
import com.example.ui.components.CompactPlaceRowCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RajshahiImage
import com.example.ui.components.StatusChip
import com.example.ui.theme.AccentGold
import com.example.ui.viewmodel.RajshahiUiState

@Composable
fun SavedScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onPlaceClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleSavedPlan: (String) -> Unit,
    onExploreClick: () -> Unit,
    onPlannerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.tabAll, strings.tabPlaces, strings.tabRestaurants, strings.tabCafes, strings.tabPlans)

    val favPlaces = state.places.filter { it.id in state.prefs.favoritePlaceIds }
    val filteredPlaces = when (selectedTab) {
        1 -> favPlaces.filter { it.category != PlaceCategory.RESTAURANT && it.category != PlaceCategory.FOOD_DINING && it.category != PlaceCategory.CAFE }
        2 -> favPlaces.filter { it.category == PlaceCategory.RESTAURANT || it.category == PlaceCategory.FOOD_DINING }
        3 -> favPlaces.filter { it.category == PlaceCategory.CAFE }
        else -> favPlaces
    }
    val savedPlans = state.weekendPlans.filter { it.id in state.prefs.savedPlanIds }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("saved_screen")
    ) {
        Text(
            text = strings.savedTitle,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs.size) { idx ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    label = { Text(tabs[idx]) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 4) {
                if (savedPlans.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Map,
                            title = strings.emptySavedTitle,
                            body = strings.plannerSubtitle,
                            actionLabel = strings.openPlannerCta,
                            onAction = onPlannerClick
                        )
                    }
                } else {
                    items(savedPlans, key = { it.id }) { plan ->
                        WeekendPlanCard(
                            plan = plan,
                            state = state,
                            language = lang,
                            strings = strings,
                            isSaved = true,
                            onToggleSave = { onToggleSavedPlan(plan.id) },
                            onStopClick = onPlaceClick
                        )
                    }
                }
            } else {
                if (filteredPlaces.isEmpty() && (selectedTab != 0 || savedPlans.isEmpty())) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.FavoriteBorder,
                            title = strings.emptySavedTitle,
                            body = strings.emptySavedBody,
                            actionLabel = strings.exploreNow,
                            onAction = onExploreClick
                        )
                    }
                } else {
                    items(filteredPlaces, key = { it.id }) { place ->
                        CompactPlaceRowCard(
                            place = place,
                            language = lang,
                            strings = strings,
                            isFavorite = true,
                            onToggleFavorite = { onToggleFavorite(place.id) },
                            onClick = { onPlaceClick(place.id) }
                        )
                    }
                    if (selectedTab == 0 && savedPlans.isNotEmpty()) {
                        item {
                            Text(
                                text = strings.weekendPlannerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(savedPlans, key = { "saved_plan_${it.id}" }) { plan ->
                            WeekendPlanCard(
                                plan = plan,
                                state = state,
                                language = lang,
                                strings = strings,
                                isSaved = true,
                                onToggleSave = { onToggleSavedPlan(plan.id) },
                                onStopClick = onPlaceClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeekendPlannerScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onToggleSavePlan: (String) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var durationFilter by remember { mutableIntStateOf(0) } // 0 = all, 1 = 1-day, 2 = 2-day
    val plans = state.weekendPlans.filter { durationFilter == 0 || it.durationDays == durationFilter }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("weekend_planner_screen")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(strings.weekendPlannerTitle, style = MaterialTheme.typography.headlineSmall)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = durationFilter == 0,
                    onClick = { durationFilter = 0 },
                    label = { Text(strings.tabAll) }
                )
            }
            item {
                FilterChip(
                    selected = durationFilter == 1,
                    onClick = { durationFilter = 1 },
                    label = { Text(strings.oneDay) }
                )
            }
            item {
                FilterChip(
                    selected = durationFilter == 2,
                    onClick = { durationFilter = 2 },
                    label = { Text(strings.twoDays) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(plans, key = { it.id }) { plan ->
                WeekendPlanCard(
                    plan = plan,
                    state = state,
                    language = lang,
                    strings = strings,
                    isSaved = plan.id in state.prefs.savedPlanIds,
                    onToggleSave = { onToggleSavePlan(plan.id) },
                    onStopClick = onPlaceClick
                )
            }
        }
    }
}

@Composable
private fun WeekendPlanCard(
    plan: WeekendPlan,
    state: RajshahiUiState,
    language: AppLanguage,
    strings: AppStrings,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onStopClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7f)
            ) {
                RajshahiImage(
                    drawableRes = plan.coverImage,
                    contentDescription = plan.title(language),
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusChip(
                        label = if (plan.durationDays == 1) strings.oneDay else strings.twoDays,
                        bg = AccentGold,
                        fg = Color(0xFF2B1E00)
                    )
                    StatusChip(
                        label = plan.audienceTag(language),
                        bg = MaterialTheme.colorScheme.primary,
                        fg = Color.White
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(plan.title(language), style = MaterialTheme.typography.titleLarge)
                Text(plan.subtitle(language), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(plan.budget(language), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }

                // Timeline Stops
                plan.stops.forEachIndexed { idx, stop ->
                    val place = state.places.find { it.id == stop.placeId }
                    if (place != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStopClick(place.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(stop.timeLabel(language), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(place.name(language), style = MaterialTheme.typography.titleSmall)
                                    Text(stop.note(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                if (isSaved) {
                    OutlinedButton(onClick = onToggleSave, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.planSaved)
                    }
                } else {
                    Button(onClick = onToggleSave, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.savePlan)
                    }
                }
            }
        }
    }
}
