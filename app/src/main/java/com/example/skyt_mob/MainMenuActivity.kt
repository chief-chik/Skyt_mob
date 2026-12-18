
package com.example.skyt_mob

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainMenuActivity : AppCompatActivity() {

    private var currentLogin: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        val login = intent.getStringExtra(
            PregnancyWeekActivity.EXTRA_LOGIN
        )

        if (login.isNullOrBlank()) {
            finish()
            return
        }

        currentLogin = login

        val week = AccountStorage.getPregnancyWeek(this, login)

        if (week == null || week !in 1..42) {
            val nextIntent = Intent(
                this,
                PregnancyWeekActivity::class.java
            )

            nextIntent.putExtra(
                PregnancyWeekActivity.EXTRA_LOGIN,
                login
            )

            startActivity(nextIntent)
            finish()
            return
        }

        val weekText = findViewById<TextView>(
            R.id.tvPregnancyWeek
        )

        val adviceCards = findViewById<LinearLayout>(
            R.id.adviceCards
        )

        weekText.text = "Сейчас $week неделя беременности"

        showAdviceCards(adviceCards, week)
        setupWishes()

        // Главная
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            // Уже на главном экране
        }

        // Календарь
        findViewById<LinearLayout>(R.id.navCalendar).setOnClickListener {

            val calendarIntent = Intent(
                this@MainMenuActivity,
                CalendarActivity::class.java
            )

            calendarIntent.putExtra(
                PregnancyWeekActivity.EXTRA_LOGIN,
                currentLogin
            )

            startActivity(calendarIntent)
        }

        // Анализы
        findViewById<LinearLayout>(R.id.navAnalysis).setOnClickListener {

            val intent = Intent(
                this,
                AnalysisActivity::class.java
            )

            intent.putExtra(
                PregnancyWeekActivity.EXTRA_LOGIN,
                login
            )

            startActivity(intent)
        }

        // Настройки
        findViewById<LinearLayout>(R.id.navSettings).setOnClickListener {

            val intent = Intent(
                this,
                SettingsActivity::class.java
            )

            intent.putExtra(
                PregnancyWeekActivity.EXTRA_LOGIN,
                login
            )

            startActivity(intent)
        }
    }

    private fun setupWishes() {
        val wishInput = findViewById<EditText>(R.id.etWish)
        val saveButton = findViewById<Button>(R.id.btnSaveWish)
        val wishStatus = findViewById<TextView>(R.id.tvWishStatus)

        saveButton.setOnClickListener {

            val wish = wishInput.text.toString().trim()

            if (wish.isBlank()) {
                wishStatus.text = "Сначала опишите своё самочувствие"
                return@setOnClickListener
            }

            val saved = WishesStorage.addWish(
                this,
                currentLogin,
                wish
            )

            if (saved) {
                wishInput.text.clear()
                wishStatus.text = "Запись сохранена"
            } else {
                wishStatus.text = "Не удалось сохранить запись"
            }
        }
    }

    private fun showAdviceCards(
        container: LinearLayout,
        week: Int
    ) {
        container.removeAllViews()

        val advice = when (week) {

            in 1..7 -> listOf(
                "Наблюдение" to
                        "Запланируйте консультацию врача и обсудите дальнейшее наблюдение беременности.",

                "Отдых" to
                        "Старайтесь соблюдать удобный режим сна и находить время для отдыха.",

                "Питание" to
                        "Питайтесь разнообразно и регулярно. Выбирайте привычные продукты, которые хорошо переносите.",

                "Важные вопросы" to
                        "Принимайте лекарства и витамины только после согласования с медицинским специалистом."
            )

            in 8..19 -> listOf(
                "Питание" to
                        "Старайтесь включать в рацион разные группы продуктов. Обсудите особенности питания с врачом.",

                "Вода" to
                        "Поддерживайте комфортный питьевой режим, если врач не рекомендовал ограничений.",

                "Активность" to
                        "Обсудите с врачом подходящую физическую активность и прогулки.",

                "Обследования" to
                        "Не пропускайте плановые консультации и обследования."
            )

            in 20..42 -> listOf(
                "Отдых" to
                        "Чередуйте повседневные дела с перерывами и отдыхом.",

                "Комфорт" to
                        "Подбирайте удобное положение для сна и отдыха.",

                "Подготовка" to
                        "Обсудите с врачом план подготовки к родам и необходимые обследования.",

                "Поддержка" to
                        "Обсудите с близкими, какая помощь и поддержка вам могут понадобиться."
            )

            else -> emptyList()
        }

        advice.forEach { item ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.TOP
                setPadding(dp(16), dp(16), dp(16), dp(20))

                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(18).toFloat()
                    setStroke(
                        dp(1),
                        Color.parseColor("#D9B7C7")
                    )
                }

                minimumHeight = dp(220)
            }

            val title = TextView(this).apply {
                text = item.first
                textSize = 21f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                includeFontPadding = false

                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#75445F"))
                    cornerRadius = dp(12).toFloat()
                }
            }

            val description = TextView(this).apply {
                text = item.second
                textSize = 16f
                setTextColor(Color.parseColor("#3D2430"))
                setLineSpacing(dp(5).toFloat(), 1f)
                setPadding(dp(2), dp(16), dp(2), 0)
                gravity = Gravity.TOP
            }

            card.addView(
                title,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            card.addView(
                description,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val params = LinearLayout.LayoutParams(
                dp(270),
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(14)
            }

            container.addView(card, params)
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}
