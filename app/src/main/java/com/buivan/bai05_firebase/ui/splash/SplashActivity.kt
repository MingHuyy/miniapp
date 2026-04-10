package com.buivan.bai05_firebase.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.buivan.bai05_firebase.R
import com.buivan.bai05_firebase.ui.auth.LoginActivity
import com.buivan.bai05_firebase.ui.common.AppViewModelFactory
import com.buivan.bai05_firebase.ui.home.HomeActivity
import com.buivan.bai05_firebase.util.FirebaseRuntime

class SplashActivity : AppCompatActivity() {

    private val viewModel: SplashViewModel by viewModels { AppViewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        if (!FirebaseRuntime.isInitialized) {
            Toast.makeText(this, FirebaseRuntime.NOT_CONFIGURED_MESSAGE, Toast.LENGTH_LONG).show()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (viewModel.hasLoggedInUser()) {
                startActivity(Intent(this, HomeActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 1200)
    }
}
