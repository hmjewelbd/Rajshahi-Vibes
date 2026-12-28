package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.firebase.AppSettingsDoc
import com.example.data.firebase.CatalogItemType
import com.example.data.firebase.ContentOverrideDoc
import com.example.data.firebase.RajshahiFirestoreRepository
import com.example.data.firebase.SubmissionDoc
import com.example.data.firebase.SubmissionKind
import com.example.data.firebase.SubmissionStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppNotification
import com.example.data.model.BusinessDraftSubmission
import com.example.data.model.LocalEvent
import com.example.data.model.Offer
import com.example.data.model.Place
import com.example.data.model.PlaceCategory
import com.example.data.model.SortOption
import com.example.data.model.ThemeMode
import com.example.data.model.UserReview
import com.example.data.model.WeekendPlan
import com.example.data.preferences.PersistedPrefs
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.sample.RajshahiSampleData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class SearchResultType(val labelBn: String, val labelEn: String) {
    PLACE("স্থান", "Place"),
    MENU("মেনু", "Menu"),
    OFFER("অফার/কুপন", "Offer/Coupon"),
    EVENT("ইভেন্ট", "Event"),
    PLAN("উইকএন্ড প্ল্যান", "Weekend Plan"),
    REVIEW("রিভিউ", "Review"),
    NOTIFICATION("নোটিফিকেশন", "Notification"),
    FEATURE("ফিচার/সেটিংস", "Feature/Settings");

    fun label(lang: AppLanguage) = if (lang == AppLanguage.BN) labelBn else labelEn
}

data class UniversalSearchHit(
    val id: String,
    val type: SearchResultType,
    val title: String,
    val subtitle: String,
    val snippet: String,
    val targetId: String
)

data class ExploreFilterState(
    val query: String = "",
    val selectedCategory: PlaceCategory? = null,
    val selectedAreaIndex: Int = 0,
    val sortOption: SortOption = SortOption.POPULAR,
    val isMapMode: Boolean = false
)

