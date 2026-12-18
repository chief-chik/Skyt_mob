
package com.example.skyt_mob

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WishesStorage {

    private const val PREFS_NAME = "skyt_wishes"

    private fun getKey(login: String): String {
        val encoded = Base64.encodeToString(
            login.trim().lowercase(Locale.ROOT).toByteArray(),
            Base64.NO_WRAP
        )

        return "wishes_$encoded"
    }

    // Сохранение записи с автоматической датой
    fun addWish(
        context: Context,
        login: String,
        wish: String
    ): Boolean {

        if (login.isBlank() || wish.isBlank()) {
            return false
        }

        return try {
            val prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val key = getKey(login)

            val saved = prefs.getString(key, "[]") ?: "[]"

            val records = try {
                JSONArray(saved)
            } catch (e: Exception) {
                JSONArray()
            }

            // Формат даты такой же, как в анализах
            val recordDate = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.ROOT
            ).format(Date())

            val week = AccountStorage.getPregnancyWeek(
                context,
                login
            )

            val newRecord = JSONObject().apply {
                put("text", wish.trim())
                put("date", recordDate)

                if (week != null) {
                    put("week", week)
                }
            }

            records.put(newRecord)

            prefs.edit()
                .putString(key, records.toString())
                .commit()

        } catch (e: Exception) {
            false
        }
    }

    // Получение записей только за выбранный день
    fun getWishesForDate(
        context: Context,
        login: String,
        date: String
    ): List<String> {

        return try {
            val prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val saved = prefs.getString(
                getKey(login),
                "[]"
            ) ?: "[]"

            val records = JSONArray(saved)
            val result = mutableListOf<String>()

            for (i in 0 until records.length()) {

                val record = records.optJSONObject(i)
                    ?: continue

                val recordDate = record.optString("date", "")

                if (recordDate == date) {
                    val text = record.optString("text", "")

                    if (text.isNotBlank()) {
                        result.add(text)
                    }
                }
            }

            result

        } catch (e: Exception) {
            emptyList()
        }
    }

    // Получение всех записей для совместимости
    fun getWishes(
        context: Context,
        login: String
    ): List<String> {

        return try {
            val prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val saved = prefs.getString(
                getKey(login),
                "[]"
            ) ?: "[]"

            val records = JSONArray(saved)
            val result = mutableListOf<String>()

            for (i in 0 until records.length()) {

                val item = records.opt(i)

                when (item) {
                    is JSONObject -> {
                        val text = item.optString("text", "")

                        if (text.isNotBlank()) {
                            result.add(text)
                        }
                    }

                    is String -> {
                        if (item.isNotBlank()) {
                            result.add(item)
                        }
                    }
                }
            }

            result

        } catch (e: Exception) {
            emptyList()
        }
    }
}
