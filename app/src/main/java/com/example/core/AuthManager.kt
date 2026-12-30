package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

private const val AUTH_TAG = "AlQimmaAuth"
private const val WEB_CLIENT_ID_RES = "default_web_client_id"

/** Prevents auto-sign-in and manual Google Sign-In button taps from cancelling each other. */
private val authInFlight = AtomicBoolean(false)

/** Tracks whether the user explicitly signed out during this app launch so auto-sign-in won't force re-login. */
@Volatile
var suppressAutoSignInThisSession: Boolean = false

private fun resolveWebClientId(context: Context): String? =
    runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun buildErrorDetail(err: Throwable): String {
    val type = if (err is GetCredentialException) err.type else err.javaClass.simpleName
    val msg = err.localizedMessage.orEmpty().trim()
    val causeMsg = err.cause?.localizedMessage.orEmpty().trim()
    return buildString {
        append(type)
        if (msg.isNotBlank()) {
            append(": ")
            append(msg)
        }
        if (causeMsg.isNotBlank() && causeMsg != msg) {
            append(" | ")
            append(causeMsg)
        }
    }.trim()
}

private fun isPlainUserDismiss(err: Throwable): Boolean {
    val raw = "${err.localizedMessage.orEmpty()} ${err.cause?.localizedMessage.orEmpty()}".lowercase()
    if (raw.isBlank()) return true
    return (raw.contains("user cancel") || raw.contains("activity is cancelled by the user") ||
        raw.contains("canceled by user") || raw.contains("cancelled by user")) &&
        !raw.contains("reauth") &&
        !raw.contains("developer") &&
        !raw.contains("28444") &&
        !raw.contains("16:") &&
        !raw.contains("10:") &&
        !raw.contains("error")
}

private fun toArabicAuthError(detail: String): String = when {
    detail.contains("ERROR_INVALID_CERT_HASH", ignoreCase = true) ||
        detail.contains("certificate hash", ignoreCase = true) ->
        "بصمة شهادة توقيع هذه النسخة (SHA-1) غير مسجلة في مشروع Firebase لحزمة com.aistudio.alqimma.qzmpkr [$detail]. أضف بصمتَي SHA-1 وSHA-256 للنسخة المثبّتة في Firebase Console أو ثبّت النسخة الموقّعة بـ debug.keystore.base64."
    detail.contains("ERROR_USER_DISABLED", ignoreCase = true) ->
        "تم تعطيل هذا الحساب مؤقتاً. تواصل مع فريق دعم القمة [$detail]."
    detail.contains("ERROR_USER_TOKEN_EXPIRED", ignoreCase = true) ->
        "انتهت صلاحية الجلسة. اضغط على «تسجيل الدخول بحساب Google» لتجديدها بأمان [$detail]."
    detail.contains("ERROR_INVALID_CREDENTIAL", ignoreCase = true) ->
        "تعذّر التحقق من رمز Google ID. تأكد من صحة ضبط الساعة والإنترنت ثم حاول مجدداً [$detail]."
    detail.contains("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", ignoreCase = true) ->
        "هذا البريد مرتبط بطريقة دخول أخرى في Firebase. تواصل مع الإدارة لتوحيد الدخول [$detail]."
    detail.contains("ERROR_NETWORK_REQUEST_FAILED", ignoreCase = true) ->
        "تعذر الاتصال بخوادم Firebase. تأكد من الإنترنت وحاول مرة أخرى [$detail]."
    detail.contains("28444") ||
        detail.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        detail.contains("10:", ignoreCase = true) ||
        detail.contains("16:", ignoreCase = true) ->
        "خطأ التحقق من بصمة التطبيق (SHA-1) أو إعداد OAuth في Firebase [$detail]. تأكد من تطابق شهادة التوقيع مع Firebase Console ثم أعد المحاولة."
    detail.contains("reauth", ignoreCase = true) ||
        detail.contains("cannot find a matching credential", ignoreCase = true) ->
        "خدمات Google على الجهاز رفضت جلسة الحساب [$detail]. حدّث Google Play Services أو امسح ذاكرته المؤقتة ثم حاول مجدداً."
    detail.contains("network", ignoreCase = true) ||
        detail.contains("timeout", ignoreCase = true) ->
        "تعذر الاتصال بخوادم Google. تأكد من الإنترنت وحاول مرة أخرى [$detail]."
    detail.contains("NoCredential", ignoreCase = true) ||
        detail.contains("no credential", ignoreCase = true) ->
        "لا يوجد حساب Google جاهز للربط على الجهاز [$detail]. جرّب زر «إضافة حساب Google» أو تأكد من تسجيل بصمة SHA-1 في Firebase."
    detail.isNotBlank() ->
        "تعذّر إكمال تسجيل الدخول بحساب Google [$detail]. انسخ الرسالة للدعم وحاول مرة أخرى."
    else ->
        "تعذّر تسجيل الدخول بحساب Google. تأكد من اتصال الإنترنت وحاول مرة أخرى."
}

