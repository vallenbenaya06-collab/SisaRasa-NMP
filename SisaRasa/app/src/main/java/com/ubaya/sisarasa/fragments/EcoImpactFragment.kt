package com.ubaya.sisarasa.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.ubaya.sisarasa.activities.EcoImpactDetailActivity
import com.ubaya.sisarasa.activities.LoginActivity
import com.ubaya.sisarasa.databinding.FragmentEcoImpactBinding
import com.ubaya.sisarasa.models.User
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class EcoImpactFragment : Fragment() {
    private lateinit var binding: FragmentEcoImpactBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEcoImpactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardImpactHero.setOnClickListener { openImpactDetail("rank") }

        binding.btnShareImpact.setOnClickListener { shareImpact() }

        binding.btnImpactLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Keluar dari Akun?")
                .setMessage("Kamu yakin ingin keluar dari akun SisaRasa sekarang?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ ->
                    SessionManager(requireContext()).logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .show()
        }
    }

    private fun openImpactDetail(focus: String) {
        val intent = Intent(requireContext(), EcoImpactDetailActivity::class.java)
        intent.putExtra(EcoImpactDetailActivity.EXTRA_FOCUS, focus)
        startActivity(intent)
    }

    private fun shareImpact() {
        val ctx = context ?: return
        val u = SessionManager(ctx).getUser() ?: return
        val co2 = FormatUtils.twoDecimals(u.saved_food_kg * 2.5)
        val msg = "Saya sudah menyelamatkan ${u.saved_meals_count} porsi pangan surplus (${u.saved_food_kg} kg), " +
            "mencegah $co2 kg emisi CO2e & ${u.saved_plastic_count} kemasan plastik, serta berhemat ${FormatUtils.toRupiah(u.saved_money_idr)} di SisaRasa!"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
        startActivity(Intent.createChooser(sendIntent, "Bagikan Jejak Eco-Impact"))
    }

    override fun onResume() {
        super.onResume()
        renderStatsFromSession()
        refreshStatsFromServer()
    }

    fun refreshStatsFromServer() {
        val ctx = context ?: return
        val user = SessionManager(ctx).getUser() ?: return
        val url = ApiConfig.endpoint(ctx, "get_my_reservations.php?user_id=${user.id}")

        val req = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        if (json.has("user_stats") && !json.isNull("user_stats")) {
                            val statsObj = json.getJSONObject("user_stats")
                            val updated = Gson().fromJson(statsObj.toString(), User::class.java)
                            SessionManager(ctx).saveUser(updated)
                            renderStatsFromSession()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("EcoImpactFragment", "Parse error: ${e.message}")
                }
            },
            { error ->
                Log.e("EcoImpactFragment", "Volley error: ${error.message}")
            }
        )
        Volley.newRequestQueue(ctx).add(req)
    }

    private fun renderStatsFromSession() {
        val ctx = context ?: return
        val u = SessionManager(ctx).getUser() ?: return

        binding.txtImpactUserName.text = u.name
        binding.txtStatMeals.text = "${u.saved_meals_count} Porsi"
        binding.txtStatKg.text = FormatUtils.twoDecimals(u.saved_food_kg) + " kg"
        val co2Kg = u.saved_food_kg * 2.5
        binding.txtStatCo2.text = FormatUtils.twoDecimals(co2Kg) + " kg"
        binding.txtStatCo2Sub.text = "Emisi CO2e Dicegah"
        binding.txtStatPlastic.text = "${u.saved_plastic_count} Wadah"
        binding.txtStatMoney.text = FormatUtils.toRupiah(u.saved_money_idr)

        val meals = u.saved_meals_count
        var rank = "Penjaga Pangan Pemula"
        if (meals >= 10) {
            rank = "Duta Zero-Waste Surabaya"
        } else if (meals >= 5) {
            rank = "Penyelamat Pangan Andal"
        }
        binding.txtImpactRankLabel.text = rank
        binding.progressHeroRank.max = 10
        binding.progressHeroRank.progress = if (meals > 10) 10 else meals
    }
}
