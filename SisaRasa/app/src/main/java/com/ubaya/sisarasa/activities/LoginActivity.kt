package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.ubaya.sisarasa.databinding.ActivityLoginBinding
import com.ubaya.sisarasa.models.User
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnDemoCustomer.setOnClickListener {
            binding.edtLoginEmail.setText("iori@ubaya.ac.id")
            binding.edtLoginPassword.setText("123456")
            Toast.makeText(this, "Akun Iori (UBAYA) diisi. Klik Masuk Sekarang!", Toast.LENGTH_SHORT).show()
        }

        binding.btnDemoUnair.setOnClickListener {
            binding.edtLoginEmail.setText("kyo@unair.ac.id")
            binding.edtLoginPassword.setText("123456")
            Toast.makeText(this, "Akun Kyo (UNAIR) diisi. Klik Masuk Sekarang!", Toast.LENGTH_SHORT).show()
        }

        binding.btnDemoMerchant.setOnClickListener {
            binding.edtLoginEmail.setText("terry@tenggilisbakery.id")
            binding.edtLoginPassword.setText("123456")
            Toast.makeText(this, "Akun Terry (Mitra Toko) diisi. Klik Masuk Sekarang!", Toast.LENGTH_SHORT).show()
        }

        binding.btnServerSettings.setOnClickListener {
            startActivity(Intent(this, ServerUrlActivity::class.java))
        }

        binding.btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.edtLoginEmail.text.toString().trim()
            val password = binding.edtLoginPassword.text.toString().trim()
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            performLogin(email, password)
        }
    }

    private fun performLogin(email: String, password: String) {
        binding.progressLogin.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        val url = ApiConfig.endpoint(this, "login.php")
        val req = object : StringRequest(
            Method.POST,
            url,
            { response ->
                binding.progressLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        val user = Gson().fromJson(json.getJSONObject("data").toString(), User::class.java)
                        SessionManager(this).saveUser(user)
                        Toast.makeText(this, "Selamat datang, ${user.name}", Toast.LENGTH_SHORT).show()
                        val next = if (user.role == "merchant") {
                            MerchantDashboardActivity::class.java
                        } else {
                            MainActivity::class.java
                        }
                        startActivity(Intent(this, next))
                        finish()
                    } else {
                        val msg = if (json.has("message")) json.getString("message") else "Login gagal"
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("LoginActivity", "Parse error: ${e.message}")
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                binding.progressLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                Toast.makeText(
                    this,
                    "Gagal terhubung ke ${ApiConfig.getBaseUrl(this)}. Cek XAMPP atau URL API.",
                    Toast.LENGTH_LONG
                ).show()
                Log.e("LoginActivity", "Volley error: ${error.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> = hashMapOf(
                "email" to email,
                "password" to password
            )
        }
        Volley.newRequestQueue(this).add(req)
    }
}
