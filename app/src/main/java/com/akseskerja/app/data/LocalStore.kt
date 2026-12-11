package com.akseskerja.app.data

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.util.Locale

class LocalStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    var loggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    var hasAccount: Boolean
        get() = prefs.getBoolean(KEY_HAS_ACCOUNT, false)
        set(value) = prefs.edit().putBoolean(KEY_HAS_ACCOUNT, value).apply()

    var fontScale: Float
        get() = prefs.getFloat(KEY_FONT_SCALE, 1f).coerceIn(MIN_SCALE, MAX_SCALE)
        set(value) = prefs.edit()
            .putFloat(KEY_FONT_SCALE, value.coerceIn(MIN_SCALE, MAX_SCALE))
            .apply()

    var highContrast: Boolean
        get() = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
        set(value) = prefs.edit().putBoolean(KEY_HIGH_CONTRAST, value).apply()

    var reduceMotion: Boolean
        get() = prefs.getBoolean(KEY_REDUCE_MOTION, false)
        set(value) = prefs.edit().putBoolean(KEY_REDUCE_MOTION, value).apply()

    var seedDone: Boolean
        get() = prefs.getBoolean(KEY_SEED_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_SEED_DONE, value).apply()

    var name: String
        get() = prefs.getString(KEY_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NAME, value.trim()).apply()

    var email: String
        get() = prefs.getString(KEY_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_EMAIL, value.trim()).apply()

    var phone: String
        get() = prefs.getString(KEY_PHONE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PHONE, value.trim()).apply()

    var address: String
        get() = prefs.getString(KEY_ADDRESS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ADDRESS, value.trim()).apply()

    var summary: String
        get() = prefs.getString(KEY_SUMMARY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SUMMARY, value.trim()).apply()

    var accessNeeds: String
        get() = prefs.getString(KEY_ACCESS_NEEDS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ACCESS_NEEDS, value.trim()).apply()

    private var passwordHash: String
        get() = prefs.getString(KEY_PASSWORD_HASH, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PASSWORD_HASH, value).apply()

    var cvRaw: String
        get() = prefs.getString(KEY_CV, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CV, value).apply()

    var applicationsRaw: String
        get() = prefs.getString(KEY_APPLICATIONS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_APPLICATIONS, value).apply()

    var chatRaw: String
        get() = prefs.getString(KEY_CHAT, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CHAT, value).apply()

    fun profile(): UserProfile = UserProfile(
        name = name.ifBlank { "Pengguna AksesKerja" },
        email = email.ifBlank { DEMO_EMAIL },
        phone = phone,
        address = address,
        summary = summary,
        accessNeeds = accessNeeds
    )

    fun saveProfile(profile: UserProfile) {
        name = profile.name
        email = profile.email
        phone = profile.phone
        address = profile.address
        summary = profile.summary
        accessNeeds = profile.accessNeeds
    }

    fun bookmarks(): MutableSet<String> =
        (prefs.getStringSet(KEY_BOOKMARKS, emptySet()) ?: emptySet()).toMutableSet()

    fun saveBookmarks(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_BOOKMARKS, ids.toSet()).apply()
    }

    fun registerUser(fullName: String, emailAddress: String, password: String): String? {
        if (fullName.isBlank()) return "Nama lengkap wajib diisi."
        if (!isValidEmail(emailAddress)) return "Format email belum benar."
        if (password.length < 6) return "Kata sandi minimal 6 karakter."
        hasAccount = true
        name = fullName
        email = emailAddress
        passwordHash = hash(password)
        loggedIn = true
        return null
    }

    fun authenticate(emailAddress: String, password: String): Boolean {
        val normalized = emailAddress.trim().lowercase(Locale.ROOT)
        if (normalized == DEMO_EMAIL) {
            if (password != DEMO_PASSWORD) return false
            if (this.email.isBlank() || this.email.lowercase(Locale.ROOT) == DEMO_EMAIL) {
                seedDemoProfile()
            }
            loggedIn = true
            return true
        }
        if (!hasAccount) return false
        if (this.email.lowercase(Locale.ROOT) != normalized) return false
        if (passwordHash != hash(password)) return false
        loggedIn = true
        return true
    }

    fun logout() {
        loggedIn = false
    }

    private fun seedDemoProfile() {
        name = "Sari Wijaya"
        email = DEMO_EMAIL
        phone = "0812-3456-7890"
        address = "Jakarta Selatan"
        summary = "Lulusan D3 Administrasi Perkantoran dengan pengalaman 2 tahun di layanan pelanggan. Teliti, ramah, dan terbiasa bekerja dengan aplikasi digital."
        accessNeeds = "Pengguna kursi roda. Membutuhkan akses ramp, lift, dan meja kerja yang dapat disesuaikan."
    }

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun isValidEmail(value: String): Boolean =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(value.trim())

    companion object {
        const val PREFS = "akseskerja_prefs"
        const val KEY_FONT_SCALE = "font_scale"
        const val DEMO_EMAIL = "demo@akseskerja.id"
        const val DEMO_PASSWORD = "akseskerja123"
        const val MIN_SCALE = 0.85f
        const val MAX_SCALE = 1.6f

        private const val KEY_ONBOARDED = "onboarded"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_HAS_ACCOUNT = "has_account"
        private const val KEY_HIGH_CONTRAST = "high_contrast"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_SEED_DONE = "seed_done"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE = "phone"
        private const val KEY_ADDRESS = "address"
        private const val KEY_SUMMARY = "summary"
        private const val KEY_ACCESS_NEEDS = "access_needs"
        private const val KEY_PASSWORD_HASH = "password_hash"
        private const val KEY_CV = "cv"
        private const val KEY_APPLICATIONS = "applications"
        private const val KEY_CHAT = "chat"
        private const val KEY_BOOKMARKS = "bookmarks"
    }
}
