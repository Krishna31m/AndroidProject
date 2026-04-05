package com.ndhrw.utils
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val masterKey = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
    private val prefs = EncryptedSharedPreferences.create(
        context, "ndhrw_secure_prefs", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(v) = prefs.edit().putBoolean(KEY_LOGGED_IN, v).apply()

    var healthId: String
        get() = prefs.getString(KEY_HEALTH_ID, "") ?: ""
        set(v) = prefs.edit().putString(KEY_HEALTH_ID, v).apply()

    var uid: String
        get() = prefs.getString(KEY_UID, "") ?: ""
        set(v) = prefs.edit().putString(KEY_UID, v).apply()

    var userName: String
        get() = prefs.getString(KEY_NAME, "") ?: ""
        set(v) = prefs.edit().putString(KEY_NAME, v).apply()

    var userPhone: String
        get() = prefs.getString(KEY_PHONE, "") ?: ""
        set(v) = prefs.edit().putString(KEY_PHONE, v).apply()

    var userRole: String
        get() = prefs.getString(KEY_ROLE, "PATIENT") ?: "PATIENT"
        set(v) = prefs.edit().putString(KEY_ROLE, v).apply()

    var biometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC, false)
        set(v) = prefs.edit().putBoolean(KEY_BIOMETRIC, v).apply()

    var isProfileComplete: Boolean
        get() = prefs.getBoolean(KEY_PROFILE_DONE, false)
        set(v) = prefs.edit().putBoolean(KEY_PROFILE_DONE, v).apply()

    fun clearSession() = prefs.edit().clear().apply()

    companion object {
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_HEALTH_ID = "health_id"
        const val KEY_UID = "uid"
        const val KEY_NAME = "name"
        const val KEY_PHONE = "phone"
        const val KEY_ROLE = "role"
        const val KEY_BIOMETRIC = "biometric"
        const val KEY_PROFILE_DONE = "profile_done"
    }
}
