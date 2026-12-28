package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserReview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rajshahi_vibes_prefs")

data class PersistedPrefs(
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val notificationsEnabled: Boolean = true,
    val guestName: String = "",
    val favoritePlaceIds: Set<String> = emptySet(),
    val savedCouponIds: Set<String> = emptySet(),
    val usedCouponIds: Set<String> = emptySet(),
    val savedPlanIds: Set<String> = emptySet(),
    val readNotificationIds: Set<String> = emptySet(),
    val recentSearches: List<String> = emptyList(),
    val userReviews: List<UserReview> = emptyList(),
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val GUEST_NAME = stringPreferencesKey("guest_name")
        val FAVORITES = stringSetPreferencesKey("favorite_place_ids")
        val SAVED_COUPONS = stringSetPreferencesKey("saved_coupon_ids")
        val USED_COUPONS = stringSetPreferencesKey("used_coupon_ids")
        val SAVED_PLANS = stringSetPreferencesKey("saved_plan_ids")
        val READ_NOTIFS = stringSetPreferencesKey("read_notif_ids")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches_joined")
        val USER_REVIEWS = stringPreferencesKey("user_reviews_encoded")
    }

    val prefsFlow: Flow<PersistedPrefs> = context.dataStore.data.map { prefs ->
        val lang = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.BN
        val theme = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.LIGHT
        val recent = prefs[Keys.RECENT_SEARCHES]
            ?.split("|||")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val reviews = prefs[Keys.USER_REVIEWS]
            ?.split("###")
            ?.mapNotNull { decodeReview(it) }
            ?: emptyList()

        PersistedPrefs(
            language = lang,
            themeMode = theme,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            guestName = prefs[Keys.GUEST_NAME] ?: "",
            favoritePlaceIds = prefs[Keys.FAVORITES] ?: emptySet(),
            savedCouponIds = prefs[Keys.SAVED_COUPONS] ?: setOf("off_1"),
            usedCouponIds = prefs[Keys.USED_COUPONS] ?: emptySet(),
            savedPlanIds = prefs[Keys.SAVED_PLANS] ?: setOf("plan_1day_classic"),
            readNotificationIds = prefs[Keys.READ_NOTIFS] ?: emptySet(),
            recentSearches = recent,
            userReviews = reviews,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setGuestName(name: String) {
        context.dataStore.edit { it[Keys.GUEST_NAME] = name.trim() }
    }

    suspend fun toggleFavorite(placeId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(placeId)) current.remove(placeId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun saveCoupon(offerId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_COUPONS]?.toMutableSet() ?: mutableSetOf("off_1")
            current.add(offerId)
            prefs[Keys.SAVED_COUPONS] = current
        }
    }

    suspend fun markCouponUsed(offerId: String) {
        context.dataStore.edit { prefs ->
            val saved = prefs[Keys.SAVED_COUPONS]?.toMutableSet() ?: mutableSetOf("off_1")
            saved.add(offerId)
            prefs[Keys.SAVED_COUPONS] = saved
            val used = prefs[Keys.USED_COUPONS]?.toMutableSet() ?: mutableSetOf()
            used.add(offerId)
            prefs[Keys.USED_COUPONS] = used
        }
    }

    suspend fun toggleSavedPlan(planId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_PLANS]?.toMutableSet() ?: mutableSetOf("plan_1day_classic")
            if (!current.add(planId)) current.remove(planId)
            prefs[Keys.SAVED_PLANS] = current
        }
    }

    suspend fun markNotificationRead(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS]?.toMutableSet() ?: mutableSetOf()
            current.add(id)
            prefs[Keys.READ_NOTIFS] = current
        }
    }

    suspend fun markAllNotificationsRead(ids: Collection<String>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS]?.toMutableSet() ?: mutableSetOf()
            current.addAll(ids)
            prefs[Keys.READ_NOTIFS] = current
        }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                ?.split("|||")
                ?.filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
                ?.toMutableList() ?: mutableListOf()
            current.add(0, clean)
            prefs[Keys.RECENT_SEARCHES] = current.take(8).joinToString("|||")
        }
    }

    suspend fun clearRecentSearches() {
        context.dataStore.edit { prefs -> prefs[Keys.RECENT_SEARCHES] = "" }
    }

    suspend fun upsertReview(review: UserReview) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.USER_REVIEWS]
                ?.split("###")
                ?.mapNotNull { decodeReview(it) }
                ?.toMutableList() ?: mutableListOf()
            val idx = current.indexOfFirst { it.id == review.id }
            if (idx >= 0) current[idx] = review else current.add(0, review)
            prefs[Keys.USER_REVIEWS] = current.joinToString("###") { encodeReview(it) }
        }
    }

    suspend fun deleteReview(reviewId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.USER_REVIEWS]
                ?.split("###")
                ?.mapNotNull { decodeReview(it) }
                ?.filter { it.id != reviewId }
                ?: emptyList()
            prefs[Keys.USER_REVIEWS] = current.joinToString("###") { encodeReview(it) }
        }
    }

    private fun encodeReview(r: UserReview): String {
        val safeAuthor = r.authorName.replace("::", " ").replace("###", " ")
        val safeComment = r.comment.replace("::", " ").replace("###", " ").replace("\n", " ")
        val safeDate = r.dateLabel.replace("::", " ").replace("###", " ")
        return listOf(r.id, r.placeId, safeAuthor, r.rating.toString(), safeComment, safeDate).joinToString("::")
    }

    private fun decodeReview(raw: String): UserReview? {
        if (raw.isBlank()) return null
        val parts = raw.split("::")
        if (parts.size < 6) return null
        val rating = parts[3].toIntOrNull() ?: return null
        return UserReview(
            id = parts[0],
            placeId = parts[1],
            authorName = parts[2],
            rating = rating.coerceIn(1, 5),
            comment = parts[4],
            dateLabel = parts[5],
            isMine = true
        )
    }
}
