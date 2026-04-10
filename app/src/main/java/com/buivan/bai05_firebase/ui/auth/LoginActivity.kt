package com.buivan.bai05_firebase.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState
import com.buivan.bai05_firebase.ui.home.HomeActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val editEmail: TextInputEditText = findViewById(R.id.editEmail)
        val editPassword: TextInputEditText = findViewById(R.id.editPassword)
        val buttonLogin: Button = findViewById(R.id.buttonLogin)
        val progressLogin: ProgressBar = findViewById(R.id.progressLogin)
        val textGoRegister: TextView = findViewById(R.id.textGoRegister)

        textGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        buttonLogin.setOnClickListener {
            val email = editEmail.text?.toString()?.trim().orEmpty()
            val password = editPassword.text?.toString()?.trim().orEmpty()

            if (email.isEmpty() || password.isEmpty()) {
                toast("Vui lòng nhập đầy đủ email và mật khẩu")
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Email không hợp lệ")
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        viewModel.authState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressLogin.visibility = View.VISIBLE
                    buttonLogin.isEnabled = false
                }

                is UiState.Success -> {
                    progressLogin.visibility = View.GONE
                    buttonLogin.isEnabled = true
                    val homeIntent = Intent(this, HomeActivity::class.java)
                    homeIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(homeIntent)
                    finish()
                }

                is UiState.Error -> {
                    progressLogin.visibility = View.GONE
                    buttonLogin.isEnabled = true
                    toast(state.message)
                }

                else -> Unit
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
