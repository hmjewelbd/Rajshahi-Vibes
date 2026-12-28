package com.example.data.model

import androidx.annotation.DrawableRes

enum class AppLanguage {
    BN, EN
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class PlaceCategory(
    val id: String,
    val labelBn: String,
    val labelEn: String
) {
    FOOD_DINING("food_dining", "খাবার ও ডাইনিং", "Food & Dining"),
    CAFE("cafe", "ক্যাফে", "Cafe"),
    RESTAURANT("restaurant", "রেস্টুরেন্ট", "Restaurant"),
    HANGOUT("hangout", "আড্ডা", "Hangout"),
    ATTRACTIONS("attractions", "দর্শনীয় স্থান", "Attractions"),
    ENTERTAINMENT("entertainment", "বিনোদন", "Entertainment"),
    SHOPPING("shopping", "শপিং", "Shopping"),
    FAMILY_TIME("family_time", "ফ্যামিলি টাইম", "Family Time"),
    PHOTOGRAPHY("photography", "ফটোগ্রাফি", "Photography"),
    HOTELS_STAY("hotels_stay", "হোটেল ও থাকা", "Hotels & Stay");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn
}

data class MenuItem(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val descBn: String,
    val descEn: String,
    val priceBdt: Int,
    @DrawableRes val imageRes: Int,
    val isPopular: Boolean = false
) {
    fun name(lang: AppLanguage) = if (lang == AppLanguage.BN) nameBn else nameEn
    fun desc(lang: AppLanguage) = if (lang == AppLanguage.BN) descBn else descEn
}

data class Place(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val category: PlaceCategory,
    val areaBn: String,
    val areaEn: String,
    val addressBn: String,
    val addressEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val rating: Double,
    val reviewCount: Int,
    val priceRangeBn: String,
    val priceRangeEn: String,
    val openingHoursBn: String,
    val openingHoursEn: String,
    val phonePlaceholder: String,
    val latitude: Double,
    val longitude: Double,
    @DrawableRes val heroImage: Int,
    @DrawableRes val gallery: List<Int>,
    val facilitiesBn: List<String>,
    val facilitiesEn: List<String>,
    val isVerified: Boolean = false,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isSponsored: Boolean = false,
    val isSampleRecord: Boolean = true,
    val distanceKm: Double = 1.8,
    val menuItems: List<MenuItem> = emptyList(),
    val ambienceNoteBn: String = "",
    val ambienceNoteEn: String = ""
) {
    fun name(lang: AppLanguage) = if (lang == AppLanguage.BN) nameBn else nameEn
    fun area(lang: AppLanguage) = if (lang == AppLanguage.BN) areaBn else areaEn
    fun address(lang: AppLanguage) = if (lang == AppLanguage.BN) addressBn else addressEn
    fun description(lang: AppLanguage) = if (lang == AppLanguage.BN) descriptionBn else descriptionEn
    fun priceRange(lang: AppLanguage) = if (lang == AppLanguage.BN) priceRangeBn else priceRangeEn
    fun openingHours(lang: AppLanguage) = if (lang == AppLanguage.BN) openingHoursBn else openingHoursEn
    fun facilities(lang: AppLanguage) = if (lang == AppLanguage.BN) facilitiesBn else facilitiesEn
    fun ambience(lang: AppLanguage) = if (lang == AppLanguage.BN) ambienceNoteBn else ambienceNoteEn
}

data class Offer(
    val id: String,
    val placeId: String,
    val businessNameBn: String,
    val businessNameEn: String,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val termsBn: String,
    val termsEn: String,
    val discountLabelBn: String,
    val discountLabelEn: String,
    val code: String,
    val validUntilBn: String,
    val validUntilEn: String,
    @DrawableRes val imageRes: Int,
    val isFeatured: Boolean = false,
    val isExpired: Boolean = false,
    val isSample: Boolean = true
) {
    fun businessName(lang: AppLanguage) = if (lang == AppLanguage.BN) businessNameBn else businessNameEn
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BN) titleBn else titleEn
    fun description(lang: AppLanguage) = if (lang == AppLanguage.BN) descriptionBn else descriptionEn
    fun terms(lang: AppLanguage) = if (lang == AppLanguage.BN) termsBn else termsEn
    fun discountLabel(lang: AppLanguage) = if (lang == AppLanguage.BN) discountLabelBn else discountLabelEn
    fun validUntil(lang: AppLanguage) = if (lang == AppLanguage.BN) validUntilBn else validUntilEn
}

enum class CouponStatus {
    SAVED, USED, EXPIRED
}

data class LocalEvent(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val categoryBn: String,
    val categoryEn: String,
    val dateBn: String,
    val dateEn: String,
    val timeBn: String,
    val timeEn: String,
    val venueBn: String,
    val venueEn: String,
    val organizerBn: String,
    val organizerEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val contactNote: String,
    @DrawableRes val imageRes: Int
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BN) titleBn else titleEn
    fun category(lang: AppLanguage) = if (lang == AppLanguage.BN) categoryBn else categoryEn
    fun date(lang: AppLanguage) = if (lang == AppLanguage.BN) dateBn else dateEn
    fun time(lang: AppLanguage) = if (lang == AppLanguage.BN) timeBn else timeEn
    fun venue(lang: AppLanguage) = if (lang == AppLanguage.BN) venueBn else venueEn
    fun organizer(lang: AppLanguage) = if (lang == AppLanguage.BN) organizerBn else organizerEn
    fun description(lang: AppLanguage) = if (lang == AppLanguage.BN) descriptionBn else descriptionEn
}

data class UserReview(
    val id: String,
    val placeId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String,
    val isMine: Boolean = false
)

data class AppNotification(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val timeBn: String,
    val timeEn: String,
    val type: String
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BN) titleBn else titleEn
    fun body(lang: AppLanguage) = if (lang == AppLanguage.BN) bodyBn else bodyEn
    fun time(lang: AppLanguage) = if (lang == AppLanguage.BN) timeBn else timeEn
}

data class PlanStop(
    val timeLabelBn: String,
    val timeLabelEn: String,
    val placeId: String,
    val noteBn: String,
    val noteEn: String
) {
    fun timeLabel(lang: AppLanguage) = if (lang == AppLanguage.BN) timeLabelBn else timeLabelEn
    fun note(lang: AppLanguage) = if (lang == AppLanguage.BN) noteBn else noteEn
}

data class WeekendPlan(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val durationDays: Int,
    val audienceTagBn: String,
    val audienceTagEn: String,
    val budgetBn: String,
    val budgetEn: String,
    @DrawableRes val coverImage: Int,
    val stops: List<PlanStop>
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BN) titleBn else titleEn
    fun subtitle(lang: AppLanguage) = if (lang == AppLanguage.BN) subtitleBn else subtitleEn
    fun audienceTag(lang: AppLanguage) = if (lang == AppLanguage.BN) audienceTagBn else audienceTagEn
    fun budget(lang: AppLanguage) = if (lang == AppLanguage.BN) budgetBn else budgetEn
}

enum class SortOption(val labelBn: String, val labelEn: String) {
    POPULAR("জনপ্রিয়", "Popular"),
    RATING("সেরা রেটিং", "Top Rated"),
    DISTANCE("কাছাকাছি", "Nearest"),
    NAME("নাম (ক-হ)", "Name (A-Z)");

    fun label(lang: AppLanguage) = if (lang == AppLanguage.BN) labelBn else labelEn
}

data class BusinessDraftSubmission(
    val name: String,
    val category: PlaceCategory,
    val area: String,
    val phone: String,
    val submittedAt: String
)
