package com.buivan.bai05_firebase.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.auth.LoginActivity
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.common.UiState

class ProfileActivity : AppCompatActivity() {

    private val viewModel: ProfileViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val buttonBack: Button = findViewById(R.id.buttonBack)
        val buttonLogout: Button = findViewById(R.id.buttonLogout)
        val textFullName: TextView = findViewById(R.id.textFullName)
        val textEmail: TextView = findViewById(R.id.textEmail)
        val textRole: TextView = findViewById(R.id.textRole)
        val progressProfile: ProgressBar = findViewById(R.id.progressProfile)

        buttonBack.setOnClickListener { finish() }

        buttonLogout.setOnClickListener {
            viewModel.logout()
            val loginIntent = Intent(this, LoginActivity::class.java)
            loginIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(loginIntent)
            finish()
        }

        viewModel.profileState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    progressProfile.visibility = View.VISIBLE
                }

                is UiState.Success -> {
                    progressProfile.visibility = View.GONE
                    textFullName.text = "Họ tên: " + state.data.fullName
                    textEmail.text = "Email: " + state.data.email
                    textRole.text = "Vai trò: " + state.data.role
                }

                is UiState.Error -> {
                    progressProfile.visibility = View.GONE
                    toast(state.message)
                }

                else -> Unit
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfile()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
