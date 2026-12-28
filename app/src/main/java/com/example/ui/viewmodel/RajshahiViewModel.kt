package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class ExploreFilterState(
    val query: String = "",
    val selectedCategory: PlaceCategory? = null,
    val selectedAreaIndex: Int = 0,
    val sortOption: SortOption = SortOption.POPULAR,
    val isMapMode: Boolean = false
)

data class RajshahiUiState(
    val prefs: PersistedPrefs = PersistedPrefs(),
    val filter: ExploreFilterState = ExploreFilterState(),
    val places: List<Place> = RajshahiSampleData.places,
    val offers: List<Offer> = RajshahiSampleData.offers,
    val events: List<LocalEvent> = RajshahiSampleData.events,
    val weekendPlans: List<WeekendPlan> = RajshahiSampleData.weekendPlans,
    val notifications: List<AppNotification> = RajshahiSampleData.notifications,
    val draftSubmissions: List<BusinessDraftSubmission> = emptyList(),
) {
    val language: AppLanguage get() = prefs.language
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
                    place.category.labelBn.lowercase().contains(q) ||
                    place.category.labelEn.lowercase().contains(q) ||
                    place.descriptionBn.lowercase().contains(q) ||
                    place.descriptionEn.lowercase().contains(q)
                catOk && areaOk && queryOk
            }
            return when (filter.sortOption) {
                SortOption.POPULAR -> matches.sortedByDescending { it.reviewCount + if (it.isFeatured) 150 else 0 }
                SortOption.RATING -> matches.sortedByDescending { it.rating }
                SortOption.DISTANCE -> matches.sortedBy { it.distanceKm }
                SortOption.NAME -> matches.sortedBy { it.name(language) }
            }
        }
}

class RajshahiViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = UserPreferencesRepository(application.applicationContext)
    private val filterFlow = MutableStateFlow(ExploreFilterState())
    private val draftsFlow = MutableStateFlow<List<BusinessDraftSubmission>>(emptyList())

    val uiState: StateFlow<RajshahiUiState> = combine(
        repo.prefsFlow,
        filterFlow,
        draftsFlow
    ) { prefs, filter, drafts ->
        RajshahiUiState(
            prefs = prefs,
            filter = filter,
            draftSubmissions = drafts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RajshahiUiState()
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repo.setLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (uiState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repo.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setNotificationsEnabled(enabled) }
    }

    fun updateGuestName(name: String) {
        viewModelScope.launch { repo.setGuestName(name) }
    }

    fun toggleFavorite(placeId: String) {
        viewModelScope.launch { repo.toggleFavorite(placeId) }
    }

    fun saveCoupon(offerId: String) {
        viewModelScope.launch { repo.saveCoupon(offerId) }
    }

    fun markCouponUsed(offerId: String) {
        viewModelScope.launch { repo.markCouponUsed(offerId) }
    }

    fun toggleSavedPlan(planId: String) {
        viewModelScope.launch { repo.toggleSavedPlan(planId) }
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

    fun addDraftSubmission(name: String, category: PlaceCategory, area: String, phone: String) {
        val entry = BusinessDraftSubmission(
            name = name.trim(),
            category = category,
            area = area.trim(),
            phone = phone.trim(),
            submittedAt = if (uiState.value.language == AppLanguage.BN) "সংরক্ষিত খসড়া" else "Saved Draft"
        )
        draftsFlow.value = listOf(entry) + draftsFlow.value
    }

    fun placeById(id: String): Place? = uiState.value.places.find { it.id == id }
    fun offerById(id: String): Offer? = uiState.value.offers.find { it.id == id }
}
