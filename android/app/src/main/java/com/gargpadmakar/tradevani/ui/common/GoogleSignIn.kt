package com.gargpadmakar.tradevani.ui.common

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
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
        
        val credentialManager = CredentialManager.create(activity)

        // Attempt 1: First try GetSignInWithGoogleOption alone (official account chooser prompt)
        try {
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val idToken = extractToken(result.credential)
            if (idToken != null) return Result.success(idToken)
        } catch (e: GetCredentialCancellationException) {
            return Result.failure(GoogleSignInFailure.Cancelled)
        } catch (e: Exception) {
            Timber.d(e, "GetSignInWithGoogleOption failed, attempting GetGoogleIdOption fallback")
        }

        // Attempt 2: Fallback to GetGoogleIdOption with setFilterByAuthorizedAccounts(false)
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val idToken = extractToken(result.credential)
            if (idToken != null) {
                Result.success(idToken)
            } else {
                Result.failure(GoogleSignInFailure.Failed("Unexpected credential type: ${result.credential::class.java.simpleName}"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(GoogleSignInFailure.Cancelled)
        } catch (e: GetCredentialException) {
            Timber.w(e, "Google sign-in credential request failed")
            Result.failure(GoogleSignInFailure.Failed(e.message ?: e.type))
        } catch (e: Exception) {
            Timber.w(e, "Google sign-in unexpected error")
            Result.failure(GoogleSignInFailure.Failed(e.message ?: "Sign-in error"))
        }
    }

    private fun extractToken(credential: androidx.credentials.Credential): String? {
        if (credential is CustomCredential) {
            return try {
                GoogleIdTokenCredential.createFrom(credential.data).idToken
            } catch (e: Exception) {
                Timber.w(e, "Failed to parse GoogleIdTokenCredential")
                null
            }
        }
        return null
    }
}
