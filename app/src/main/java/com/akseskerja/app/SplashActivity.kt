package com.akseskerja.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.akseskerja.app.base.BaseActivity

class SplashActivity : BaseActivity() {

    private var routed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        val delay = if (store.reduceMotion) 250L else 1300L
        Handler(Looper.getMainLooper()).postDelayed({ route() }, delay)
    }

    private fun route() {
        if (routed || isFinishing) return
        routed = true
        val destination = when {
            !store.onboarded -> OnboardingActivity::class.java
            !store.loggedIn -> LoginActivity::class.java
            else -> MainActivity::class.java
        }
        startActivity(Intent(this, destination))
        finish()
    }
}