data class RajshahiUiState(
    val currentUserEmail: String = "",
    val isSuperAdmin: Boolean = false,
    val prefs: PersistedPrefs = PersistedPrefs(),
    val filter: ExploreFilterState = ExploreFilterState(),
    val overrides: Map<String, ContentOverrideDoc> = emptyMap(),
    val appSettings: AppSettingsDoc = AppSettingsDoc(),
    val submissions: List<SubmissionDoc> = emptyList(),
    val places: List<Place> = RajshahiSampleData.places,
    val offers: List<Offer> = RajshahiSampleData.offers,
    val events: List<LocalEvent> = RajshahiSampleData.events,
    val weekendPlans: List<WeekendPlan> = RajshahiSampleData.weekendPlans,
    val notifications: List<AppNotification> = RajshahiSampleData.notifications,
    val hiddenIds: Set<String> = emptySet(),
    val draftSubmissions: List<BusinessDraftSubmission> = emptyList(),
    val cloudError: String? = null,
) {
    val language: AppLanguage get() = prefs.language
    val isSignedIn: Boolean get() = currentUserEmail.isNotBlank()
    val allReviews: List<UserReview> get() = prefs.userReviews + RajshahiSampleData.initialReviews
    val unreadNotificationCount: Int get() = notifications.count { it.id !in prefs.readNotificationIds }

    val filteredPlaces: List<Place>
        get() {
            val q = filter.query.trim().lowercase()
            val areaEn = RajshahiSampleData.areasEn.getOrNull(filter.selectedAreaIndex)
            val matches = places.filter { place ->
                val catOk = filter.selectedCategory == null || place.category == filter.selectedCategory
                val areaOk = filter.selectedAreaIndex == 0 ||
                    place.areaEn.equals(areaEn, ignoreCase = true)
                val queryOk = q.isEmpty() ||
                    place.nameBn.lowercase().contains(q) ||
                    place.nameEn.lowercase().contains(q) ||
                    place.areaBn.lowercase().contains(q) ||
                    place.areaEn.lowercase().contains(q) ||
                    place.addressBn.lowercase().contains(q) ||
                    place.addressEn.lowercase().contains(q) ||
                    place.category.labelBn.lowercase().contains(q) ||
                    place.category.labelEn.lowercase().contains(q) ||
                    place.descriptionBn.lowercase().contains(q) ||
                    place.descriptionEn.lowercase().contains(q) ||
                    place.facilitiesBn.any { it.lowercase().contains(q) } ||
                    place.facilitiesEn.any { it.lowercase().contains(q) } ||
                    place.menuItems.any {
                        it.nameBn.lowercase().contains(q) ||
                            it.nameEn.lowercase().contains(q) ||
                            it.descBn.lowercase().contains(q) ||
                            it.descEn.lowercase().contains(q)
                    }
                catOk && areaOk && queryOk
            }
            return when (filter.sortOption) {
                SortOption.POPULAR -> matches.sortedByDescending { it.reviewCount + if (it.isFeatured) 150 else 0 }
                SortOption.RATING -> matches.sortedByDescending { it.rating }
                SortOption.DISTANCE -> matches.sortedBy { it.distanceKm }
                SortOption.NAME -> matches.sortedBy { it.name(language) }
            }
        }

    fun universalSearch(rawQuery: String): List<UniversalSearchHit> {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val lang = language
        val hits = mutableListOf<UniversalSearchHit>()

        // 1. Places & Menus
        places.forEach { p ->
            val blob = listOf(
                p.nameBn, p.nameEn, p.category.labelBn, p.category.labelEn,
                p.areaBn, p.areaEn, p.addressBn, p.addressEn,
                p.descriptionBn, p.descriptionEn, p.priceRangeBn, p.priceRangeEn,
                p.openingHoursBn, p.openingHoursEn, p.phonePlaceholder,
                p.ambienceNoteBn, p.ambienceNoteEn,
                p.facilitiesBn.joinToString(" "), p.facilitiesEn.joinToString(" ")
            ).joinToString(" ").lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "place_${p.id}",
                        type = SearchResultType.PLACE,
                        title = p.name(lang),
                        subtitle = "${p.category.label(lang)} • ${p.area(lang)}",
                        snippet = p.description(lang),
                        targetId = p.id
                    )
                )
            }
            p.menuItems.forEach { m ->
                val mBlob = "${m.nameBn} ${m.nameEn} ${m.descBn} ${m.descEn} ${m.priceBdt}".lowercase()
                if (mBlob.contains(q)) {
                    hits.add(
                        UniversalSearchHit(
                            id = "menu_${p.id}_${m.id}",
                            type = SearchResultType.MENU,
                            title = "${m.name(lang)} — ৳${m.priceBdt}",
                            subtitle = p.name(lang),
                            snippet = m.desc(lang),
                            targetId = p.id
                        )
                    )
                }
            }
        }

        // 2. Offers & Coupons
        offers.forEach { o ->
            val blob = listOf(
                o.titleBn, o.titleEn, o.businessNameBn, o.businessNameEn,
                o.descriptionBn, o.descriptionEn, o.termsBn, o.termsEn,
                o.discountLabelBn, o.discountLabelEn, o.code, o.validUntilBn, o.validUntilEn
            ).joinToString(" ").lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "offer_${o.id}",
                        type = SearchResultType.OFFER,
                        title = o.title(lang),
                        subtitle = "${o.discountLabel(lang)} • ${o.code}",
                        snippet = o.businessName(lang),
                        targetId = o.placeId
                    )
                )
            }
        }

        // 3. Events
        events.forEach { e ->
            val blob = listOf(
                e.titleBn, e.titleEn, e.categoryBn, e.categoryEn,
                e.dateBn, e.dateEn, e.timeBn, e.timeEn, e.venueBn, e.venueEn,
                e.organizerBn, e.organizerEn, e.descriptionBn, e.descriptionEn, e.contactNote
            ).joinToString(" ").lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "event_${e.id}",
                        type = SearchResultType.EVENT,
                        title = e.title(lang),
                        subtitle = "${e.date(lang)} • ${e.venue(lang)}",
                        snippet = e.description(lang),
                        targetId = "offers_tab"
                    )
                )
            }
        }

        // 4. Weekend Plans
        weekendPlans.forEach { pl ->
            val stopsBlob = pl.stops.joinToString(" ") {
                "${it.timeLabelBn} ${it.timeLabelEn} ${it.noteBn} ${it.noteEn}"
            }
            val blob = listOf(
                pl.titleBn, pl.titleEn, pl.subtitleBn, pl.subtitleEn,
                pl.audienceTagBn, pl.audienceTagEn, pl.budgetBn, pl.budgetEn, stopsBlob
            ).joinToString(" ").lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "plan_${pl.id}",
                        type = SearchResultType.PLAN,
                        title = pl.title(lang),
                        subtitle = "${pl.audienceTag(lang)} • ${pl.budget(lang)}",
                        snippet = pl.subtitle(lang),
                        targetId = "planner"
                    )
                )
            }
        }

        // 5. Reviews
        allReviews.forEach { r ->
            val place = places.find { it.id == r.placeId } ?: return@forEach
            val blob = "${r.authorName} ${r.comment} ${r.rating} ${place.nameBn} ${place.nameEn}".lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "rev_${r.id}",
                        type = SearchResultType.REVIEW,
                        title = "${r.authorName} (${r.rating}★)",
                        subtitle = place.name(lang),
                        snippet = r.comment,
                        targetId = r.placeId
                    )
                )
            }
        }

        // 6. Notifications
        notifications.forEach { n ->
            val blob = "${n.titleBn} ${n.titleEn} ${n.bodyBn} ${n.bodyEn}".lowercase()
            if (blob.contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "notif_${n.id}",
                        type = SearchResultType.NOTIFICATION,
                        title = n.title(lang),
                        subtitle = n.time(lang),
                        snippet = n.body(lang),
                        targetId = "notifications"
                    )
                )
            }
        }

        // 7. Feature & Settings Shortcuts
        val shortcuts = listOf(
            Triple("dark night theme ডে নাইট ডার্ক থিম", "ডে / নাইট মোড", "Day / Night Mode") to "profile",
            Triple("language bengali english বাংলা ইংরেজি ভাষা", "ভাষা সেটিংস (বাংলা/English)", "Language (Bengali/English)") to "profile",
            Triple("offer coupon discount অফার কুপন ছাড়", "অফার ও কুপন ওয়ালেট", "Offers & Coupon Wallet") to "offers_tab",
            Triple("weekend plan itinerary উইকএন্ড প্ল্যান ভ্রমণ", "উইকএন্ড প্ল্যানার", "Weekend Planner") to "planner",
            Triple("business register submit ব্যবসা নিবন্ধন", "ব্যবসা নিবন্ধন", "Register Business") to "register_business",
            Triple("new place submit নতুন স্থান প্রস্তাব", "নতুন স্থান প্রস্তাব", "Submit New Place") to "submit_place",
            Triple("notification alert নোটিফিকেশন", "নোটিফিকেশন", "Notifications") to "notifications",
            Triple("saved favorite bookmark সেভড পছন্দ", "সেভড তালিকা", "Saved Bookmarks") to "saved_tab",
            Triple("about help faq privacy সম্পর্কে সহায়তা", "সম্পর্কে ও সহায়তা", "About & Help") to "about_help",
        )
        shortcuts.forEach { (triple, target) ->
            if (triple.first.lowercase().contains(q)) {
                hits.add(
                    UniversalSearchHit(
                        id = "feat_$target",
                        type = SearchResultType.FEATURE,
                        title = if (lang == AppLanguage.BN) triple.second else triple.third,
                        subtitle = if (lang == AppLanguage.BN) "দ্রুত শর্টকাট" else "Quick shortcut",
                        snippet = "",
                        targetId = target
                    )
                )
            }
        }
        if (!isSignedIn && "login sign in google pro super admin লগইন সাইন ইন প্রো সুপার অ্যাডমিন".contains(q)) {
            hits.add(
                UniversalSearchHit(
                    id = "feat_pro_auth",
                    type = SearchResultType.FEATURE,
                    title = if (lang == AppLanguage.BN) "প্রো ও সুপার ইউজার সাইন ইন" else "Pro & Super User Sign In",
                    subtitle = if (lang == AppLanguage.BN) "ঐচ্ছিক Google সাইন ইন" else "Optional Google Sign-In",
                    snippet = if (lang == AppLanguage.BN) "ক্লাউড সিঙ্ক ও অ্যাডমিন অ্যাক্সেসের জন্য" else "For cloud sync and admin access",
                    targetId = "pro_auth"
                )
            )
        }
        if (isSuperAdmin && "super admin panel সুপার অ্যাডমিন".contains(q)) {
            hits.add(
                UniversalSearchHit(
                    id = "feat_admin",
                    type = SearchResultType.FEATURE,
                    title = if (lang == AppLanguage.BN) "সুপার অ্যাডমিন প্যানেল" else "Super Admin Panel",
                    subtitle = currentUserEmail,
                    snippet = if (lang == AppLanguage.BN) "যেকোনো তথ্য মডিফাই / শো / হাইড করুন" else "Modify, show, or hide any app data",
                    targetId = "super_admin"
                )
            )
        }
        return hits
    }
}

