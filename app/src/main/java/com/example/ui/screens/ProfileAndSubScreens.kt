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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.localization.AppStrings
import com.example.data.model.AppLanguage
import com.example.data.model.PlaceCategory
import com.example.data.model.ThemeMode
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.AccentGold
import com.example.ui.theme.RatingAmber
import com.example.ui.theme.VerifiedGreen
import com.example.ui.viewmodel.RajshahiUiState

@Composable
fun ProfileScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onEditName: (String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onNotifToggle: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenMyReviews: () -> Unit,
    onOpenBusinessReg: () -> Unit,
    onOpenSubmitPlace: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSuperAdmin: () -> Unit,
    onOpenProSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    var showNameDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.profileTitle, style = MaterialTheme.typography.headlineSmall)
        }

        // Guest Identity Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(AccentGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color(0xFF2B1E00),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.prefs.guestName.ifBlank { strings.guestUser },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            if (state.isSignedIn) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AccentGold
                                ) {
                                    Text(
                                        text = if (state.isSuperAdmin) "ADMIN" else "PRO",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF2B1E00),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = state.currentUserEmail.ifBlank { strings.guestSubtitle },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(onClick = { showNameDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.editName, tint = AccentGold)
                    }
                }
            }
        }

        // Super Admin Panel (strictly visible only to verified hmjewelbd@gmail.com)
        if (state.isSuperAdmin) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("profile_super_admin_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(1.5.dp, AccentGold)
                ) {
                    SettingsNavRow(
                        icon = Icons.Rounded.Shield,
                        title = if (lang == AppLanguage.BN) "সুপার অ্যাডমিন প্যানেল" else "Super Admin Panel",
                        subtitle = if (lang == AppLanguage.BN) "যেকোনো তথ্য মডিফাই / শো / হাইড করুন" else "Modify, show, or hide any app data",
                        onClick = onOpenSuperAdmin
                    )
                }
            }
        } else if (!state.isSignedIn) {
            // Optional smart sign-in entry point strictly for Pro & Super Users
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_pro_signin_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.2.dp, AccentGold.copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.BN) "প্রো ও সুপার ইউজার" else "Pro & Super User",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (lang == AppLanguage.BN)
                                        "ঐচ্ছিক • ক্লাউড সিঙ্ক ও অ্যাডমিন কন্ট্রোলের জন্য"
                                    else
                                        "Optional • Cloud sync & admin controls",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onOpenProSignIn,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentGold,
                                contentColor = Color(0xFF2B1E00)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_pro_signin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (lang == AppLanguage.BN) "Google দিয়ে সাইন ইন" else "Sign in with Google",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Quick Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(strings.statsSaved, state.prefs.favoritePlaceIds.size.toString(), Modifier.weight(1f))
                StatTile(strings.statsCoupons, state.prefs.savedCouponIds.size.toString(), Modifier.weight(1f))
                StatTile(strings.statsReviews, state.prefs.userReviews.size.toString(), Modifier.weight(1f))
            }
        }

        // Activity Section
        item {
            Text(strings.sectionActivity, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.RateReview,
                        title = strings.myReviews,
                        subtitle = "${state.prefs.userReviews.size} ${strings.statsReviews}",
                        onClick = onOpenMyReviews
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = Icons.Rounded.Notifications,
                        title = strings.notifications,
                        subtitle = if (state.unreadNotificationCount > 0) "${state.unreadNotificationCount} unread" else strings.markAllRead,
                        onClick = onOpenNotifications
                    )
                }
            }
        }

        // Business Section
        item {
            Text(strings.sectionBusiness, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.6f))
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.Storefront,
                        title = strings.registerBusiness,
                        subtitle = strings.registerBusinessSub,
                        onClick = onOpenBusinessReg
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = Icons.Rounded.AddLocationAlt,
                        title = strings.submitPlace,
                        subtitle = strings.submitPlaceSub,
                        onClick = onOpenSubmitPlace
                    )
                    Text(
                        text = strings.businessPlansHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )
                }
            }
        }

        // Settings Section
        item {
            Text(strings.sectionSettings, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Language selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = lang == AppLanguage.BN,
                                onClick = { onLanguageChange(AppLanguage.BN) },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                modifier = Modifier.testTag("settings_lang_bn")
                            ) {
                                Text("বাংলা")
                            }
                            SegmentedButton(
                                selected = lang == AppLanguage.EN,
                                onClick = { onLanguageChange(AppLanguage.EN) },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                modifier = Modifier.testTag("settings_lang_en")
                            ) {
                                Text("English")
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    // Theme selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.themeSetting, style = MaterialTheme.typography.titleSmall)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val modes = listOf(
                                ThemeMode.LIGHT to strings.themeLight,
                                ThemeMode.DARK to strings.themeDark,
                                ThemeMode.SYSTEM to strings.themeSystem
                            )
                            modes.forEachIndexed { idx, (mode, label) ->
                                SegmentedButton(
                                    selected = state.prefs.themeMode == mode,
                                    onClick = { onThemeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                                    modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}")
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    // Notification toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.notifSetting, style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(
                            checked = state.prefs.notificationsEnabled,
                            onCheckedChange = onNotifToggle
                        )
                    }
                }
            }
        }

        // About & Help + Sign Out
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Rounded.HelpOutline,
                        title = strings.aboutHelp,
                        subtitle = strings.aboutHelpSub,
                        onClick = onOpenAbout
                    )
                    if (state.isSignedIn) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingsNavRow(
                            icon = Icons.Rounded.Logout,
                            title = if (lang == AppLanguage.BN) "সাইন আউট" else "Sign Out",
                            subtitle = state.currentUserEmail,
                            onClick = onSignOut
                        )
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(state.prefs.guestName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(strings.editName) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.fieldName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onEditName(nameInput)
                    showNameDialog = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun NotificationsScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val lang = state.language
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Text(strings.notifications, style = MaterialTheme.typography.headlineSmall)
            }
            TextButton(onClick = onMarkAllRead) {
                Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.markAllRead)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.notifications, key = { it.id }) { notif ->
                val isRead = notif.id in state.prefs.readNotificationIds
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onMarkRead(notif.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, if (isRead) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(notif.title(lang), style = MaterialTheme.typography.titleSmall)
                            Text(notif.time(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(notif.body(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun MyReviewsScreen(
    state: RajshahiUiState,
    strings: AppStrings,
    onBack: () -> Unit,
    onDeleteReview: (String) -> Unit,
    onPlaceClick: (String) -> Unit
) {
    val lang = state.language
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(strings.myReviews, style = MaterialTheme.typography.headlineSmall)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.prefs.userReviews.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.RateReview,
                        title = strings.emptyReviewsTitle,
                        body = strings.emptyReviewsBody
                    )
                }
            } else {
                items(state.prefs.userReviews, key = { it.id }) { rev ->
                    val place = state.places.find { it.id == rev.placeId }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { place?.let { onPlaceClick(it.id) } },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(place?.name(lang) ?: rev.placeId, style = MaterialTheme.typography.titleSmall)
                                IconButton(onClick = { onDeleteReview(rev.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.deleteReview, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(rev.rating) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = RatingAmber, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DraftSubmissionScreen(
    title: String,
    strings: AppStrings,
    language: AppLanguage,
    isSignedIn: Boolean = false,
    onSignInClick: (() -> Unit)? = null,
    onBack: () -> Unit,
    onSubmitDraft: (String, PlaceCategory, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PlaceCategory.RESTAURANT) }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var savedSuccess by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(title, style = MaterialTheme.typography.headlineSmall)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, AccentGold)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isSignedIn) {
                                if (language == AppLanguage.BN)
                                    "আপনার তথ্য সরাসরি ক্লাউডে জমা হবে এবং সুপার অ্যাডমিন রিভিউয়ের পর প্রকাশ করা হবে।"
                                else
                                    "Your submission will be saved to the cloud for Super Admin review."
                            } else {
                                if (language == AppLanguage.BN)
                                    "ব্যবসা বা নতুন স্থান ক্লাউডে জমা দিতে প্রো/সুপার ইউজার Google অ্যাকাউন্টে সাইন ইন করুন।"
                                else
                                    "Sign in with a Google account (Pro / Super User) to submit directly to the cloud."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (!isSignedIn && onSignInClick != null) {
                            Button(
                                onClick = onSignInClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentGold,
                                    contentColor = Color(0xFF2B1E00)
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.BN) "Google দিয়ে সাইন ইন করুন" else "Sign in with Google"
                                )
                            }
                        }
                    }
                }
            }
            if (savedSuccess) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedGreen)
                            Text(strings.formSavedSuccess, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(strings.fieldName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = category.label(language),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.categories) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        PlaceCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label(language)) },
                                onClick = {
                                    category = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it; errorMsg = null },
                    label = { Text(strings.fieldArea) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.fieldPhone) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.fieldDesc) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            errorMsg?.let { err ->
                item {
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Button(
                    onClick = {
                        if (name.isBlank() || area.isBlank()) {
                            errorMsg = strings.formRequiredError
                        } else {
                            onSubmitDraft(name, category, area, phone, description)
                            savedSuccess = true
                            name = ""; area = ""; phone = ""; description = ""
                        }
                    },
                    enabled = isSignedIn,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        if (language == AppLanguage.BN) "জমা দিন" else "Submit"
                    )
                }
            }
        }
    }
}

