package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ubaya.sisarasa.databinding.ActivitySplashBinding
import com.ubaya.sisarasa.utils.SessionManager

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = SessionManager(this).getUser()
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
        } else if (user.role == "merchant") {
            startActivity(Intent(this, MerchantDashboardActivity::class.java))
        } else {
            startActivity(Intent(this, MainActivity::class.java))
        }
        finish()
    }
}
