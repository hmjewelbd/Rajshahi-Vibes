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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.localization.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.CouponStatus
import com.example.data.model.LocalEvent
import com.example.data.model.Offer
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RajshahiImage
import com.example.ui.components.StatusChip
import com.example.ui.theme.AccentGold
import com.example.ui.theme.SponsoredBadgeBg
import com.example.ui.theme.SponsoredBadgeText
import com.example.ui.theme.VerifiedGreen
import com.example.ui.viewmodel.RajshahiUiState

@Composable
fun OffersScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onSaveCoupon: (String) -> Unit,
    onMarkCouponUsed: (String) -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeOffer by remember { mutableStateOf<Offer?>(null) }
    var activeEvent by remember { mutableStateOf<LocalEvent?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("offers_screen")
    ) {
        Text(
            text = strings.offersTitle,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            listOf(strings.tabDeals, strings.tabCoupons, strings.tabEvents).forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    modifier = Modifier.testTag("offers_tab_$idx")
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
            0 -> {
                val deals = state.offers.filter { !it.isExpired }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(deals, key = { it.id }) { offer ->
                        val isSaved = offer.id in state.prefs.savedCouponIds
                        DealCard(
                            offer = offer,
                            language = lang,
                            strings = strings,
                            isSaved = isSaved,
                            onSave = { onSaveCoupon(offer.id) },
                            onClick = { activeOffer = offer }
                        )
                    }
                }
            }
            1 -> {
                val walletItems = state.offers.filter { it.id in state.prefs.savedCouponIds || it.isExpired }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (walletItems.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ConfirmationNumber,
                                title = strings.emptyCouponsTitle,
                                body = strings.emptyCouponsBody,
                                actionLabel = strings.tabDeals,
                                onAction = { selectedTab = 0 }
                            )
                        }
                    } else {
                        items(walletItems, key = { "wal_${it.id}" }) { offer ->
                            val status = when {
                                offer.isExpired -> CouponStatus.EXPIRED
                                offer.id in state.prefs.usedCouponIds -> CouponStatus.USED
                                else -> CouponStatus.SAVED
                            }
                            CouponWalletCard(
                                offer = offer,
                                status = status,
                                language = lang,
                                strings = strings,
                                onMarkUsed = { onMarkCouponUsed(offer.id) },
                                onClick = { activeOffer = offer }
                            )
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(state.events, key = { it.id }) { event ->
                        EventCard(
                            event = event,
                            language = lang,
                            onClick = { activeEvent = event }
                        )
                    }
                }
            }
        }
    }

    activeOffer?.let { offer ->
        val isSaved = offer.id in state.prefs.savedCouponIds
        val isUsed = offer.id in state.prefs.usedCouponIds
        AlertDialog(
            onDismissRequest = { activeOffer = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusChip(
                        label = offer.discountLabel(lang),
                        bg = MaterialTheme.colorScheme.primary,
                        fg = Color.White
                    )
                    Text(offer.title(lang), style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(offer.businessName(lang), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(offer.description(lang), style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, AccentGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = offer.code,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = strings.redeemHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    HorizontalDivider()
                    Text(strings.termsLabel, style = MaterialTheme.typography.labelLarge)
                    Text(offer.terms(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${strings.validUntil} ${offer.validUntil(lang)}", style = MaterialTheme.typography.labelMedium)
                }
            },
            confirmButton = {
                if (!offer.isExpired && !isUsed) {
                    Button(
                        onClick = {
                            if (isSaved) onMarkCouponUsed(offer.id) else onSaveCoupon(offer.id)
                            activeOffer = null
                        }
                    ) {
                        Text(if (isSaved) strings.markUsed else strings.saveCoupon)
                    }
                } else {
                    TextButton(onClick = { activeOffer = null }) { Text(strings.close) }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    val target = offer.placeId
                    activeOffer = null
                    onPlaceClick(target)
                }) {
                    Text(strings.seeAll)
                }
            }
        )
    }

    activeEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { activeEvent = null },
            title = { Text(event.title(lang), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(
                        label = event.category(lang),
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(event.description(lang), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("${event.date(lang)} • ${event.time(lang)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(event.venue(lang), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("${strings.eventOrganizer}: ${event.organizer(lang)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(event.contactNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(onClick = { activeEvent = null }) { Text(strings.close) }
            }
        )
    }
}

@Composable
private fun DealCard(
    offer: Offer,
    language: AppLanguage,
    strings: AppStrings,
    isSaved: Boolean,
    onSave: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("deal_card_${offer.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
            ) {
                RajshahiImage(
                    drawableRes = offer.imageRes,
                    contentDescription = offer.title(language),
                    modifier = Modifier.fillMaxSize()
                )
                StatusChip(
                    label = offer.discountLabel(language),
                    bg = AccentGold,
                    fg = Color(0xFF2B1E00),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )
                StatusChip(
                    label = strings.sampleBadge,
                    bg = Color.Black.copy(alpha = 0.55f),
                    fg = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(offer.businessName(language), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(offer.title(language), style = MaterialTheme.typography.titleMedium)
                Text(
                    offer.description(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.validUntil} ${offer.validUntil(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isSaved) {
                        OutlinedButton(onClick = onClick) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = VerifiedGreen)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.couponSaved)
                        }
                    } else {
                        Button(onClick = onSave) {
                            Icon(Icons.Rounded.LocalOffer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.saveCoupon)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouponWalletCard(
    offer: Offer,
    status: CouponStatus,
    language: AppLanguage,
    strings: AppStrings,
    onMarkUsed: () -> Unit,
    onClick: () -> Unit
) {
    val (badgeLabel, badgeBg, badgeFg) = when (status) {
        CouponStatus.SAVED -> Triple(strings.statusSaved, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        CouponStatus.USED -> Triple(strings.statusUsed, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        CouponStatus.EXPIRED -> Triple(strings.statusExpired, SponsoredBadgeBg, SponsoredBadgeText)
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (status == CouponStatus.SAVED) AccentGold else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(offer.code, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                StatusChip(label = badgeLabel, bg = badgeBg, fg = badgeFg)
            }
            Text(offer.title(language), style = MaterialTheme.typography.titleSmall)
            Text(offer.businessName(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${strings.validUntil} ${offer.validUntil(language)}", style = MaterialTheme.typography.labelSmall)
                if (status == CouponStatus.SAVED) {
                    TextButton(onClick = onMarkUsed) {
                        Text(strings.markUsed)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCard(
    event: LocalEvent,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
            ) {
                RajshahiImage(
                    drawableRes = event.imageRes,
                    contentDescription = event.title(language),
                    modifier = Modifier.fillMaxSize()
                )
                StatusChip(
                    label = event.category(language),
                    bg = MaterialTheme.colorScheme.primary,
                    fg = Color.White,
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(event.title(language), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(16.dp), tint = AccentGold)
                    Text(event.date(language), style = MaterialTheme.typography.labelMedium)
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(event.time(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(event.venue(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
