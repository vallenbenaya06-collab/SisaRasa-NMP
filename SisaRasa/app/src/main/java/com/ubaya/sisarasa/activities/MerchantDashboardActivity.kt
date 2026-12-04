package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.adapters.MerchantBagManageAdapter
import com.ubaya.sisarasa.adapters.MerchantOrderAdapter
import com.ubaya.sisarasa.databinding.ActivityMerchantDashboardBinding
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.models.Reservation
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class MerchantDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMerchantDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMerchantDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarMerchantDash)
        binding.rvDashBags.layoutManager = LinearLayoutManager(this)
        binding.rvDashOrders.layoutManager = LinearLayoutManager(this)

        binding.fabAddRescueBag.setOnClickListener {
            startActivity(Intent(this, AddRescueBagActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    fun loadDashboard() {
        val user = SessionManager(this).getUser()
        if (user == null || user.merchant_id <= 0) {
            performLogout()
            return
        }

        binding.progressDash.visibility = View.VISIBLE
        val url = ApiConfig.endpoint(this, "get_merchant_dashboard.php?merchant_id=${user.merchant_id}")

        val req = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                binding.progressDash.visibility = View.GONE
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        val merchantObj = json.getJSONObject("merchant")
                        supportActionBar?.title = merchantObj.getString("name")

                        val summary = json.getJSONObject("summary")
                        val revenue = summary.getInt("revenue_recovered_idr")
                        val kg = summary.getDouble("kg_rescued")
                        val pending = summary.getInt("pending_count")
                        binding.txtDashRevenue.text = FormatUtils.toRupiah(revenue)
                        binding.txtDashStats.text = FormatUtils.twoDecimals(kg) + " kg • " + pending + " Pending"

                        val bagType = object : TypeToken<ArrayList<RescueBag>>() {}.type
                        val bags: ArrayList<RescueBag> = Gson().fromJson(
                            json.getJSONArray("rescue_bags").toString(),
                            bagType
                        )
                        binding.rvDashBags.adapter = MerchantBagManageAdapter(bags)

                        val orderType = object : TypeToken<ArrayList<Reservation>>() {}.type
                        val orders: ArrayList<Reservation> = Gson().fromJson(
                            json.getJSONArray("reservations").toString(),
                            orderType
                        )
                        binding.txtDashNoOrders.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
                        binding.rvDashOrders.adapter = MerchantOrderAdapter(orders)
                    }
                } catch (e: Exception) {
                    Log.e("MerchantDashboard", "Parse error: ${e.message}")
                }
            },
            {
                binding.progressDash.visibility = View.GONE
                Toast.makeText(this, "Gagal memuat dashboard mitra", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(req)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_merchant_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_merchant_refresh -> {
                loadDashboard()
                true
            }
            R.id.action_merchant_server -> {
                startActivity(Intent(this, ServerUrlActivity::class.java))
                true
            }
            R.id.action_merchant_logout -> {
                confirmLogout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari Akun?")
            .setMessage("Kamu yakin ingin keluar dari dashboard mitra sekarang?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ -> performLogout() }
            .show()
    }

    private fun performLogout() {
        SessionManager(this).logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
