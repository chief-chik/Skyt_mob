
package com.example.skyt_mob

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PregnancyWeekActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LOGIN = "extra_login"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pregnancy_week)

        val login = intent.getStringExtra(EXTRA_LOGIN)

        if (login.isNullOrBlank()) {
            finish()
            return
        }

        val nameInput = findViewById<EditText>(R.id.etName)
        val weekPicker = findViewById<NumberPicker>(R.id.weekPicker)
        val saveButton = findViewById<Button>(R.id.btnSaveWeek)

        weekPicker.minValue = 1
        weekPicker.maxValue = 42
        weekPicker.wrapSelectorWheel = false
        weekPicker.value = 12

        // Если имя уже сохранено, показываем его в поле
        val oldName = AccountStorage.getName(this, login)
        if (!oldName.isNullOrBlank()) {
            nameInput.setText(oldName)
        }

        saveButton.setOnClickListener {

            val name = nameInput.text.toString().trim()
            val selectedWeek = weekPicker.value

            if (name.isBlank()) {
                Toast.makeText(
                    this,
                    "Введите ваше имя",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val nameSaved = AccountStorage.saveName(
                this,
                login,
                name
            )

            if (!nameSaved) {
                Toast.makeText(
                    this,
                    "Не удалось сохранить имя",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val weekSaved = AccountStorage.savePregnancyWeek(
                this,
                login,
                selectedWeek
            )

            if (weekSaved) {
                val nextIntent = Intent(
                    this,
                    MainMenuActivity::class.java
                )

                nextIntent.putExtra(EXTRA_LOGIN, login)
                startActivity(nextIntent)
                finish()

            } else {
                Toast.makeText(
                    this,
                    "Не удалось сохранить срок",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
