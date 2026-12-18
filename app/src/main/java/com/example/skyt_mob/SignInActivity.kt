
package com.example.skyt_mob

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignInActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        val loginInput = findViewById<EditText>(R.id.etLogin)
        val passwordInput = findViewById<EditText>(R.id.etPassword)
        val signInButton = findViewById<Button>(R.id.btnSignIn)

        signInButton.setOnClickListener {

            val login = loginInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Заполни все поля",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!AccountStorage.accountExists(this, login)) {
                Toast.makeText(
                    this,
                    "Сначала создай аккаунт",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (AccountStorage.login(this, login, password)) {

                Toast.makeText(
                    this,
                    "Вход выполнен!",
                    Toast.LENGTH_SHORT
                ).show()

                val savedWeek = AccountStorage.getPregnancyWeek(
                    this,
                    login
                )

                val destination = if (savedWeek == null || savedWeek !in 1..42) {
                    PregnancyWeekActivity::class.java
                } else {
                    MainMenuActivity::class.java
                }

                val intent = Intent(this, destination)
                intent.putExtra(PregnancyWeekActivity.EXTRA_LOGIN, login)

                startActivity(intent)
                finish()

            } else {
                Toast.makeText(
                    this,
                    "Неверный логин или пароль",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
