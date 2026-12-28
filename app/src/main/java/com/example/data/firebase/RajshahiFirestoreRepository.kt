package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RajshahiFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun isCurrentUserSuperAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    // --- 1. Content Overrides (Places, Offers, Events, Plans) ---
    fun observeContentOverrides(isSuperAdmin: Boolean): Flow<List<ContentOverrideDoc>> = flow {
        val uid = requireUserId()
        val path = "content_overrides"
        val query = if (isSuperAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("visible", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        ContentOverrideDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertContentOverride(docId: String, doc: ContentOverrideDoc, isExisting: Boolean): Result<Unit> {
        val safeId = docId.ifBlank { "custom_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val docPath = "content_overrides/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("content_overrides").document(safeId)
            val fields = mutableMapOf<String, Any>(
                "itemType" to doc.itemType,
                "visible" to doc.visible,
                "isCustom" to doc.isCustom,
                "categoryId" to doc.categoryId.take(40),
                "titleBn" to doc.titleBn.take(160),
                "titleEn" to doc.titleEn.take(160),
                "descBn" to doc.descBn.take(1200),
                "descEn" to doc.descEn.take(1200),
                "subtitleBn" to doc.subtitleBn.take(200),
                "subtitleEn" to doc.subtitleEn.take(200),
                "addressBn" to doc.addressBn.take(240),
                "addressEn" to doc.addressEn.take(240),
                "metaBn" to doc.metaBn.take(120),
                "metaEn" to doc.metaEn.take(120),
                "hoursBn" to doc.hoursBn.take(160),
                "hoursEn" to doc.hoursEn.take(160),
                "contact" to doc.contact.take(80),
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isExisting) {
                docRef.update(fields).await()
            } else {
                fields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleContentVisibility(
        docId: String,
        itemType: CatalogItemType,
        visible: Boolean,
        isExisting: Boolean,
        isCustom: Boolean = false
    ): Result<Unit> {
        val docPath = "content_overrides/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("content_overrides").document(docId)
            if (isExisting) {
                docRef.update(
                    mapOf(
                        "visible" to visible,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "itemType" to itemType.name,
                        "visible" to visible,
                        "isCustom" to isCustom,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteContentOverride(docId: String): Result<Unit> {
        val docPath = "content_overrides/$docId"
        return try {
            requireUserId()
            db.collection("content_overrides").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- 2. Global App Settings ---
    fun observeAppSettings(): Flow<AppSettingsDoc?> = flow {
        val uid = requireUserId()
        val path = "app_settings/global"
        emitAll(
            db.document(path).snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(AppSettingsDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateAppSettings(
        showSampleBanner: Boolean,
        showSponsored: Boolean,
        announcementBn: String,
        announcementEn: String
    ): Result<Unit> {
        val path = "app_settings/global"
        return try {
            val uid = requireUserId()
            db.document(path).set(
                mapOf(
                    "showSampleBanner" to showSampleBanner,
                    "showSponsored" to showSponsored,
                    "announcementBn" to announcementBn.take(300),
                    "announcementEn" to announcementEn.take(300),
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 3. User Profile Sync ---
    suspend fun syncUserProfile(
        displayName: String,
        language: String,
        themeMode: String,
        notificationsEnabled: Boolean,
        favorites: Set<String>,
        savedCoupons: Set<String>,
        usedCoupons: Set<String>,
        savedPlans: Set<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val ref = db.document(path)
            val snap = ref.get().await()
            val payload = mutableMapOf<String, Any>(
                "displayName" to displayName.take(80),
                "language" to language,
                "themeMode" to themeMode,
                "notificationsEnabled" to notificationsEnabled,
                "favoritePlaceIds" to favorites.take(100),
                "savedCouponIds" to savedCoupons.take(100),
                "usedCouponIds" to usedCoupons.take(100),
                "savedPlanIds" to savedPlans.take(50),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (snap.exists()) {
                ref.update(payload).await()
            } else {
                payload["userId"] = uid
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 4. Submissions (Business Registration & New Place Proposals) ---
    fun observeSubmissions(isSuperAdmin: Boolean): Flow<List<SubmissionDoc>> = flow {
        val uid = requireUserId()
        val path = "submissions"
        val query = if (isSuperAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("ownerUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        SubmissionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createSubmission(
        kind: SubmissionKind,
        name: String,
        categoryId: String,
        area: String,
        phone: String,
        description: String
    ): Result<Unit> {
        val subId = "sub_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "submissions/$subId"
        return try {
            val uid = requireUserId()
            db.document(path).set(
                mapOf(
                    "ownerUid" to uid,
                    "submissionType" to kind.name,
                    "name" to name.trim().take(120),
                    "categoryId" to categoryId.take(40),
                    "area" to area.trim().take(160),
                    "phone" to phone.trim().take(40),
                    "description" to description.trim().take(800),
                    "status" to SubmissionStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSubmissionStatus(submissionId: String, status: SubmissionStatus): Result<Unit> {
        val path = "submissions/$submissionId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
