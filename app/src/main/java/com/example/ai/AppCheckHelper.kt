package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.example.data.AppLanguage
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"

private val providerInstalled = AtomicBoolean(false)

/**
 * Configures Firebase App Check before any Firebase Auth, Firestore, or AI Logic calls:
 * - Debug builds: uses DebugAppCheckProviderFactory (reads optional FIREBASE_APPCHECK_DEBUG_TOKEN
 *   from launch Intent synchronously with commit(), never hardcoded and never logged).
 * - Release builds: uses PlayIntegrityAppCheckProviderFactory (official Android production provider).
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }

        val appCheck = FirebaseAppCheck.getInstance()

        if (BuildConfig.DEBUG) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = appContext.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )

            val intentToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
            val buildDebugToken = BuildConfig.APPCHECK_DEBUG_TOKEN.trim()
            val (debugToken, source) = when {
                !intentToken.isNullOrEmpty() -> intentToken to "launch Intent"
                buildDebugToken.isNotEmpty() -> buildDebugToken to "debug build config"
                else -> null to "none"
            }

            if (!debugToken.isNullOrEmpty()) {
                // Must use commit() synchronously before DebugAppCheckProviderFactory reads it.
                val saved = prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured from $source (saved=$saved).")
            } else {
                val hasPersistedSecret = !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrBlank()
                if (hasPersistedSecret) {
                    Log.d(TAG, "Using existing persisted App Check debug secret.")
                } else {
                    Log.w(
                        TAG,
                        "No App Check debug token supplied via launch Intent or build secret. " +
                            "Register a debug token in Firebase Console > App Check > Debug tokens " +
                            "and pass it via GitHub Secret FIREBASE_APPCHECK_DEBUG_TOKEN (or AI Studio)."
                    )
                }
            }

            if (providerInstalled.compareAndSet(false, true)) {
                appCheck.setTokenAutoRefreshEnabled(true)
                appCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            } else {
                appCheck.setTokenAutoRefreshEnabled(true)
            }
        } else {
            if (providerInstalled.compareAndSet(false, true)) {
                appCheck.setTokenAutoRefreshEnabled(true)
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "PlayIntegrityAppCheckProviderFactory installed.")
            } else {
                appCheck.setTokenAutoRefreshEnabled(true)
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

/**
 * Fetches (or force-refreshes) a Firebase App Check token before calling Firebase AI Logic.
 * Never logs or returns the raw token string.
 */
suspend fun ensureValidAppCheckToken(forceRefresh: Boolean = false): Result<Unit> {
    return try {
        FirebaseAppCheck.getInstance()
            .getAppCheckToken(forceRefresh)
            .await()
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "App Check token verified (forceRefresh=$forceRefresh).")
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "App Check token retrieval failed (forceRefresh=$forceRefresh): ${e.javaClass.simpleName}: ${e.message}")
        Result.failure(e)
    }
}

/**
 * Returns true if the failure chain appears to be caused by an invalid, missing,
 * or rejected Firebase App Check token / attestation error.
 */
fun isAppCheckError(throwable: Throwable): Boolean {
    return generateSequence(throwable) { it.cause }.any { err ->
        val msg = err.message.orEmpty().lowercase()
        val type = err.javaClass.simpleName.lowercase()
        "app check" in msg ||
            "appcheck" in msg ||
            "appcheck" in type ||
            "firebase token invalid" in msg ||
            "app check token" in msg ||
            "invalid app check" in msg ||
            "attestation" in msg ||
            ("token" in msg && ("invalid" in msg || "expired" in msg || "403" in msg || "unauthenticated" in msg))
    }
}

fun userFacingAppCheckMessage(language: AppLanguage): String {
    return if (BuildConfig.DEBUG) {
        when (language) {
            AppLanguage.HINDI ->
                "Firebase App Check टोकन अमान्य है। इस डिवाइस का Debug App Check टोकन Firebase Console → App Check → Debug tokens में रजिस्टर करें (या AI Studio से ऐप खोलें), फिर फिर से प्रयास करें।"
            AppLanguage.BILINGUAL ->
                "App Check टोकन अमान्य है (Invalid Token)। इस डिवाइस का Debug token Firebase Console → App Check → Debug tokens में रजिस्टर करें या GitHub Secret FIREBASE_APPCHECK_DEBUG_TOKEN जाँचें।"
            AppLanguage.ENGLISH ->
                "Firebase App Check token is invalid or not registered. In debug builds, register this device's Logcat debug token in Firebase Console → App Check → Debug tokens (or launch via AI Studio), then try again."
        }
    } else {
        when (language) {
            AppLanguage.HINDI ->
                "सुरक्षा सत्यापन (Play Integrity App Check) विफल हुआ। कृपया Google Play से इंस्टॉल किया गया नवीनतम संस्करण उपयोग करें और फिर प्रयास करें।"
            AppLanguage.BILINGUAL ->
                "Play Integrity App Check सत्यापन विफल हुआ। कृपया सत्यापित Release build उपयोग करें और फिर से प्रयास करें।"
            AppLanguage.ENGLISH ->
                "App verification failed (Play Integrity App Check). Please ensure this release build is properly registered for Play Integrity and try again."
        }
    }
}
