
package com.example.skyt_mob

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.util.Base64
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnalysisActivity : AppCompatActivity() {

    private var currentLogin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentLogin = intent.getStringExtra(
            PregnancyWeekActivity.EXTRA_LOGIN
        ) ?: ""

        if (currentLogin.isBlank()) {
            finish()
            return
        }

        val week = AccountStorage.getPregnancyWeek(
            this,
            currentLogin
        ) ?: 1

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF3F5"))
        }

        val scroll = ScrollView(this)
        scroll.isFillViewport = true

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        val title = TextView(this).apply {
            text = "Анализы"
            textSize = 28f
            setTextColor(Color.parseColor("#654653"))
            setTypeface(null, Typeface.BOLD)
        }

        val weekText = TextView(this).apply {
            text = "Сейчас $week неделя беременности"
            textSize = 17f
            setTextColor(Color.parseColor("#75445F"))
            setPadding(0, dp(12), 0, dp(24))
        }

        content.addView(title)
        content.addView(weekText)

        val hemoglobin = addAnalysisField(
            content,
            "Гемоглобин"
        )

        val glucose = addAnalysisField(
            content,
            "Глюкоза"
        )

        val protein = addAnalysisField(
            content,
            "Белок в моче"
        )

        val saveButton = Button(this).apply {
            text = "Сохранить результаты"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = roundedBackground("#75445F")

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(24)
            }
        }

        val resultText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#654653"))
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(10))
        }

        content.addView(saveButton)
        content.addView(resultText)

        saveButton.setOnClickListener {

            val h = hemoglobin.text.toString()
                .trim()
                .replace(',', '.')

            val g = glucose.text.toString()
                .trim()
                .replace(',', '.')

            val p = protein.text.toString()
                .trim()
                .replace(',', '.')

            if (h.isBlank() || g.isBlank() || p.isBlank()) {
                resultText.text = "Заполните все три поля."
                return@setOnClickListener
            }

            if (
                h.toDoubleOrNull() == null ||
                g.toDoubleOrNull() == null ||
                p.toDoubleOrNull() == null
            ) {
                resultText.text =
                    "Введите корректные числовые значения."
                return@setOnClickListener
            }

            // Дата сохраняется автоматически
            val recordDate = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.ROOT
            ).format(Date())

            val saved = saveAnalysis(
                week,
                h,
                g,
                p,
                recordDate
            )

            if (saved) {
                hemoglobin.text.clear()
                glucose.text.clear()
                protein.text.clear()

                resultText.text = "Результаты успешно сохранены."
            } else {
                resultText.text = "Не удалось сохранить результаты."
            }
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(createBottomMenu())

        setContentView(root)
    }

    // Нижнее меню
    private fun createBottomMenu(): LinearLayout {

        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding(0, dp(8), 0, dp(8))
            elevation = dp(8).toFloat()
        }

        addMenuItem(menu, R.drawable.house) {
            openScreen(MainMenuActivity::class.java)
        }

        addMenuItem(menu, R.drawable.calendar_empty) {
            openScreen(CalendarActivity::class.java)
        }

        addMenuItem(menu, R.drawable.first_aid_kit) {
            // Уже на экране анализов
        }

        addMenuItem(menu, R.drawable.setting_icon) {
            openScreen(SettingsActivity::class.java)
        }

        return menu
    }

    private fun addMenuItem(
        menu: LinearLayout,
        iconResource: Int,
        action: () -> Unit
    ) {

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(4), dp(12), dp(4))

            setOnClickListener {
                action()
            }
        }

        val icon = ImageView(this).apply {
            setImageResource(iconResource)
            setColorFilter(Color.parseColor("#555555"))

            layoutParams = LinearLayout.LayoutParams(
                dp(28),
                dp(28)
            )
        }

        item.addView(icon)

        menu.addView(
            item,
            LinearLayout.LayoutParams(
                0,
                dp(44),
                1f
            )
        )
    }

    private fun openScreen(screen: Class<*>) {

        val intent = Intent(this, screen)

        intent.putExtra(
            PregnancyWeekActivity.EXTRA_LOGIN,
            currentLogin
        )

        startActivity(intent)
        finish()
    }

    // Поля анализов
    private fun addAnalysisField(
        container: LinearLayout,
        title: String
    ): EditText {

        val heading = TextView(this).apply {
            text = title
            textSize = 19f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#654653"))
            setPadding(0, dp(18), 0, dp(8))
        }

        val input = EditText(this).apply {
            hint = "Введите значение"
            textSize = 17f

            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    InputType.TYPE_NUMBER_FLAG_SIGNED

            setTextColor(Color.parseColor("#654653"))
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = roundedBackground("#FFFFFF")
        }

        container.addView(heading)
        container.addView(input)

        return input
    }

    // Сохранение результатов
    private fun saveAnalysis(
        week: Int,
        hemoglobin: String,
        glucose: String,
        protein: String,
        date: String
    ): Boolean {

        return try {
            val prefs = getSharedPreferences(
                "skyt_analysis",
                MODE_PRIVATE
            )

            val encodedLogin = Base64.encodeToString(
                currentLogin.trim()
                    .lowercase(Locale.ROOT)
                    .toByteArray(),
                Base64.NO_WRAP
            )

            val key = "records_$encodedLogin"

            val oldRecords = prefs.getString(
                key,
                "[]"
            ) ?: "[]"

            val records = try {
                JSONArray(oldRecords)
            } catch (e: Exception) {
                JSONArray()
            }

            val newRecord = JSONObject().apply {
                put("week", week)
                put("hemoglobin", hemoglobin)
                put("glucose", glucose)
                put("protein", protein)
                put("date", date)
            }

            records.put(newRecord)

            prefs.edit()
                .putString(key, records.toString())
                .commit()

        } catch (e: Exception) {
            false
        }
    }

    private fun roundedBackground(
        color: String
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(14).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
