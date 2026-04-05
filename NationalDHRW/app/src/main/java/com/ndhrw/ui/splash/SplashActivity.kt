package com.ndhrw.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.R
import com.ndhrw.databinding.ActivitySplashBinding
import com.ndhrw.ui.MainActivity
import com.ndhrw.ui.auth.AuthActivity
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var sessionManager: SessionManager
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 2500)
    }

    private fun navigateNext() {
        // Strict check: Both Firebase AND local session must exist
        val intent = if (auth.currentUser != null && sessionManager.isLoggedIn) {
            Intent(this, MainActivity::class.java)
        } else {
            // If either is missing, ensure we are fully logged out
            auth.signOut()
            sessionManager.clearSession()
            sessionManager.isLoggedIn = false
            Intent(this, AuthActivity::class.java)
        }
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}