@Composable
fun AboutHelpScreen(
    strings: AppStrings,
    language: AppLanguage,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(strings.aboutHelp, style = MaterialTheme.typography.headlineSmall)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.appName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Text(strings.tagline, style = MaterialTheme.typography.bodyMedium)
                        Text("Version 1.0 • Phase 1 Preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (language == AppLanguage.BN) "গোপনীয়তা ও ডেটা নোট" else "Privacy & Sample Data Note",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (language == AppLanguage.BN)
                                "ফেজ ১-এ আপনার সেভড তালিকা, কুপন, ভাষা ও থিম পছন্দ শুধুমাত্র আপনার ফোনে (DataStore) সংরক্ষিত থাকে। দেখানো ঠিকানা ও ফোন নম্বরগুলো ডেভেলপমেন্ট নমুনা।"
                            else
                                "In Phase 1, your favorites, coupons, language, and theme preferences are stored locally on your device via DataStore. Listed addresses, hours, and phone numbers are development placeholders.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (language == AppLanguage.BN) "পরবর্তী ধাপ (রোডম্যাপ)" else "Planned Roadmap",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (language == AppLanguage.BN)
                                "ফেজ ২-এ সুপাবেজ ডাটাবেস, লগইন, ভেরিফায়েড স্থানীয় তালিকা ও অ্যাডমিন অ্যাপ্রুভাল যুক্ত করার পরিকল্পনা রয়েছে।"
                            else
                                "Phase 2 will connect verified Rajshahi records, authentication, moderation, and business owner dashboards.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
