package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.localization.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.SortOption
import com.example.data.sample.RajshahiSampleData
import com.example.ui.components.CompactPlaceRowCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RajshahiImage
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AccentGold
import com.example.ui.theme.PrimaryEmerald
import com.example.ui.theme.RatingAmber
import com.example.ui.viewmodel.RajshahiUiState
import kotlin.math.roundToInt

@Composable
fun ExploreScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onClearRecent: () -> Unit,
    onCategorySelect: (PlaceCategory?) -> Unit,
    onAreaSelect: (Int) -> Unit,
    onSortSelect: (SortOption) -> Unit,
    onMapModeChange: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onPlaceClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val filter = state.filter
    val areas = if (lang == AppLanguage.BN) RajshahiSampleData.areasBn else RajshahiSampleData.areasEn
    val results = state.filteredPlaces

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("explore_screen")
    ) {
        // Header + List/Map toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.exploreTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.width(176.dp)
            ) {
                SegmentedButton(
                    selected = !filter.isMapMode,
                    onClick = { onMapModeChange(false) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(Icons.Rounded.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("explore_list_tab")
                ) {
                    Text(strings.listView, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                SegmentedButton(
                    selected = filter.isMapMode,
                    onClick = { onMapModeChange(true) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("explore_map_tab")
                ) {
                    Text(strings.mapView, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = filter.query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    strings.searchPlaceholder,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.clearAll)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onCommitSearch(filter.query) }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("explore_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text(strings.allCategories) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
            items(PlaceCategory.entries) { cat ->
                FilterChip(
                    selected = filter.selectedCategory == cat,
                    onClick = { onCategorySelect(if (filter.selectedCategory == cat) null else cat) },
                    label = { Text(cat.label(lang)) },
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = AccentGold
                    )
                )
            }
        }

        if (filter.isMapMode) {
            InteractiveRajshahiMapPreview(
                places = results,
                language = lang,
                strings = strings,
                onPlaceClick = onPlaceClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Recent Searches
                if (filter.query.isBlank() && state.prefs.recentSearches.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.recentSearches,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = onClearRecent) {
                                    Text(strings.clearAll, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.prefs.recentSearches) { recent ->
                                    Surface(
                                        modifier = Modifier.clickable { onCommitSearch(recent) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.History,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(recent, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Area Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        itemsIndexed(areas) { index, area ->
                            FilterChip(
                                selected = filter.selectedAreaIndex == index,
                                onClick = { onAreaSelect(index) },
                                label = { Text(area, style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = if (index > 0) {
                                    {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                } else null
                            )
                        }
                    }
                }

                // Sort Bar & Result Count
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${results.size} ${strings.resultsCountSuffix}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (filter.selectedCategory != null || filter.selectedAreaIndex != 0 || filter.query.isNotBlank()) {
                                TextButton(onClick = onResetFilters) {
                                    Text(strings.resetFilters)
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SortOption.entries) { option ->
                                FilterChip(
                                    selected = filter.sortOption == option,
                                    onClick = { onSortSelect(option) },
                                    label = { Text(option.label(lang), style = MaterialTheme.typography.labelSmall) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(15.dp))
                                    }
                                )
                            }
                        }
                    }
                }

                // Results
                if (results.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.SearchOff,
                            title = strings.noResultsTitle,
                            body = strings.noResultsBody,
                            actionLabel = strings.resetFilters,
                            onAction = onResetFilters
                        )
                    }
                } else {
                    items(results, key = { it.id }) { place ->
                        CompactPlaceRowCard(
                            place = place,
                            language = lang,
                            strings = strings,
                            isFavorite = place.id in state.prefs.favoritePlaceIds,
                            onToggleFavorite = { onToggleFavorite(place.id) },
                            onClick = { onPlaceClick(place.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveRajshahiMapPreview(
    places: List<Place>,
    language: AppLanguage,
    strings: AppStrings,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedPlace by remember(places) { mutableStateOf(places.firstOrNull()) }

    val minLat = 24.355
    val maxLat = 24.412
    val minLng = 88.582
    val maxLng = 88.645

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            text = strings.mapDisclaimer,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFE4EFE7))
        ) {
            // Stylized Rajshahi city + Padma River canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Green parks
                drawCircle(Color(0xFFCCE2D0), radius = w * 0.22f, center = Offset(w * 0.22f, h * 0.30f))
                drawCircle(Color(0xFFCCE2D0), radius = w * 0.18f, center = Offset(w * 0.78f, h * 0.22f))

                // Road grid
                val roadColor = Color(0xFFFFFFFF).copy(alpha = 0.85f)
                for (i in 1..4) {
                    drawLine(roadColor, Offset(0f, h * i * 0.18f), Offset(w, h * i * 0.18f), strokeWidth = 10f)
                }
                for (i in 1..3) {
                    drawLine(roadColor, Offset(w * i * 0.25f, 0f), Offset(w * i * 0.25f, h * 0.78f), strokeWidth = 8f)
                }

                // Main arterial road (Dhaka-Rajshahi Highway)
                drawLine(
                    color = AccentGold.copy(alpha = 0.75f),
                    start = Offset(0f, h * 0.56f),
                    end = Offset(w, h * 0.48f),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )

                // Padma River flowing across south edge
                val riverPath = Path().apply {
                    moveTo(0f, h * 0.78f)
                    cubicTo(w * 0.30f, h * 0.70f, w * 0.65f, h * 0.86f, w, h * 0.76f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(riverPath, color = Color(0xFF83B8C6))
                drawPath(
                    Path().apply {
                        moveTo(0f, h * 0.78f)
                        cubicTo(w * 0.30f, h * 0.70f, w * 0.65f, h * 0.86f, w, h * 0.76f)
                    },
                    color = Color(0xFFD7EAEB),
                    style = Stroke(width = 6f)
                )
            }

            // Interactive place pins
            places.take(9).forEachIndexed { idx, place ->
                val normX = ((place.longitude - minLng) / (maxLng - minLng)).coerceIn(0.12, 0.88).toFloat()
                val normY = (1.0 - ((place.latitude - minLat) / (maxLat - minLat))).coerceIn(0.12, 0.70).toFloat()
                val isSelected = selectedPlace?.id == place.id
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset {
                            IntOffset(
                                x = ((normX * 290f).dp.toPx() + (idx % 3) * 14f).roundToInt(),
                                y = ((normY * 280f).dp.toPx()).roundToInt()
                            )
                        }
                ) {
                    Surface(
                        onClick = { selectedPlace = place },
                        shape = CircleShape,
                        color = if (isSelected) AccentGold else PrimaryEmerald,
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = if (isSelected) 6.dp else 2.dp
                    ) {
                        Box(
                            modifier = Modifier.padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIcon(place.category),
                                contentDescription = place.name(language),
                                tint = if (isSelected) Color(0xFF2B1E00) else Color.White,
                                modifier = Modifier.size(if (isSelected) 22.dp else 18.dp)
                            )
                        }
                    }
                }
            }

            // River label badge
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0E4A35).copy(alpha = 0.8f)
            ) {
                Text(
                    text = if (language == AppLanguage.BN) "পদ্মা নদী • রাজশাহী" else "Padma River • Rajshahi",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Bottom preview card for selected pin
        selectedPlace?.let { place ->
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlaceClick(place.id) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RajshahiImage(
                        drawableRes = place.heroImage,
                        contentDescription = place.name(language),
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = place.name(language),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = RatingAmber, modifier = Modifier.size(15.dp))
                            Text("${place.rating} • ${place.area(language)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "${place.latitude}, ${place.longitude}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            val uri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${place.latitude},${place.longitude}(${Uri.encode(place.nameEn)})")
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = strings.externalMapsCta, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
