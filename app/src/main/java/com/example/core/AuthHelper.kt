package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthWebException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val AUTH_TAG = "Auth"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Suppress("DEPRECATION")
fun getSigningSha1(context: Context): String {
    return try {
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
        } else {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
        }
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.signingInfo?.apkContentsSigners ?: pkgInfo.signingInfo?.signingCertificateHistory
        } else {
            pkgInfo.signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return "unknown"
        val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
        digest.joinToString(":") { "%02X".format(it) }
    } catch (_: Throwable) {
        "unknown"
    }
}

private fun getDefaultWebClientId(context: Context): String? {
    return try {
        context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

internal fun isExplicitUserCancellation(detail: String): Boolean {
    val clean = detail.trim()
    if (clean.isEmpty()) return true
    val lower = clean.lowercase()
    if (lower.contains("reauth") ||
        lower.contains("[16]") ||
        lower.contains("28444") ||
        lower.contains("developer") ||
        lower.contains("failed")
    ) {
        return false
    }
    return lower.contains("cancelled by the user") ||
        lower.contains("canceled by the user") ||
        lower.contains("activity is cancelled by the user") ||
        lower.contains("user canceled") ||
        lower.contains("user cancelled")
}

internal fun isReauthOrPlayServicesCredentialError(err: Throwable?): Boolean {
    if (err == null) return false
    val msg = generateSequence(err) { it.cause }
        .mapNotNull { it.localizedMessage ?: it.message }
        .joinToString(" | ")
    val lower = msg.lowercase()
    return lower.contains("reauth") ||
        lower.contains("[16]") ||
        lower.contains("16:") ||
        lower.contains("no credential") ||
        lower.contains("unable to get sync account") ||
        lower.contains("interrupted") ||
        lower.contains("provider configuration")
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (!ensureFirebaseReady(context)) {
        onUnauthenticated()
        return
    }
    val existingUser = runCatching { Firebase.auth.currentUser }.getOrNull()
    if (existingUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onUnauthenticated()
        return
    }
    val clientId = getDefaultWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }

    scope.launch {
        try {
            // Complete any pending Chrome Custom Tab Google OAuth sign-in if Activity recreated
            val pending = runCatching { Firebase.auth.pendingAuthResult?.await() }.getOrNull()
            if (pending?.user != null) {
                onAuthSuccess()
                return@launch
            }

            if (credentialManager == null) {
                onUnauthenticated()
                return@launch
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

private suspend fun signInWithGoogleOAuthBrowserSuspend(activity: Activity): Boolean {
    val pending = runCatching { Firebase.auth.pendingAuthResult?.await() }.getOrNull()
    if (pending?.user != null) return true

    val provider = OAuthProvider.newBuilder("google.com")
        .addCustomParameter("prompt", "select_account")
        .build()
    val result = Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
    runCatching { Firebase.auth.currentUser?.reload()?.await() }
    return result.user != null || Firebase.auth.currentUser != null
}

fun signInWithGoogleBrowserFallback(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (!ensureFirebaseReady(context)) {
        onAuthError("Firebase is not configured in this build. Please check google-services.json.")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In from current context.")
        return
    }
    scope.launch {
        try {
            if (signInWithGoogleOAuthBrowserSuspend(activity)) {
                onAuthSuccess()
            } else {
                onAuthError("Browser Google Sign-In সম্পন্ন হয়নি। আবার চেষ্টা করুন।")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthWebException) {
            val raw = e.localizedMessage ?: e.message.orEmpty()
            Log.w(AUTH_TAG, "Web Google OAuth cancelled or failed: $raw", e)
            if (raw.contains("canceled", ignoreCase = true) || raw.contains("cancelled", ignoreCase = true)) {
                onAuthCancelled()
            } else {
                onAuthError("Google Web Sign-In সম্পন্ন হয়নি: $raw")
            }
        } catch (e: Throwable) {
            Log.e(AUTH_TAG, "Browser Google Sign-In failed", e)
            val raw = e.localizedMessage ?: e.message ?: "Unknown sign-in error"
            if (raw.contains("canceled", ignoreCase = true) || raw.contains("cancelled", ignoreCase = true)) {
                onAuthCancelled()
            } else {
                onAuthError("Sign-In সম্পন্ন হয়নি: $raw")
            }
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (!ensureFirebaseReady(context)) {
        onAuthError("Firebase is not configured in this build. Please check google-services.json.")
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In from current context.")
        return
    }
    val clientId = getDefaultWebClientId(context) ?: run {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (credentialManager == null) {
        signInWithGoogleBrowserFallback(context, onAuthSuccess, onAuthError, scope, onAuthCancelled)
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (primaryCancel: GetCredentialCancellationException) {
                val detail = primaryCancel.errorMessage?.toString().orEmpty()
                Log.w(AUTH_TAG, "GetSignInWithGoogleOption cancellation/status: $detail", primaryCancel)
                if (isExplicitUserCancellation(detail)) {
                    throw primaryCancel
                }
                // Play Services returned a non-user-cancel error such as "[16] Account reauth failed."
                runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
                val recoveryOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val recoveryRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(recoveryOption)
                    .build()
                credentialManager.getCredential(activity, recoveryRequest).credential
            } catch (primaryErr: GetCredentialException) {
                Log.w(AUTH_TAG, "GetSignInWithGoogleOption failed (${primaryErr.type}): ${primaryErr.message}", primaryErr)
                runCatching { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest).credential
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                runCatching { Firebase.auth.currentUser?.reload()?.await() }
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received (${cred.type}).")
            }
        } catch (e: GetCredentialCancellationException) {
            val detail = e.errorMessage?.toString().orEmpty()
            Log.w(AUTH_TAG, "Google Sign-In cancelled or dismissed: $detail", e)
            if (isExplicitUserCancellation(detail)) {
                onAuthCancelled()
            } else if (isReauthOrPlayServicesCredentialError(e) || detail.isNotBlank()) {
                // Automatic recovery via Firebase Google OAuth Custom Tab when device Play Services throws [16] reauth failed
                try {
                    if (signInWithGoogleOAuthBrowserSuspend(activity)) {
                        onAuthSuccess()
                        return@launch
                    }
                } catch (webErr: CancellationException) {
                    throw webErr
                } catch (webErr: Throwable) {
                    Log.w(AUTH_TAG, "Browser Google OAuth fallback also failed: ${webErr.message}", webErr)
                }
                onAuthError("Google Sign-In সম্পন্ন হয়নি ($detail)\nAPK SHA-1: ${getSigningSha1(context)}")
            } else {
                onAuthCancelled()
            }
        } catch (e: GetCredentialException) {
            Log.w(AUTH_TAG, "Credential Manager fallback failed (${e.type}): ${e.message}", e)
            try {
                if (signInWithGoogleOAuthBrowserSuspend(activity)) {
                    onAuthSuccess()
                    return@launch
                }
            } catch (webErr: CancellationException) {
                throw webErr
            } catch (webErr: Throwable) {
                Log.w(AUTH_TAG, "Browser Google OAuth fallback failed: ${webErr.message}", webErr)
            }
            val rawMsg = e.localizedMessage ?: e.message ?: "Credential Manager error"
            onAuthError("Sign-In সম্পন্ন হয়নি: $rawMsg\n(APK SHA-1: ${getSigningSha1(context)})")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            val rawMsg = e.localizedMessage ?: e.message ?: "Unknown sign-in error"
            val sha1 = getSigningSha1(context)
            val friendlyMsg = if (
                rawMsg.contains("28444") ||
                rawMsg.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                rawMsg.contains("10:") ||
                rawMsg.contains("Caller not verified", ignoreCase = true) ||
                rawMsg.contains("Developer console", ignoreCase = true)
            ) {
                "Google Sign-In SHA-1 কনফিগারেশন অমিল ($rawMsg)।\nএই APK-এর SHA-1: $sha1\n(সঠিক debug.keystore.base64 দিয়ে পুনরায় বিল্ড প্রয়োজন।)"
            } else {
                "Sign-In সম্পন্ন হয়নি: $rawMsg\n(APK SHA-1: $sha1)"
            }
            onAuthError(friendlyMsg)
        }
    }
}

fun signOut(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}
