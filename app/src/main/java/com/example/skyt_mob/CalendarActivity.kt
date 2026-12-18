
package com.example.skyt_mob

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.Base64
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarActivity : AppCompatActivity() {

    private var currentLogin = ""

    private val textColor = Color.parseColor("#654653")
    private val backgroundColor = Color.parseColor("#FFF3F5")

    private val selectedCalendar = Calendar.getInstance()

    private lateinit var dateText: TextView
    private lateinit var analysisContainer: LinearLayout
    private lateinit var wellbeingContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        currentLogin = intent.getStringExtra(
            PregnancyWeekActivity.EXTRA_LOGIN
        ) ?: ""

        if (currentLogin.isBlank()) {
            finish()
            return
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        // Заголовок
        val title = TextView(this).apply {
            text = "Календарь"
            textSize = 28f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
        }

        content.addView(title)

        // Неделя беременности
        val week = AccountStorage.getPregnancyWeek(
            this,
            currentLogin
        ) ?: 1

        val weekText = TextView(this).apply {
            text = "Сейчас $week неделя беременности"
            textSize = 17f
            setTextColor(textColor)
            setPadding(0, dp(12), 0, dp(20))
        }

        content.addView(weekText)

        // Переключение дней
        val dateNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val previousButton = createArrow(
            R.drawable.arrow_left_large
        )

        dateText = TextView(this).apply {
            text = formatSelectedDate()
            textSize = 19f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val nextButton = createArrow(
            R.drawable.arrow_right_large
        )

        dateNavigation.addView(
            previousButton,
            LinearLayout.LayoutParams(
                dp(55),
                dp(50)
            )
        )

        dateNavigation.addView(
            dateText,
            LinearLayout.LayoutParams(
                0,
                dp(50),
                1f
            )
        )

        dateNavigation.addView(
            nextButton,
            LinearLayout.LayoutParams(
                dp(55),
                dp(50)
            )
        )

        content.addView(
            dateNavigation,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(20)
            }
        )

        // Анализы
        analysisContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(analysisContainer)

        // Самочувствие
        wellbeingContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(wellbeingContainer)

        // Предыдущий день
        previousButton.setOnClickListener {
            selectedCalendar.add(Calendar.DAY_OF_MONTH, -1)
            refreshSelectedDate()
        }

        // Следующий день
        nextButton.setOnClickListener {
            selectedCalendar.add(Calendar.DAY_OF_MONTH, 1)
            refreshSelectedDate()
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

        updateAnalysis()
        updateWellbeing()
    }

    // Стрелки из drawable
    private fun createArrow(
        iconResource: Int
    ): ImageView {

        return ImageView(this).apply {
            setImageResource(iconResource)

            // Цвет стрелки
            setColorFilter(
                Color.parseColor("#75445F")
            )

            scaleType = ImageView.ScaleType.CENTER_INSIDE

            setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
            )

            background = roundedBackground("#F8DDE7")

            isClickable = true
            isFocusable = true
        }
    }

    // Формат даты
    private fun formatSelectedDate(): String {
        return SimpleDateFormat(
            "dd.MM.yyyy",
            Locale.ROOT
        ).format(selectedCalendar.time)
    }

    // Дата для сравнения с сохранёнными записями
    private fun getSelectedDateKey(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.ROOT
        ).format(selectedCalendar.time)
    }

    // Обновление выбранной даты
    private fun refreshSelectedDate() {
        dateText.text = formatSelectedDate()

        updateAnalysis()
        updateWellbeing()
    }

    // Анализы за выбранный день
    private fun updateAnalysis() {

        analysisContainer.removeAllViews()

        addSectionTitle(
            analysisContainer,
            "Мои анализы"
        )

        val records = getAnalysisRecords()
        val selectedDate = getSelectedDateKey()

        var foundRecords = 0

        for (i in records.length() - 1 downTo 0) {

            val record = records.optJSONObject(i)
                ?: continue

            val recordDate = record.optString("date", "")

            if (recordDate == selectedDate) {

                foundRecords++

                addInfoCard(
                    analysisContainer,
                    formatAnalysisRecord(record)
                )
            }
        }

        if (foundRecords == 0) {
            addInfoCard(
                analysisContainer,
                "На этот день результаты анализов не сохранены."
            )
        }
    }

    // Самочувствие за выбранный день
    private fun updateWellbeing() {

        wellbeingContainer.removeAllViews()

        addSectionTitle(
            wellbeingContainer,
            "Моё самочувствие"
        )

        val records = WishesStorage.getWishesForDate(
            this,
            currentLogin,
            getSelectedDateKey()
        )

        if (records.isEmpty()) {

            addInfoCard(
                wellbeingContainer,
                "На этот день записи о самочувствии не сохранены."
            )

        } else {

            for (i in records.indices.reversed()) {

                addInfoCard(
                    wellbeingContainer,
                    "Запись о самочувствии\n\n${records[i]}"
                )
            }
        }
    }

    // Формирование текста анализов
    private fun formatAnalysisRecord(
        record: JSONObject
    ): String {

        val recordWeek = record.optInt("week", 0)
        val hemoglobin = record.optString("hemoglobin")
        val glucose = record.optString("glucose")
        val protein = record.optString("protein")

        return buildString {
            append("Неделя беременности: $recordWeek\n\n")
            append("Гемоглобин: $hemoglobin\n")
            append("Глюкоза: $glucose\n")
            append("Белок в моче: $protein")
        }
    }

    // Получение сохранённых анализов
    private fun getAnalysisRecords(): JSONArray {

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

            val saved = prefs.getString(key, "[]") ?: "[]"

            JSONArray(saved)

        } catch (e: Exception) {
            JSONArray()
        }
    }

    // Заголовки разделов
    private fun addSectionTitle(
        container: LinearLayout,
        titleText: String
    ) {

        val title = TextView(this).apply {
            text = titleText
            textSize = 21f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(12))
        }

        container.addView(title)
    }

    // Карточки информации
    private fun addInfoCard(
        container: LinearLayout,
        message: String
    ) {

        val card = TextView(this).apply {
            text = message
            textSize = 16f
            setTextColor(textColor)

            setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
            )

            background = roundedBackground("#FFFFFF")

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        container.addView(card)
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
            // Уже на экране календаря
        }

        addMenuItem(menu, R.drawable.first_aid_kit) {
            openScreen(AnalysisActivity::class.java)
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

    // Переходы между экранами
    private fun openScreen(screen: Class<*>) {

        val intent = Intent(this, screen)

        intent.putExtra(
            PregnancyWeekActivity.EXTRA_LOGIN,
            currentLogin
        )

        startActivity(intent)
        finish()
    }

    // Оформление карточек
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
