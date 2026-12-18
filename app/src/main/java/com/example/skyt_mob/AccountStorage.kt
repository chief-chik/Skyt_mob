
package com.example.skyt_mob

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

object AccountStorage {

    private const val PREFS_NAME = "skyt_users"

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun prefix(login: String): String {
        val normalized = login.trim().lowercase(Locale.ROOT)
        val encoded = Base64.encodeToString(
            normalized.toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return "user_${encoded}_"
    }

    private fun migrateOldAccount(context: Context) {
        val prefs = preferences(context)

        val oldLogin = prefs.getString("login", null) ?: return
        val oldSalt = prefs.getString("salt", null) ?: return
        val oldHash = prefs.getString("passwordHash", null) ?: return

        val key = prefix(oldLogin)

        if (!prefs.contains("${key}login")) {
            prefs.edit()
                .putString("${key}login", oldLogin)
                .putString("${key}salt", oldSalt)
                .putString("${key}passwordHash", oldHash)
                .apply()
        }

        prefs.edit()
            .remove("login")
            .remove("salt")
            .remove("passwordHash")
            .apply()
    }

    fun register(context: Context, login: String, password: String): Boolean {
        migrateOldAccount(context)

        val prefs = preferences(context)
        val key = prefix(login)

        if (prefs.contains("${key}login")) return false

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val hash = hashPassword(password, salt)

        return prefs.edit()
            .putString("${key}login", login.trim())
            .putString("${key}salt", salt.toHex())
            .putString("${key}passwordHash", hash)
            .commit()
    }

    fun accountExists(context: Context, login: String): Boolean {
        migrateOldAccount(context)
        return preferences(context).contains("${prefix(login)}login")
    }

    fun login(context: Context, login: String, password: String): Boolean {
        migrateOldAccount(context)

        val prefs = preferences(context)
        val key = prefix(login)

        val savedLogin = prefs.getString("${key}login", null)
        val savedSalt = prefs.getString("${key}salt", null)
        val savedHash = prefs.getString("${key}passwordHash", null)

        if (savedLogin == null || savedSalt == null || savedHash == null) {
            return false
        }

        if (!savedLogin.equals(login.trim(), ignoreCase = true)) {
            return false
        }

        val salt = savedSalt.hexToByteArray()
        val enteredHash = hashPassword(password, salt)

        return MessageDigest.isEqual(
            enteredHash.toByteArray(Charsets.UTF_8),
            savedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun savePregnancyWeek(context: Context, login: String, week: Int): Boolean {
        if (week !in 1..42) return false

        migrateOldAccount(context)

        return preferences(context).edit()
            .putInt("${prefix(login)}pregnancy_week", week)
            .commit()
    }

    fun getPregnancyWeek(context: Context, login: String): Int? {
        migrateOldAccount(context)

        val prefs = preferences(context)
        val key = "${prefix(login)}pregnancy_week"

        return if (prefs.contains(key)) prefs.getInt(key, 0) else null
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray(Charsets.UTF_8)).toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") {
            "%02x".format(it.toInt() and 0xff)
        }

    private fun String.hexToByteArray(): ByteArray =
        chunked(2).map {
            it.toInt(16).toByte()
        }.toByteArray()
    fun saveName(
        context: Context,
        login: String,
        name: String
    ): Boolean {
        val prefs = context.getSharedPreferences(
            "skyt_users",
            Context.MODE_PRIVATE
        )

        val prefix = "user_${Base64.encodeToString(
            login.trim().lowercase(Locale.ROOT).toByteArray(),
            Base64.NO_WRAP
        )}_"

        return prefs.edit()
            .putString(prefix + "name", name.trim())
            .commit()
    }

    fun getName(
        context: Context,
        login: String
    ): String? {
        val prefs = context.getSharedPreferences(
            "skyt_users",
            Context.MODE_PRIVATE
        )

        val prefix = "user_${Base64.encodeToString(
            login.trim().lowercase(Locale.ROOT).toByteArray(),
            Base64.NO_WRAP
        )}_"

        return prefs.getString(prefix + "name", null)
    }
}
