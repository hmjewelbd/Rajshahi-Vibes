package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CatalogItemType
import com.example.data.firebase.ContentOverrideDoc
import com.example.data.firebase.SubmissionStatus
import com.example.data.model.AppLanguage
import com.example.ui.components.StatusChip
import com.example.ui.theme.AccentGold
import com.example.ui.theme.SponsoredBadgeBg
import com.example.ui.theme.SponsoredBadgeText
import com.example.ui.theme.VerifiedGreen
import com.example.ui.viewmodel.RajshahiUiState
import java.util.UUID

private data class AdminEditTarget(
    val id: String,
    val type: CatalogItemType,
    val isCustom: Boolean,
    val visible: Boolean,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val descBn: String,
    val descEn: String,
    val addressBn: String,
    val addressEn: String,
    val metaBn: String,
    val metaEn: String,
    val hoursBn: String,
    val hoursEn: String,
    val contact: String,
    val categoryId: String = "attractions",
)

@Composable
fun SuperAdminScreen(
    state: RajshahiUiState,
    onBack: () -> Unit,
    onToggleVisibility: (String, CatalogItemType, Boolean) -> Unit,
    onSaveOverride: (String, ContentOverrideDoc) -> Unit,
    onResetOverride: (String) -> Unit,
    onUpdateAppSettings: (Boolean, Boolean, String, String) -> Unit,
    onUpdateSubmissionStatus: (String, SubmissionStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val bn = lang == AppLanguage.BN
    var tabIndex by remember { mutableIntStateOf(0) }
    var editTarget by remember { mutableStateOf<AdminEditTarget?>(null) }

    val tabs = if (bn) {
        listOf("স্থানসমূহ", "অফার", "ইভেন্ট", "প্ল্যান", "জমাদান", "ব্যানার")
    } else {
        listOf("Places", "Offers", "Events", "Plans", "Submissions", "Banner")
    }

    if (!state.isSuperAdmin) {
        Column(
            modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
            Text(
                if (bn) "শুধুমাত্র সুপার অ্যাডমিন (hmjewelbd@gmail.com) অ্যাক্সেস করতে পারবেন।" else "Restricted to verified Super Admin (hmjewelbd@gmail.com).",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text(if (bn) "ফিরে যান" else "Go Back") }
        }
        return
    }

    Scaffold(
        modifier = modifier.testTag("super_admin_screen"),
        floatingActionButton = {
            if (tabIndex in 0..2) {
                val itemType = when (tabIndex) {
                    0 -> CatalogItemType.PLACE
                    1 -> CatalogItemType.OFFER
                    else -> CatalogItemType.EVENT
                }
                FloatingActionButton(
                    onClick = {
                        editTarget = AdminEditTarget(
                            id = "custom_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                            type = itemType,
                            isCustom = true,
                            visible = true,
                            titleBn = "",
                            titleEn = "",
                            subtitleBn = "",
                            subtitleEn = "",
                            descBn = "",
                            descEn = "",
                            addressBn = "",
                            addressEn = "",
                            metaBn = "",
                            metaEn = "",
                            hoursBn = "",
                            hoursEn = "",
                            contact = "",
                        )
                    },
                    containerColor = AccentGold,
                    contentColor = Color(0xFF2B1E00)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = if (bn) "নতুন যোগ করুন" else "Add New")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                        Text(if (bn) "সুপার অ্যাডমিন প্যানেল" else "Super Admin Panel", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    Text(state.currentUserEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.size) { idx ->
                    FilterChip(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
                        label = { Text(tabs[idx]) }
                    )
                }
            }

            when (tabIndex) {
                0 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.places, key = { it.id }) { p ->
                        val isVisible = p.id !in state.hiddenIds
                        val hasOverride = state.overrides.containsKey(p.id)
                        AdminItemRow(
                            title = p.name(lang),
                            subtitle = "${p.category.label(lang)} • ${p.area(lang)}",
                            isVisible = isVisible,
                            hasOverride = hasOverride,
                            bn = bn,
                            onToggleVisible = { onToggleVisibility(p.id, CatalogItemType.PLACE, isVisible) },
                            onEdit = {
                                editTarget = AdminEditTarget(
                                    id = p.id,
                                    type = CatalogItemType.PLACE,
                                    isCustom = state.overrides[p.id]?.isCustom == true,
                                    visible = isVisible,
                                    titleBn = p.nameBn, titleEn = p.nameEn,
                                    subtitleBn = p.areaBn, subtitleEn = p.areaEn,
                                    descBn = p.descriptionBn, descEn = p.descriptionEn,
                                    addressBn = p.addressBn, addressEn = p.addressEn,
                                    metaBn = p.priceRangeBn, metaEn = p.priceRangeEn,
                                    hoursBn = p.openingHoursBn, hoursEn = p.openingHoursEn,
                                    contact = p.phonePlaceholder,
                                    categoryId = p.category.id
                                )
                            },
                            onReset = { onResetOverride(p.id) }
                        )
                    }
                }
                1 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.offers, key = { it.id }) { o ->
                        val isVisible = o.id !in state.hiddenIds
                        val hasOverride = state.overrides.containsKey(o.id)
                        AdminItemRow(
                            title = o.title(lang),
                            subtitle = "${o.businessName(lang)} • ${o.code}",
                            isVisible = isVisible,
                            hasOverride = hasOverride,
                            bn = bn,
                            onToggleVisible = { onToggleVisibility(o.id, CatalogItemType.OFFER, isVisible) },
                            onEdit = {
                                editTarget = AdminEditTarget(
                                    id = o.id,
                                    type = CatalogItemType.OFFER,
                                    isCustom = state.overrides[o.id]?.isCustom == true,
                                    visible = isVisible,
                                    titleBn = o.titleBn, titleEn = o.titleEn,
                                    subtitleBn = o.businessNameBn, subtitleEn = o.businessNameEn,
                                    descBn = o.descriptionBn, descEn = o.descriptionEn,
                                    addressBn = o.termsBn, addressEn = o.termsEn,
                                    metaBn = o.discountLabelBn, metaEn = o.discountLabelEn,
                                    hoursBn = o.validUntilBn, hoursEn = o.validUntilEn,
                                    contact = o.code
                                )
                            },
                            onReset = { onResetOverride(o.id) }
                        )
                    }
                }
                2 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.events, key = { it.id }) { e ->
                        val isVisible = e.id !in state.hiddenIds
                        val hasOverride = state.overrides.containsKey(e.id)
                        AdminItemRow(
                            title = e.title(lang),
                            subtitle = "${e.date(lang)} • ${e.venue(lang)}",
                            isVisible = isVisible,
                            hasOverride = hasOverride,
                            bn = bn,
                            onToggleVisible = { onToggleVisibility(e.id, CatalogItemType.EVENT, isVisible) },
                            onEdit = {
                                editTarget = AdminEditTarget(
                                    id = e.id,
                                    type = CatalogItemType.EVENT,
                                    isCustom = state.overrides[e.id]?.isCustom == true,
                                    visible = isVisible,
                                    titleBn = e.titleBn, titleEn = e.titleEn,
                                    subtitleBn = e.venueBn, subtitleEn = e.venueEn,
                                    descBn = e.descriptionBn, descEn = e.descriptionEn,
                                    addressBn = e.organizerBn, addressEn = e.organizerEn,
                                    metaBn = e.categoryBn, metaEn = e.categoryEn,
                                    hoursBn = e.dateBn, hoursEn = e.dateEn,
                                    contact = e.contactNote
                                )
                            },
                            onReset = { onResetOverride(e.id) }
                        )
                    }
                }
                3 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.weekendPlans, key = { it.id }) { pl ->
                        val isVisible = pl.id !in state.hiddenIds
                        val hasOverride = state.overrides.containsKey(pl.id)
                        AdminItemRow(
                            title = pl.title(lang),
                            subtitle = "${pl.audienceTag(lang)} • ${pl.budget(lang)}",
                            isVisible = isVisible,
                            hasOverride = hasOverride,
                            bn = bn,
                            onToggleVisible = { onToggleVisibility(pl.id, CatalogItemType.PLAN, isVisible) },
                            onEdit = {
                                editTarget = AdminEditTarget(
                                    id = pl.id,
                                    type = CatalogItemType.PLAN,
                                    isCustom = false,
                                    visible = isVisible,
                                    titleBn = pl.titleBn, titleEn = pl.titleEn,
                                    subtitleBn = pl.audienceTagBn, subtitleEn = pl.audienceTagEn,
                                    descBn = pl.subtitleBn, descEn = pl.subtitleEn,
                                    addressBn = "", addressEn = "",
                                    metaBn = pl.budgetBn, metaEn = pl.budgetEn,
                                    hoursBn = "", hoursEn = "",
                                    contact = ""
                                )
                            },
                            onReset = { onResetOverride(pl.id) }
                        )
                    }
                }
                4 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.submissions.isEmpty()) {
                        item {
                            Text(
                                if (bn) "এখনও কোনো নতুন ব্যবসা বা স্থানের প্রস্তাব জমা পড়েনি।" else "No submissions awaiting moderation yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(state.submissions, key = { it.id }) { sub ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sub.name, style = MaterialTheme.typography.titleSmall)
                                    StatusChip(sub.status, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Text("${sub.submissionType} • ${sub.area} • ${sub.phone}", style = MaterialTheme.typography.bodySmall)
                                if (sub.description.isNotBlank()) {
                                    Text(sub.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onUpdateSubmissionStatus(sub.id, SubmissionStatus.APPROVED) }) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (bn) "অনুমোদন" else "Approve")
                                    }
                                    OutlinedButton(onClick = { onUpdateSubmissionStatus(sub.id, SubmissionStatus.HIDDEN) }) {
                                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (bn) "হাইড" else "Hide")
                                    }
                                    IconButton(onClick = { onUpdateSubmissionStatus(sub.id, SubmissionStatus.REJECTED) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    var showSample by remember(state.appSettings) { mutableStateOf(state.appSettings.showSampleBanner) }
                    var showSponsored by remember(state.appSettings) { mutableStateOf(state.appSettings.showSponsored) }
                    var annBn by remember(state.appSettings) { mutableStateOf(state.appSettings.announcementBn) }
                    var annEn by remember(state.appSettings) { mutableStateOf(state.appSettings.announcementEn) }

                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (bn) "নমুনা ডেটা ব্যানার দেখান" else "Show Sample Data Banner")
                                        Switch(checked = showSample, onCheckedChange = { showSample = it })
                                    }
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (bn) "স্পনসরড কার্ড দেখান" else "Show Sponsored Spotlight")
                                        Switch(checked = showSponsored, onCheckedChange = { showSponsored = it })
                                    }
                                    OutlinedTextField(
                                        value = annBn,
                                        onValueChange = { annBn = it },
                                        label = { Text(if (bn) "গ্লোবাল ঘোষণা (বাংলা)" else "Announcement (Bengali)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = annEn,
                                        onValueChange = { annEn = it },
                                        label = { Text(if (bn) "গ্লোবাল ঘোষণা (ইংরেজি)" else "Announcement (English)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = { onUpdateAppSettings(showSample, showSponsored, annBn, annEn) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (bn) "ব্যানার সেটিংস সেভ করুন" else "Save Global Settings")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editTarget?.let { target ->
        AdminEditDialog(
            target = target,
            bn = bn,
            onDismiss = { editTarget = null },
            onSave = { doc ->
                onSaveOverride(target.id, doc)
                editTarget = null
            }
        )
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    isVisible: Boolean,
    hasOverride: Boolean,
    bn: Boolean,
    onToggleVisible: () -> Unit,
    onEdit: () -> Unit,
    onReset: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isVisible) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        border = BorderStroke(1.dp, if (isVisible) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip(
                    label = if (isVisible) (if (bn) "দেখাচ্ছে" else "Shown") else (if (bn) "লুকানো" else "Hidden"),
                    bg = if (isVisible) MaterialTheme.colorScheme.primaryContainer else SponsoredBadgeBg,
                    fg = if (isVisible) VerifiedGreen else SponsoredBadgeText
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onToggleVisible) {
                    Icon(
                        if (isVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isVisible) (if (bn) "হাইড" else "Hide") else (if (bn) "শো" else "Show"))
                }
                OutlinedButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (bn) "মডিফাই" else "Edit")
                }
                if (hasOverride) {
                    IconButton(onClick = onReset) {
                        Icon(Icons.Rounded.Restore, contentDescription = if (bn) "রিসেট" else "Restore default")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEditDialog(
    target: AdminEditTarget,
    bn: Boolean,
    onDismiss: () -> Unit,
    onSave: (ContentOverrideDoc) -> Unit
) {
    var titleBn by remember { mutableStateOf(target.titleBn) }
    var titleEn by remember { mutableStateOf(target.titleEn) }
    var subtitleBn by remember { mutableStateOf(target.subtitleBn) }
    var subtitleEn by remember { mutableStateOf(target.subtitleEn) }
    var descBn by remember { mutableStateOf(target.descBn) }
    var descEn by remember { mutableStateOf(target.descEn) }
    var addressBn by remember { mutableStateOf(target.addressBn) }
    var metaBn by remember { mutableStateOf(target.metaBn) }
    var hoursBn by remember { mutableStateOf(target.hoursBn) }
    var contact by remember { mutableStateOf(target.contact) }
    var visible by remember { mutableStateOf(target.visible) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (target.isCustom) (if (bn) "নতুন তথ্য যোগ করুন" else "Create New Item") else (if (bn) "তথ্য মডিফাই করুন" else "Modify Item")) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(380.dp)) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (bn) "ব্যবহারকারীদের দেখান" else "Visible to users")
                        Switch(checked = visible, onCheckedChange = { visible = it })
                    }
                }
                item { OutlinedTextField(titleBn, { titleBn = it }, label = { Text("শিরোনাম (বাংলা)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(subtitleBn, { subtitleBn = it }, label = { Text("এলাকা / প্রতিষ্ঠান (বাংলা)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(subtitleEn, { subtitleEn = it }, label = { Text("Area / Venue (English)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(descBn, { descBn = it }, label = { Text("বিবরণ (বাংলা)") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(descEn, { descEn = it }, label = { Text("Description (English)") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(addressBn, { addressBn = it }, label = { Text("ঠিকানা / শর্ত / আয়োজক") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(metaBn, { metaBn = it }, label = { Text("খরচ / ছাড় / বাজেট") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(hoursBn, { hoursBn = it }, label = { Text("সময় / মেয়াদ / তারিখ") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(contact, { contact = it }, label = { Text("ফোন / কুপন কোড") }, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ContentOverrideDoc(
                            id = target.id,
                            itemType = target.type.name,
                            visible = visible,
                            isCustom = target.isCustom,
                            categoryId = target.categoryId,
                            titleBn = titleBn.trim(),
                            titleEn = titleEn.trim(),
                            subtitleBn = subtitleBn.trim(),
                            subtitleEn = subtitleEn.trim(),
                            descBn = descBn.trim(),
                            descEn = descEn.trim(),
                            addressBn = addressBn.trim(),
                            addressEn = target.addressEn,
                            metaBn = metaBn.trim(),
                            metaEn = target.metaEn,
                            hoursBn = hoursBn.trim(),
                            hoursEn = target.hoursEn,
                            contact = contact.trim(),
                        )
                    )
                },
                enabled = titleBn.isNotBlank() || titleEn.isNotBlank()
            ) {
                Text(if (bn) "সেভ করুন" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (bn) "বাতিল" else "Cancel") }
        }
    )
}
