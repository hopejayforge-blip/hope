package com.example.data.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun provideFirestore(context: Context): FirebaseFirestore =
    FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
): Nothing {
    val currentUser = auth.currentUser
    val payload = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.value)
        put("path", path)
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", currentUser?.uid)
                put("email", currentUser?.email)
                put("emailVerified", currentUser?.isEmailVerified ?: false)
            }
        )
    }
    val json = payload.toString()
    Log.e("FirestoreError", "Firestore Error: $json", error)
    throw RuntimeException(json, error)
}

fun logFirestoreWarning(
    error: Throwable,
    operationType: OperationType,
    path: String,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    val currentUser = auth.currentUser
    val payload = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("userId", currentUser?.uid)
    }
    Log.e("FirestoreError", "Firestore Warning: $payload", error)
}