private data class CloudSnapshot(
    val overrides: Map<String, ContentOverrideDoc> = emptyMap(),
    val appSettings: AppSettingsDoc = AppSettingsDoc(),
    val submissions: List<SubmissionDoc> = emptyList(),
    val cloudError: String? = null
)

class RajshahiViewModel(
    appContext: Context,
    private val firestoreRepo: RajshahiFirestoreRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isSuperAdmin: Boolean,
) : ViewModel() {
    private val repo = UserPreferencesRepository(appContext.applicationContext)
    private val filterFlow = MutableStateFlow(ExploreFilterState())
    private val draftsFlow = MutableStateFlow<List<BusinessDraftSubmission>>(emptyList())
    private val overridesFlow = MutableStateFlow<Map<String, ContentOverrideDoc>>(emptyMap())
    private val settingsFlow = MutableStateFlow(AppSettingsDoc())
    private val submissionsFlow = MutableStateFlow<List<SubmissionDoc>>(emptyList())
    private val cloudErrorFlow = MutableStateFlow<String?>(null)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        if (currentUserId.isNotBlank()) {
            observeCloudData()
        }
    }

    private fun observeCloudData() {
        viewModelScope.launch {
            firestoreRepo.observeContentOverrides(isSuperAdmin)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    cloudErrorFlow.value = (fsError ?: error).message
                }
                .collect { docs ->
                    overridesFlow.value = docs.associateBy { it.id }
                    cloudErrorFlow.value = null
                }
        }
        viewModelScope.launch {
            firestoreRepo.observeAppSettings()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                }
                .collect { doc ->
                    if (doc != null) settingsFlow.value = doc
                }
        }
        viewModelScope.launch {
            firestoreRepo.observeSubmissions(isSuperAdmin)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                }
                .collect { list ->
                    submissionsFlow.value = list
                }
        }
    }

    private val cloudFlow = combine(
        overridesFlow,
        settingsFlow,
        submissionsFlow,
        cloudErrorFlow
    ) { overrides, settings, submissions, err ->
        CloudSnapshot(overrides, settings, submissions, err)
    }

    val uiState: StateFlow<RajshahiUiState> = combine(
        repo.prefsFlow,
        filterFlow,
        draftsFlow,
        cloudFlow
    ) { prefs, filter, drafts, cloud ->
        val overrides = cloud.overrides
        val hiddenIds = overrides.filterValues { !it.visible }.keys

        val mergedPlaces = mergePlaces(overrides, isSuperAdmin)
        val mergedOffers = mergeOffers(overrides, isSuperAdmin)
        val mergedEvents = mergeEvents(overrides, isSuperAdmin)
        val mergedPlans = mergePlans(overrides, isSuperAdmin)

        RajshahiUiState(
            currentUserEmail = currentUserEmail,
            isSuperAdmin = isSuperAdmin,
            prefs = prefs,
            filter = filter,
            overrides = overrides,
            appSettings = cloud.appSettings,
            submissions = cloud.submissions,
            places = mergedPlaces,
            offers = mergedOffers,
            events = mergedEvents,
            weekendPlans = mergedPlans,
            hiddenIds = hiddenIds,
            draftSubmissions = drafts,
            cloudError = cloud.cloudError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RajshahiUiState(
            currentUserEmail = currentUserEmail,
            isSuperAdmin = isSuperAdmin
        )
    )

    private fun mergePlaces(
        overrides: Map<String, ContentOverrideDoc>,
        includeHidden: Boolean
    ): List<Place> {
        val base = RajshahiSampleData.places.mapNotNull { p ->
            val ov = overrides[p.id]
            if (ov != null && !ov.visible && !includeHidden) return@mapNotNull null
            if (ov == null) p else p.copy(
                nameBn = ov.titleBn.ifBlank { p.nameBn },
                nameEn = ov.titleEn.ifBlank { p.nameEn },
                descriptionBn = ov.descBn.ifBlank { p.descriptionBn },
                descriptionEn = ov.descEn.ifBlank { p.descriptionEn },
                areaBn = ov.subtitleBn.ifBlank { p.areaBn },
                areaEn = ov.subtitleEn.ifBlank { p.areaEn },
                addressBn = ov.addressBn.ifBlank { p.addressBn },
                addressEn = ov.addressEn.ifBlank { p.addressEn },
                priceRangeBn = ov.metaBn.ifBlank { p.priceRangeBn },
                priceRangeEn = ov.metaEn.ifBlank { p.priceRangeEn },
                openingHoursBn = ov.hoursBn.ifBlank { p.openingHoursBn },
                openingHoursEn = ov.hoursEn.ifBlank { p.openingHoursEn },
                phonePlaceholder = ov.contact.ifBlank { p.phonePlaceholder },
            )
        }
        val custom = overrides.values
            .filter { it.isCustom && it.itemType == CatalogItemType.PLACE.name && (it.visible || includeHidden) }
            .map { ov ->
                val cat = PlaceCategory.entries.firstOrNull { it.id == ov.categoryId } ?: PlaceCategory.ATTRACTIONS
                Place(
                    id = ov.id,
                    nameBn = ov.titleBn.ifBlank { ov.titleEn },
                    nameEn = ov.titleEn.ifBlank { ov.titleBn },
                    category = cat,
                    areaBn = ov.subtitleBn.ifBlank { "রাজশাহী" },
                    areaEn = ov.subtitleEn.ifBlank { "Rajshahi" },
                    addressBn = ov.addressBn.ifBlank { "রাজশাহী শহর" },
                    addressEn = ov.addressEn.ifBlank { "Rajshahi City" },
                    descriptionBn = ov.descBn,
                    descriptionEn = ov.descEn,
                    rating = 5.0,
                    reviewCount = 0,
                    priceRangeBn = ov.metaBn.ifBlank { "তথ্য দেখুন" },
                    priceRangeEn = ov.metaEn.ifBlank { "See details" },
                    openingHoursBn = ov.hoursBn,
                    openingHoursEn = ov.hoursEn,
                    phonePlaceholder = ov.contact,
                    latitude = 24.3660,
                    longitude = 88.6000,
                    heroImage = R.drawable.img_padma_hero,
                    gallery = listOf(R.drawable.img_padma_hero),
                    facilitiesBn = emptyList(),
                    facilitiesEn = emptyList(),
                    isVerified = true,
                    isFeatured = true,
                    isSampleRecord = false,
                )
            }
        return custom + base
    }

    private fun mergeOffers(
        overrides: Map<String, ContentOverrideDoc>,
        includeHidden: Boolean
    ): List<Offer> {
        val base = RajshahiSampleData.offers.mapNotNull { o ->
            val ov = overrides[o.id]
            if (ov != null && !ov.visible && !includeHidden) return@mapNotNull null
            if (ov == null) o else o.copy(
                titleBn = ov.titleBn.ifBlank { o.titleBn },
                titleEn = ov.titleEn.ifBlank { o.titleEn },
                descriptionBn = ov.descBn.ifBlank { o.descriptionBn },
                descriptionEn = ov.descEn.ifBlank { o.descriptionEn },
                businessNameBn = ov.subtitleBn.ifBlank { o.businessNameBn },
                businessNameEn = ov.subtitleEn.ifBlank { o.businessNameEn },
                discountLabelBn = ov.metaBn.ifBlank { o.discountLabelBn },
                discountLabelEn = ov.metaEn.ifBlank { o.discountLabelEn },
                validUntilBn = ov.hoursBn.ifBlank { o.validUntilBn },
                validUntilEn = ov.hoursEn.ifBlank { o.validUntilEn },
                code = ov.contact.ifBlank { o.code },
            )
        }
        val custom = overrides.values
            .filter { it.isCustom && it.itemType == CatalogItemType.OFFER.name && (it.visible || includeHidden) }
            .map { ov ->
                Offer(
                    id = ov.id,
                    placeId = "padma_garden",
                    businessNameBn = ov.subtitleBn.ifBlank { "রাজশাহী" },
                    businessNameEn = ov.subtitleEn.ifBlank { "Rajshahi" },
                    titleBn = ov.titleBn.ifBlank { ov.titleEn },
                    titleEn = ov.titleEn.ifBlank { ov.titleBn },
                    descriptionBn = ov.descBn,
                    descriptionEn = ov.descEn,
                    termsBn = ov.addressBn.ifBlank { "শর্তাবলি প্রযোজ্য" },
                    termsEn = ov.addressEn.ifBlank { "Terms apply" },
                    discountLabelBn = ov.metaBn.ifBlank { "অফার" },
                    discountLabelEn = ov.metaEn.ifBlank { "DEAL" },
                    code = ov.contact.ifBlank { "RVDEAL" },
                    validUntilBn = ov.hoursBn,
                    validUntilEn = ov.hoursEn,
                    imageRes = R.drawable.img_rajshahi_dining,
                    isSample = false
                )
            }
        return custom + base
    }

    private fun mergeEvents(
        overrides: Map<String, ContentOverrideDoc>,
        includeHidden: Boolean
    ): List<LocalEvent> {
        val base = RajshahiSampleData.events.mapNotNull { e ->
            val ov = overrides[e.id]
            if (ov != null && !ov.visible && !includeHidden) return@mapNotNull null
            if (ov == null) e else e.copy(
                titleBn = ov.titleBn.ifBlank { e.titleBn },
                titleEn = ov.titleEn.ifBlank { e.titleEn },
                descriptionBn = ov.descBn.ifBlank { e.descriptionBn },
                descriptionEn = ov.descEn.ifBlank { e.descriptionEn },
                venueBn = ov.subtitleBn.ifBlank { e.venueBn },
                venueEn = ov.subtitleEn.ifBlank { e.venueEn },
                organizerBn = ov.addressBn.ifBlank { e.organizerBn },
                organizerEn = ov.addressEn.ifBlank { e.organizerEn },
                dateBn = ov.hoursBn.ifBlank { e.dateBn },
                dateEn = ov.hoursEn.ifBlank { e.dateEn },
                contactNote = ov.contact.ifBlank { e.contactNote },
            )
        }
        val custom = overrides.values
            .filter { it.isCustom && it.itemType == CatalogItemType.EVENT.name && (it.visible || includeHidden) }
            .map { ov ->
                LocalEvent(
                    id = ov.id,
                    titleBn = ov.titleBn.ifBlank { ov.titleEn },
                    titleEn = ov.titleEn.ifBlank { ov.titleBn },
                    categoryBn = ov.metaBn.ifBlank { "ইভেন্ট" },
                    categoryEn = ov.metaEn.ifBlank { "Event" },
                    dateBn = ov.hoursBn,
                    dateEn = ov.hoursEn,
                    timeBn = "",
                    timeEn = "",
                    venueBn = ov.subtitleBn,
                    venueEn = ov.subtitleEn,
                    organizerBn = ov.addressBn,
                    organizerEn = ov.addressEn,
                    descriptionBn = ov.descBn,
                    descriptionEn = ov.descEn,
                    contactNote = ov.contact,
                    imageRes = R.drawable.img_heritage_museum
                )
            }
        return custom + base
    }

    private fun mergePlans(
        overrides: Map<String, ContentOverrideDoc>,
        includeHidden: Boolean
    ): List<WeekendPlan> {
        return RajshahiSampleData.weekendPlans.mapNotNull { pl ->
            val ov = overrides[pl.id]
            if (ov != null && !ov.visible && !includeHidden) return@mapNotNull null
            if (ov == null) pl else pl.copy(
                titleBn = ov.titleBn.ifBlank { pl.titleBn },
                titleEn = ov.titleEn.ifBlank { pl.titleEn },
                subtitleBn = ov.descBn.ifBlank { pl.subtitleBn },
                subtitleEn = ov.descEn.ifBlank { pl.subtitleEn },
                audienceTagBn = ov.subtitleBn.ifBlank { pl.audienceTagBn },
                audienceTagEn = ov.subtitleEn.ifBlank { pl.audienceTagEn },
                budgetBn = ov.metaBn.ifBlank { pl.budgetBn },
                budgetEn = ov.metaEn.ifBlank { pl.budgetEn },
            )
        }
    }

    // --- User Preferences & Cloud Sync ---
    private fun syncProfileToCloud() {
        if (currentUserId.isBlank()) return
        val state = uiState.value
        viewModelScope.launch {
            firestoreRepo.syncUserProfile(
                displayName = state.prefs.guestName,
                language = state.prefs.language.name,
                themeMode = state.prefs.themeMode.name,
                notificationsEnabled = state.prefs.notificationsEnabled,
                favorites = state.prefs.favoritePlaceIds,
                savedCoupons = state.prefs.savedCouponIds,
                usedCoupons = state.prefs.usedCouponIds,
                savedPlans = state.prefs.savedPlanIds
            )
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repo.setLanguage(language)
            syncProfileToCloud()
        }
    }

    fun toggleLanguage() {
        setLanguage(if (uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repo.setThemeMode(mode)
            syncProfileToCloud()
        }
    }

    fun toggleDayNight() {
        val next = if (uiState.value.prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setNotificationsEnabled(enabled)
            syncProfileToCloud()
        }
    }

    fun updateGuestName(name: String) {
        viewModelScope.launch {
            repo.setGuestName(name)
            syncProfileToCloud()
        }
    }

    fun toggleFavorite(placeId: String) {
        viewModelScope.launch {
            repo.toggleFavorite(placeId)
            syncProfileToCloud()
        }
    }

    fun saveCoupon(offerId: String) {
        viewModelScope.launch {
            repo.saveCoupon(offerId)
            syncProfileToCloud()
        }
    }

    fun markCouponUsed(offerId: String) {
        viewModelScope.launch {
            repo.markCouponUsed(offerId)
            syncProfileToCloud()
        }
    }

    fun toggleSavedPlan(planId: String) {
        viewModelScope.launch {
            repo.toggleSavedPlan(planId)
            syncProfileToCloud()
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repo.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repo.markAllNotificationsRead(uiState.value.notifications.map { it.id })
        }
    }

    fun updateSearchQuery(query: String) {
        filterFlow.value = filterFlow.value.copy(query = query)
    }

    fun commitSearch(query: String) {
        filterFlow.value = filterFlow.value.copy(query = query)
        viewModelScope.launch { repo.addRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repo.clearRecentSearches() }
    }

    fun selectCategory(category: PlaceCategory?) {
        filterFlow.value = filterFlow.value.copy(selectedCategory = category)
    }

    fun selectArea(index: Int) {
        filterFlow.value = filterFlow.value.copy(selectedAreaIndex = index)
    }

    fun selectSort(sortOption: SortOption) {
        filterFlow.value = filterFlow.value.copy(sortOption = sortOption)
    }

    fun setMapMode(mapMode: Boolean) {
        filterFlow.value = filterFlow.value.copy(isMapMode = mapMode)
    }

    fun resetFilters() {
        filterFlow.value = ExploreFilterState(isMapMode = filterFlow.value.isMapMode)
    }

    fun saveReview(placeId: String, rating: Int, comment: String, existingId: String? = null) {
        val state = uiState.value
        val author = state.prefs.guestName.ifBlank {
            if (state.language == AppLanguage.BN) "অতিথি ভ্রমণকারী" else "Guest Explorer"
        }
        val dateLabel = if (state.language == AppLanguage.BN) "এইমাত্র" else "Just now"
        val review = UserReview(
            id = existingId ?: "user_rev_${UUID.randomUUID()}",
            placeId = placeId,
            authorName = author,
            rating = rating.coerceIn(1, 5),
            comment = comment.trim(),
            dateLabel = dateLabel,
            isMine = true
        )
        viewModelScope.launch { repo.upsertReview(review) }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch { repo.deleteReview(reviewId) }
    }

    fun submitToCloud(kind: SubmissionKind, name: String, category: PlaceCategory, area: String, phone: String, desc: String) {
        if (currentUserId.isBlank()) {
            val bn = uiState.value.language == AppLanguage.BN
            _toastMessage.tryEmit(
                if (bn) "ক্লাউডে জমা দিতে Google দিয়ে সাইন ইন করুন।"
                else "Please sign in with Google to submit to the cloud."
            )
            return
        }
        viewModelScope.launch {
            val result = firestoreRepo.createSubmission(kind, name, category.id, area, phone, desc)
            if (result.isSuccess) {
                draftsFlow.value = listOf(
                    BusinessDraftSubmission(name.trim(), category, area.trim(), phone.trim(), "PENDING")
                ) + draftsFlow.value
                _toastMessage.tryEmit(
                    if (uiState.value.language == AppLanguage.BN) "সফলভাবে জমা দেওয়া হয়েছে!" else "Submitted for review!"
                )
            } else {
                _toastMessage.tryEmit(
                    result.exceptionOrNull()?.localizedMessage ?: "Submission failed"
                )
            }
        }
    }

    // --- Super Admin Actions (enforced server-side by firestore.rules) ---
    fun adminToggleVisibility(itemId: String, itemType: CatalogItemType, currentlyVisible: Boolean) {
        if (!isSuperAdmin) return
        val existing = overridesFlow.value[itemId]
        val nextVisible = !currentlyVisible
        viewModelScope.launch {
            val result = firestoreRepo.toggleContentVisibility(
                docId = itemId,
                itemType = itemType,
                visible = nextVisible,
                isExisting = existing != null,
                isCustom = existing?.isCustom ?: false
            )
            if (result.isSuccess) {
                val bn = uiState.value.language == AppLanguage.BN
                _toastMessage.tryEmit(
                    if (nextVisible) (if (bn) "আইটেমটি এখন দেখানো হচ্ছে" else "Item is now visible")
                    else (if (bn) "আইটেমটি লুকানো হয়েছে" else "Item is now hidden")
                )
            } else {
                _toastMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Permission denied")
            }
        }
    }

    fun adminSaveOverride(docId: String, doc: ContentOverrideDoc) {
        if (!isSuperAdmin) return
        val isExisting = overridesFlow.value.containsKey(docId)
        viewModelScope.launch {
            val result = firestoreRepo.upsertContentOverride(docId, doc, isExisting)
            if (result.isSuccess) {
                val bn = uiState.value.language == AppLanguage.BN
                _toastMessage.tryEmit(if (bn) "তথ্য সফলভাবে আপডেট হয়েছে" else "Saved successfully")
            } else {
                _toastMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Save failed")
            }
        }
    }

    fun adminResetOverride(docId: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val result = firestoreRepo.deleteContentOverride(docId)
            if (result.isSuccess) {
                val bn = uiState.value.language == AppLanguage.BN
                _toastMessage.tryEmit(if (bn) "মূল তথ্যে ফিরিয়ে আনা হয়েছে" else "Restored default")
            }
        }
    }

    fun adminUpdateAppSettings(
        showSampleBanner: Boolean,
        showSponsored: Boolean,
        announcementBn: String,
        announcementEn: String
    ) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val result = firestoreRepo.updateAppSettings(showSampleBanner, showSponsored, announcementBn, announcementEn)
            if (result.isSuccess) {
                val bn = uiState.value.language == AppLanguage.BN
                _toastMessage.tryEmit(if (bn) "অ্যাপ সেটিংস আপডেট হয়েছে" else "App settings saved")
            }
        }
    }

    fun adminUpdateSubmissionStatus(submissionId: String, status: SubmissionStatus) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val result = firestoreRepo.updateSubmissionStatus(submissionId, status)
            if (result.isSuccess) {
                _toastMessage.tryEmit("Status: ${status.name}")
            }
        }
    }

    companion object {
        fun factory(
            appContext: Context,
            firestoreRepo: RajshahiFirestoreRepository,
            currentUserId: String,
            currentUserEmail: String,
            isSuperAdmin: Boolean
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RajshahiViewModel(
                    appContext = appContext.applicationContext,
                    firestoreRepo = firestoreRepo,
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    isSuperAdmin = isSuperAdmin
                ) as T
            }
        }
    }
}
