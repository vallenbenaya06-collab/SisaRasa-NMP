package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.ubaya.sisarasa.databinding.ActivityRegisterBinding
import com.ubaya.sisarasa.models.User
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackToLogin.setOnClickListener { finish() }

        binding.btnRegister.setOnClickListener {
            val name = binding.edtRegName.text.toString().trim()
            val email = binding.edtRegEmail.text.toString().trim()
            val phone = binding.edtRegPhone.text.toString().trim()
            val password = binding.edtRegPassword.text.toString().trim()
            val confirm = binding.edtRegConfirmPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (email.indexOf("@") < 1 || email.indexOf(".") < 0) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            } else if (password.length < 6) {
                Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show()
            } else if (password != confirm) {
                Toast.makeText(this, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show()
            } else if (!binding.chkRegTerms.isChecked) {
                Toast.makeText(this, "Centang komitmen pengambilan pesanan terlebih dahulu", Toast.LENGTH_SHORT).show()
            } else {
                registerUser(name, email, phone, password)
            }
        }
    }

    private fun registerUser(name: String, email: String, phone: String, password: String) {
        binding.progressRegister.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false
        val url = ApiConfig.endpoint(this, "register.php")

        val req = object : StringRequest(
            Method.POST,
            url,
            { response ->
                binding.progressRegister.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        val user = Gson().fromJson(json.getJSONObject("data").toString(), User::class.java)
                        SessionManager(this).saveUser(user)
                        val msg = if (json.has("message")) json.getString("message") else "Registrasi berhasil"
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        val msg = if (json.has("message")) json.getString("message") else "Registrasi gagal"
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            {
                binding.progressRegister.visibility = View.GONE
                binding.btnRegister.isEnabled = true
                Toast.makeText(this, "Gagal menghubungi server API", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> = hashMapOf(
                "name" to name,
                "email" to email,
                "phone" to phone,
                "password" to password
            )
        }
        Volley.newRequestQueue(this).add(req)
    }
}
