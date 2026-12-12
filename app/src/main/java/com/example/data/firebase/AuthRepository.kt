package com.example.data.firebase

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface GoogleSignInOutcome {
    data class Success(val user: FirebaseUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class Error(val message: String) : GoogleSignInOutcome
}

class AuthRepository(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    private val credentialManager = CredentialManager.create(context)

    fun currentUser(): FirebaseUser? = auth.currentUser

    suspend fun signInWithGoogle(activityContext: Context): GoogleSignInOutcome {
        val webClientId = context.getString(R.string.default_web_client_id)

        // Try authorized/saved Google account first, then fall back to explicit Google sign-in button flow
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()

        return try {
            val credential = try {
                val response = credentialManager.getCredential(
                    context = activityContext,
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(signInOption)
                        .build(),
                )
                response.credential
            } catch (e: NoCredentialException) {
                val fallback = credentialManager.getCredential(
                    context = activityContext,
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build(),
                )
                fallback.credential
            }

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                if (user != null) {
                    GoogleSignInOutcome.Success(user)
                } else {
                    GoogleSignInOutcome.Error("Google Sign-In did not return a user account.")
                }
            } else {
                GoogleSignInOutcome.Error("Unsupported credential type returned by Google.")
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            GoogleSignInOutcome.Error(e.localizedMessage ?: "Google Sign-In failed. Please try again.")
        }
    }

    suspend fun signOut() {
        withContext(NonCancellable) {
            auth.signOut()
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Ignore if Play Services credential cache has nothing to clear
            }
        }
    }
}
