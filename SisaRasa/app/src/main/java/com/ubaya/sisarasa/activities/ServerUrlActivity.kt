package com.ubaya.sisarasa.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ubaya.sisarasa.databinding.ActivityServerUrlBinding
import com.ubaya.sisarasa.utils.ApiConfig

class ServerUrlActivity : AppCompatActivity() {
    private lateinit var binding: ActivityServerUrlBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServerUrlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.edtServerUrl.setText(ApiConfig.getBaseUrl(this))

        binding.btnServerSave.setOnClickListener {
            ApiConfig.setBaseUrl(this, binding.edtServerUrl.text.toString())
            Toast.makeText(this, "URL API diperbarui: ${ApiConfig.getBaseUrl(this)}", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnServerReset.setOnClickListener {
            ApiConfig.setBaseUrl(this, ApiConfig.DEFAULT_BASE_URL)
            Toast.makeText(this, "Reset ke default emulator", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnServerCancel.setOnClickListener {
            finish()
        }
    }
}
