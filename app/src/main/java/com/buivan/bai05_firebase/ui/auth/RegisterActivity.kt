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

class RegisterActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val editFullName: TextInputEditText = findViewById(R.id.editFullName)
        val editEmail: TextInputEditText = findViewById(R.id.editEmail)
        val editPassword: TextInputEditText = findViewById(R.id.editPassword)
        val editConfirmPassword: TextInputEditText = findViewById(R.id.editConfirmPassword)
        val buttonRegister: Button = findViewById(R.id.buttonRegister)
        val progressRegister: ProgressBar = findViewById(R.id.progressRegister)
        val textGoLogin: TextView = findViewById(R.id.textGoLogin)

        textGoLogin.setOnClickListener {
            finish()
        }

        buttonRegister.setOnClickListener {
            val fullName = editFullName.text?.toString()?.trim().orEmpty()
            val email = editEmail.text?.toString()?.trim().orEmpty()
            val password = editPassword.text?.toString()?.trim().orEmpty()
            val confirmPassword = editConfirmPassword.text?.toString()?.trim().orEmpty()

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                toast("Vui lòng nhập đầy đủ thông tin")
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                toast("Email không hợp lệ")
                return@setOnClickListener
            }

            if (password.length < 6) {
                toast("Mật khẩu tối thiểu 6 ký tự")
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                toast("Mật khẩu nhập lại không khớp")
                return@setOnClickListener
            }

            viewModel.register(fullName, email, password)
        }

        viewModel.authState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressRegister.visibility = View.VISIBLE
                    buttonRegister.isEnabled = false
                }

                is UiState.Success -> {
                    progressRegister.visibility = View.GONE
                    buttonRegister.isEnabled = true
                    val homeIntent = Intent(this, HomeActivity::class.java)
                    homeIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(homeIntent)
                    finish()
                }

                is UiState.Error -> {
                    progressRegister.visibility = View.GONE
                    buttonRegister.isEnabled = true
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
