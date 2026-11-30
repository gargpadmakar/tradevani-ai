package com.gargpadmakar.tradevani.ui.common

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.gargpadmakar.tradevani.BuildConfig
import timber.log.Timber

sealed class GoogleSignInFailure(message: String) : Exception(message) {
    /** The user closed the account picker: not an error worth showing. */
    data object Cancelled : GoogleSignInFailure("cancelled")
    data object NotConfigured : GoogleSignInFailure("Google sign-in isn't set up in this build")
    data class Failed(val detail: String) : GoogleSignInFailure(detail)
}

/** Shows the Google account picker and returns a Google ID token for the backend to verify. */
object GoogleSignIn {
    suspend fun idToken(activity: Activity): Result<String> {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (webClientId.isBlank()) return Result.failure(GoogleSignInFailure.NotConfigured)
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .addCredentialOption(signInWithGoogleOption)
                .build()
            val credential = CredentialManager.create(activity).getCredential(activity, request).credential
            if (credential is CustomCredential) {
                try {
                    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    Result.success(idToken)
                } catch (e: Exception) {
                    Result.failure(GoogleSignInFailure.Failed("Credential extraction failed: ${e.message}"))
                }
            } else {
                Result.failure(GoogleSignInFailure.Failed("Unexpected credential type: ${credential::class.java.simpleName}"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(GoogleSignInFailure.Cancelled)
        } catch (e: GetCredentialException) {
            Timber.w(e, "Google sign-in failed")
            Result.failure(GoogleSignInFailure.Failed(e.message ?: e.type))
        }
    }
}
