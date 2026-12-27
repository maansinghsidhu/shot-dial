package com.northfield.shotdial.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.shotdial.BuildConfig
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.ShotLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncStatus(
    val isFirebaseReady: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMillis: Long = 0L,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val prefsStore: UserPreferencesStore,
) {
    private val _status = MutableStateFlow(CloudSyncStatus())
    val status: StateFlow<CloudSyncStatus> = _status.asStateFlow()

    fun refreshAuthState() {
        val ready = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!ready) {
            _status.value = CloudSyncStatus(
                isFirebaseReady = false,
                statusMessage = "Local preview mode (Firebase config not active in this build).",
            )
            return
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        _status.value = _status.value.copy(
            isFirebaseReady = true,
            signedInEmail = user?.email,
            signedInUid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        val auth = tenantAuth()
            ?: return Result.failure(IllegalStateException("Firebase is not initialized in this build."))

        val webClientIdRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
        if (webClientId.isBlank()) {
            return Result.failure(
                IllegalStateException("Google OAuth web client ID is not configured for this build."),
            )
        }

        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val customCred = result.credential as? CustomCredential
                ?: error("Unsupported credential returned.")
            if (customCred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                error("Unexpected credential type: ${customCred.type}")
            }
            val googleToken = GoogleIdTokenCredential.createFrom(customCred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in succeeded without a user.")
            _status.value = _status.value.copy(
                isFirebaseReady = true,
                signedInEmail = user.email,
                signedInUid = user.uid,
                statusMessage = "Signed in as ${user.email ?: user.uid}",
            )
            user.email ?: user.uid
        }.onFailure { err ->
            _status.value = _status.value.copy(statusMessage = err.message ?: "Google Sign-In failed.")
        }
    }

    fun signOut() {
        tenantAuth()?.signOut()
        _status.value = _status.value.copy(
            signedInEmail = null,
            signedInUid = null,
            statusMessage = "Signed out of cloud vault.",
        )
    }

    suspend fun syncRecordsToFirestore(
        beans: List<CoffeeBean>,
        grinders: List<GrinderProfile>,
        shots: List<ShotLog>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Cloud sync requires Firebase configuration."))
        val user = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("Sign in with Google to sync to Cloud Vault."))
        val db = namedFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Named Firestore database unavailable."))

        _status.value = _status.value.copy(isSyncing = true, statusMessage = null)
        return@withContext runCatching {
            val batch = db.batch()
            val userRoot = db.collection("users").document(user.uid)
            val recordsRoot = userRoot.collection("records")
            stageBeans(batch, recordsRoot, beans.take(100))
            stageGrinders(batch, recordsRoot, grinders.take(40))
            stageShots(batch, recordsRoot, shots.take(150))

            val now = System.currentTimeMillis()
            batch.set(
                userRoot.collection("preferences").document("app"),
                mapOf("lastSyncMillis" to now, "tenantId" to BuildConfig.FIREBASE_TENANT_ID),
                SetOptions.merge(),
            )
            batch.commit().await()
            prefsStore.setLastSyncMillis(now)
            val total = beans.take(100).size + grinders.take(40).size + shots.take(150).size
            _status.value = _status.value.copy(
                isSyncing = false,
                lastSyncMillis = now,
                statusMessage = "Synced $total vault records to Firestore.",
            )
            total
        }.onFailure { err ->
            _status.value = _status.value.copy(
                isSyncing = false,
                statusMessage = err.message ?: "Cloud sync failed.",
            )
        }
    }

    private fun stageBeans(
        batch: com.google.firebase.firestore.WriteBatch,
        recordsRoot: com.google.firebase.firestore.CollectionReference,
        beans: List<CoffeeBean>,
    ) {
        beans.forEach { bean ->
            val ref = recordsRoot.document("coffee_beans").collection("items").document(bean.id)
            batch.set(
                ref,
                mapOf(
                    "id" to bean.id,
                    "name" to bean.name,
                    "roaster" to bean.roaster,
                    "origin" to bean.origin,
                    "process" to bean.process,
                    "roastDateEpochDays" to bean.roastDateEpochDays,
                    "altitudeMeters" to bean.altitudeMeters,
                    "tastingNotes" to bean.tastingNotes,
                    "roastLevel" to bean.roastLevel.name,
                    "recommendedMicrons" to bean.recommendedMicrons,
                    "updatedAtMillis" to bean.updatedAtMillis,
                ),
                SetOptions.merge(),
            )
        }
    }

    private fun stageGrinders(
        batch: com.google.firebase.firestore.WriteBatch,
        recordsRoot: com.google.firebase.firestore.CollectionReference,
        grinders: List<GrinderProfile>,
    ) {
        grinders.forEach { grinder ->
            val ref = recordsRoot.document("grinder_profiles").collection("items").document(grinder.id)
            batch.set(
                ref,
                mapOf(
                    "id" to grinder.id,
                    "name" to grinder.name,
                    "burrType" to grinder.burrType,
                    "currentClick" to grinder.currentClick,
                    "micronsPerClick" to grinder.micronsPerClick,
                    "zeroOffsetMicrons" to grinder.zeroOffsetMicrons,
                    "updatedAtMillis" to grinder.updatedAtMillis,
                ),
                SetOptions.merge(),
            )
        }
    }

    private fun stageShots(
        batch: com.google.firebase.firestore.WriteBatch,
        recordsRoot: com.google.firebase.firestore.CollectionReference,
        shots: List<ShotLog>,
    ) {
        shots.forEach { shot ->
            val ref = recordsRoot.document("extraction_shots").collection("items").document(shot.id)
            batch.set(
                ref,
                mapOf(
                    "id" to shot.id,
                    "beanId" to shot.beanId,
                    "grinderId" to shot.grinderId,
                    "method" to shot.method.name,
                    "doseGrams" to shot.doseGrams,
                    "yieldGrams" to shot.yieldGrams,
                    "brewTimeSeconds" to shot.brewTimeSeconds,
                    "tdsPercent" to shot.tdsPercent,
                    "extractionYieldPercent" to shot.extractionYieldPercent,
                    "grinderMicrons" to shot.grinderMicrons,
                    "timestampMillis" to shot.timestampMillis,
                ),
                SetOptions.merge(),
            )
        }
    }

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun namedFirestore(): FirebaseFirestore? = runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }.getOrNull()
}
