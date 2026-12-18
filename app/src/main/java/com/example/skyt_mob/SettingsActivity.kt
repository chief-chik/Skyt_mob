
package com.example.skyt_mob

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.security.SecureRandom
import java.util.Locale

// Хранение настройки звука
object AppSoundSettings {

    private const val PREFS_NAME = "skyt_settings"
    private const val SOUND_KEY = "sound_enabled"

    fun isSoundEnabled(context: Context): Boolean {
        return context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).getBoolean(SOUND_KEY, true)
    }

    fun setSoundEnabled(
        context: Context,
        enabled: Boolean
    ) {
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(SOUND_KEY, enabled)
            .apply()
    }
}

// Создание и хранение кода партнёра
object PartnerCodeStorage {

    private const val PREFS_NAME = "skyt_partner_codes"

    private const val CHARACTERS =
        "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private const val CODE_LENGTH = 16

    private val secureRandom = SecureRandom()

    @Synchronized
    fun getOrCreateCode(
        context: Context,
        login: String
    ): String? {

        if (login.isBlank()) {
            return null
        }

        return try {

            val prefs = context.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )

            val encodedLogin = Base64.encodeToString(
                login.trim()
                    .lowercase(Locale.ROOT)
                    .toByteArray(),
                Base64.NO_WRAP
            )

            val key = "partner_$encodedLogin"

            // Проверяем, существует ли код
            val existingCode = prefs.getString(key, null)

            if (
                !existingCode.isNullOrBlank() &&
                existingCode.length == CODE_LENGTH
            ) {
                return existingCode
            }

            // Получаем уже используемые коды
            val existingCodes = prefs.all.values
                .filterIsInstance<String>()
                .toSet()

            // Генерируем новый уникальный код
            var newCode: String

            do {
                newCode = buildString {
                    repeat(CODE_LENGTH) {
                        append(
                            CHARACTERS[
                                secureRandom.nextInt(CHARACTERS.length)
                            ]
                        )
                    }
                }
            } while (newCode in existingCodes)

            // Сохраняем код
            val saved = prefs.edit()
                .putString(key, newCode)
                .commit()

            if (saved) newCode else null

        } catch (e: Exception) {
            null
        }
    }
}

class SettingsActivity : AppCompatActivity() {

    private var currentLogin = ""

    private val textColor = Color.parseColor("#654653")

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
            setBackgroundColor(Color.parseColor("#FFF3F5"))
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        // Заголовок
        val title = TextView(this).apply {
            text = "Настройки"
            textSize = 28f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
        }

        content.addView(title)

        // Имя пользователя
        addSectionTitle(content, "Моё имя")

        val nameInput = EditText(this).apply {
            hint = "Введите ваше имя"
            textSize = 17f
            setTextColor(textColor)
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = roundedBackground("#FFFFFF")

            setText(
                AccountStorage.getName(
                    this@SettingsActivity,
                    currentLogin
                ) ?: ""
            )
        }

        content.addView(
            nameInput,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            )
        )

        // Автоматическое сохранение имени
        nameInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                val newName = s.toString().trim()

                if (newName.isNotBlank()) {
                    AccountStorage.saveName(
                        this@SettingsActivity,
                        currentLogin,
                        newName
                    )
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Неделя беременности
        addSectionTitle(content, "Неделя беременности")

        val weekPicker = NumberPicker(this).apply {
            minValue = 1
            maxValue = 42
            wrapSelectorWheel = false

            value = AccountStorage.getPregnancyWeek(
                this@SettingsActivity,
                currentLogin
            ) ?: 1

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(130)
            )
        }

        content.addView(weekPicker)

        // Автоматическое сохранение недели
        weekPicker.setOnValueChangedListener {
                _, _, newValue ->

            AccountStorage.savePregnancyWeek(
                this@SettingsActivity,
                currentLogin,
                newValue
            )
        }

        // Переключатель звука
        val soundSwitch = Switch(this).apply {
            text = "Звук в приложении"
            textSize = 17f
            setTextColor(textColor)

            isChecked = AppSoundSettings.isSoundEnabled(
                this@SettingsActivity
            )

            setPadding(0, dp(20), 0, dp(8))
        }

        content.addView(soundSwitch)

        soundSwitch.setOnCheckedChangeListener { _, isChecked ->

            AppSoundSettings.setSoundEnabled(
                this,
                isChecked
            )
        }

        // Ссылка для партнёра
        addSectionTitle(content, "Ссылка для партнёра")

        val partnerCode = PartnerCodeStorage.getOrCreateCode(
            this,
            currentLogin
        )

        val partnerCodeText = TextView(this).apply {
            text = partnerCode
                ?: "Не удалось создать код. Попробуйте открыть настройки снова."

            textSize = 19f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER

            setPadding(
                dp(12),
                dp(18),
                dp(12),
                dp(18)
            )

            background = roundedBackground("#FFFFFF")

            letterSpacing = 0.12f
        }

        content.addView(
            partnerCodeText,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // Кнопка выхода из аккаунта
        val logoutButton = Button(this).apply {
            text = "Выйти из аккаунта"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = roundedBackground("#75445F")

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(28)
            }
        }

        content.addView(logoutButton)

        logoutButton.setOnClickListener {
            logout()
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

        // Нижнее меню
        root.addView(createBottomMenu())

        setContentView(root)
    }

    // Выход из аккаунта
    private fun logout() {

        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    // Заголовки разделов
    private fun addSectionTitle(
        container: LinearLayout,
        text: String
    ) {

        val heading = TextView(this).apply {
            this.text = text
            textSize = 20f
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(20), 0, dp(12))
        }

        container.addView(heading)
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
            openScreen(AnalysisActivity::class.java)
        }

        addMenuItem(menu, R.drawable.setting_icon) {
            // Уже на экране настроек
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

    // Переход между экранами
    private fun openScreen(screen: Class<*>) {

        val intent = Intent(this, screen)

        intent.putExtra(
            PregnancyWeekActivity.EXTRA_LOGIN,
            currentLogin
        )

        startActivity(intent)
        finish()
    }

    // Оформление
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
