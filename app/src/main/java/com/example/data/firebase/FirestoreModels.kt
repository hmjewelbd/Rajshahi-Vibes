package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SUPER_ADMIN_EMAIL = "hmjewelbd@gmail.com"

enum class CatalogItemType {
    PLACE, OFFER, EVENT, PLAN
}

enum class SubmissionKind {
    BUSINESS, PLACE
}

enum class SubmissionStatus {
    PENDING, APPROVED, HIDDEN, REJECTED
}

@Keep
@IgnoreExtraProperties
data class ContentOverrideDoc(
    @DocumentId val id: String = "",
    val itemType: String = CatalogItemType.PLACE.name,
    val visible: Boolean = true,
    val isCustom: Boolean = false,
    val categoryId: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val descBn: String = "",
    val descEn: String = "",
    val subtitleBn: String = "",
    val subtitleEn: String = "",
    val addressBn: String = "",
    val addressEn: String = "",
    val metaBn: String = "",
    val metaEn: String = "",
    val hoursBn: String = "",
    val hoursEn: String = "",
    val contact: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val language: String = "BN",
    val themeMode: String = "LIGHT",
    val notificationsEnabled: Boolean = true,
    val favoritePlaceIds: List<String> = emptyList(),
    val savedCouponIds: List<String> = emptyList(),
    val usedCouponIds: List<String> = emptyList(),
    val savedPlanIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserReviewFirestoreDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val placeId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val hidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SubmissionDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val submissionType: String = SubmissionKind.PLACE.name,
    val name: String = "",
    val categoryId: String = "restaurant",
    val area: String = "",
    val phone: String = "",
    val description: String = "",
    val status: String = SubmissionStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSettingsDoc(
    @DocumentId val id: String = "",
    val showSampleBanner: Boolean = true,
    val showSponsored: Boolean = true,
    val announcementBn: String = "",
    val announcementEn: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
