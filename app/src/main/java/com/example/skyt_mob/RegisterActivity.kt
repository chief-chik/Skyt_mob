
package com.example.skyt_mob
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val loginInput = findViewById<EditText>(R.id.etRegisterLogin)
        val passwordInput = findViewById<EditText>(R.id.etRegisterPassword)
        val repeatPasswordInput = findViewById<EditText>(R.id.etRepeatPassword)
        val createButton = findViewById<Button>(R.id.btnCreateAccount)

        createButton.setOnClickListener {

            val login = loginInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val repeatPassword = repeatPasswordInput.text.toString()

            if (login.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
                Toast.makeText(this, "Заполни все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 8) {
                Toast.makeText(this, "Пароль должен содержать минимум 8 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != repeatPassword) {
                Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val saved = AccountStorage.register(this, login, password)

            if (saved) {
                Toast.makeText(
                    this,
                    "Аккаунт успешно создан!",
                    Toast.LENGTH_LONG
                ).show()

                val intent = Intent(this, PregnancyWeekActivity::class.java)
                intent.putExtra(PregnancyWeekActivity.EXTRA_LOGIN, login)

                startActivity(intent)
                finish()

            } else {
                Toast.makeText(
                    this,
                    "Такой логин уже занят",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