fun openAddGoogleAccountSettings(context: Context) {
    runCatching {
        val intent = android.content.Intent(android.provider.Settings.ACTION_ADD_ACCOUNT).apply {
            putExtra(android.provider.Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        runCatching {
            val fallback = android.content.Intent(android.provider.Settings.ACTION_SYNC_SETTINGS).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}

private suspend fun finishFirebaseGoogleSignIn(
    idToken: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
) {
    withContext(NonCancellable) {
        try {
            val authResult = Firebase.auth
                .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                .await()
            val signedInUser = authResult.user ?: Firebase.auth.currentUser
            if (signedInUser != null) {
                suppressAutoSignInThisSession = false
                Log.i(AUTH_TAG, "Firebase Google sign-in succeeded for uid=${signedInUser.uid}")
                withContext(Dispatchers.Main.immediate) {
                    onAuthSuccess()
                }
            } else {
                Log.e(AUTH_TAG, "signInWithCredential completed but currentUser is null")
                withContext(Dispatchers.Main.immediate) {
                    onAuthError("اكتمل اختيار الحساب ولكن لم تُحفظ جلسة Firebase. تأكد من الإنترنت وحاول مرة أخرى.")
                }
            }
        } catch (e: FirebaseAuthException) {
            val detail = "${e.errorCode}: ${e.localizedMessage.orEmpty().trim()}"
            Log.e(AUTH_TAG, "FirebaseAuthException during Google sign-in: $detail", e)
            withContext(Dispatchers.Main.immediate) {
                onAuthError(toArabicAuthError(detail))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val detail = buildErrorDetail(e)
            Log.e(AUTH_TAG, "Unexpected error during Firebase signInWithCredential: $detail", e)
            withContext(Dispatchers.Main.immediate) {
                onAuthError(toArabicAuthError(detail))
            }
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    if (suppressAutoSignInThisSession || credentialManager == null) {
        onUnauthenticated()
        return
    }
    val hasUser = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)
    if (hasUser) {
        onAuthSuccess()
        return
    }
    if (!authInFlight.compareAndSet(false, true)) {
        Log.d(AUTH_TAG, "Skipping auto-sign-in because an auth request is already in flight")
        return
    }
    val activity = context.findActivity() ?: run {
        authInFlight.set(false)
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        authInFlight.set(false)
        onUnauthenticated()
        return
    }
    val googleIdOption = runCatching {
        GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
    }.getOrNull() ?: run {
        authInFlight.set(false)
        onUnauthenticated()
        return
    }
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val runScope = (activity as? ComponentActivity)?.lifecycleScope ?: scope
    runScope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                finishFirebaseGoogleSignIn(
                    idToken = token,
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = { onUnauthenticated() },
                )
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(AUTH_TAG, "Auto sign-in skipped: ${buildErrorDetail(e)}")
            onUnauthenticated()
        } finally {
            authInFlight.set(false)
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    if (credentialManager == null) {
        onAuthError("خدمة تسجيل الدخول بحساب Google غير متاحة حالياً. حدّث Google Play Services ثم أعد المحاولة.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("تعذّر فتح نافذة تسجيل الدخول الآن.")
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("إعداد Google Sign-In غير مكتمل (ملف google-services.json مفقود أثناء البناء).")
        return
    }
    if (!authInFlight.compareAndSet(false, true)) {
        Log.d(AUTH_TAG, "Ignoring duplicate Google Sign-In tap while request is in flight")
        return
    }
    // Use Activity lifecycleScope so dialog dismissal / Compose recomposition never cancels the Firebase handshake.
    val runScope = (activity as? ComponentActivity)?.lifecycleScope ?: scope
    runScope.launch {
        try {
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = clientId).build())
                .build()

            val cred = try {
                Log.d(AUTH_TAG, "Starting GetSignInWithGoogleOption request")
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (firstErr: Exception) {
                if (firstErr is CancellationException) {
                    throw firstErr
                }
                val firstDetail = buildErrorDetail(firstErr)
                Log.w(AUTH_TAG, "Primary Google sign-in failed [$firstDetail]", firstErr)

                // If the user explicitly pressed Back without choosing an account, stop cleanly.
                if (firstErr is GetCredentialCancellationException && isPlainUserDismiss(firstErr)) {
                    withContext(Dispatchers.Main.immediate) {
                        onAuthCancelled()
                    }
                    return@launch
                }

                // Retry once with GetGoogleIdOption (works reliably on devices where the dialog option bounces).
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                try {
                    Log.d(AUTH_TAG, "Retrying with GetGoogleIdOption fallback")
                    credentialManager.getCredential(activity, fallbackRequest).credential
                } catch (secondErr: Exception) {
                    val secondDetail = buildErrorDetail(secondErr)
                    Log.e(AUTH_TAG, "Fallback Google sign-in failed [$secondDetail]", secondErr)
                    if (secondErr is GetCredentialCancellationException && isPlainUserDismiss(secondErr)) {
                        withContext(Dispatchers.Main.immediate) {
                            onAuthError(toArabicAuthError(firstDetail))
                        }
                        return@launch
                    }
                    if (secondErr is NoCredentialException) {
                        withContext(Dispatchers.Main.immediate) {
                            onAuthError(toArabicAuthError(secondDetail))
                        }
                        return@launch
                    }
                    throw secondErr
                }
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Log.d(AUTH_TAG, "Received Google ID token (len=${token.length}), signing in to Firebase...")
                finishFirebaseGoogleSignIn(
                    idToken = token,
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = onAuthError,
                )
            } else {
                Log.e(AUTH_TAG, "Unexpected credential type: ${cred.type}")
                withContext(Dispatchers.Main.immediate) {
                    onAuthError("نوع الحساب المختار غير مدعوم (${cred.type}).")
                }
            }
        } catch (e: GetCredentialCancellationException) {
            val detail = buildErrorDetail(e)
            Log.w(AUTH_TAG, "Google Sign-In cancelled with detail: $detail", e)
            withContext(Dispatchers.Main.immediate) {
                if (isPlainUserDismiss(e)) {
                    onAuthCancelled()
                } else {
                    onAuthError(toArabicAuthError(detail))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val detail = buildErrorDetail(e)
            Log.e(AUTH_TAG, "Google Sign-In failed: $detail", e)
            withContext(Dispatchers.Main.immediate) {
                onAuthError(toArabicAuthError(detail))
            }
        } finally {
            authInFlight.set(false)
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    suppressAutoSignInThisSession = true
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                withContext(Dispatchers.Main.immediate) {
                    onSignOutComplete()
                }
            }
        }
    }
}
