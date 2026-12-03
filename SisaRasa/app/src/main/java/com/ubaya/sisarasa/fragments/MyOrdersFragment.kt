package com.ubaya.sisarasa.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.activities.MainActivity
import com.ubaya.sisarasa.adapters.ReservationAdapter
import com.ubaya.sisarasa.databinding.FragmentMyOrdersBinding
import com.ubaya.sisarasa.models.Reservation
import com.ubaya.sisarasa.models.User
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class MyOrdersFragment : Fragment() {
    private lateinit var binding: FragmentMyOrdersBinding
    private val allOrders = ArrayList<Reservation>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvMyOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rgOrderFilter.setOnCheckedChangeListener { _, _ -> renderFilteredList() }
        binding.btnOrdersExplore.setOnClickListener {
            (activity as? MainActivity)?.openExploreTab()
        }
    }

    override fun onResume() {
        super.onResume()
        fetchOrders()
    }

    fun fetchOrders() {
        val ctx = context ?: return
        val user = SessionManager(ctx).getUser() ?: return

        binding.progressOrders.visibility = View.VISIBLE
        binding.layoutOrdersEmpty.visibility = View.GONE

        val url = ApiConfig.endpoint(ctx, "get_my_reservations.php?user_id=${user.id}")
        val queue = Volley.newRequestQueue(ctx)

        val request = StringRequest(
            Request.Method.GET,
            url,
            { response ->
                binding.progressOrders.visibility = View.GONE
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        if (json.has("user_stats") && !json.isNull("user_stats")) {
                            val statsObj = json.getJSONObject("user_stats")
                            val updatedUser = Gson().fromJson(statsObj.toString(), User::class.java)
                            SessionManager(ctx).saveUser(updatedUser)
                        }
                        val arr = json.getJSONArray("data")
                        val listType = object : TypeToken<ArrayList<Reservation>>() {}.type
                        val parsed: ArrayList<Reservation> = Gson().fromJson(arr.toString(), listType)
                        allOrders.clear()
                        allOrders.addAll(parsed)
                        renderFilteredList()
                    }
                } catch (e: Exception) {
                    Log.e("MyOrdersFragment", "Parse error: ${e.message}")
                }
            },
            { error ->
                binding.progressOrders.visibility = View.GONE
                binding.layoutOrdersEmpty.visibility = View.VISIBLE
                binding.txtOrdersEmpty.text = "Gagal memuat tiket dari server."
                Log.e("MyOrdersFragment", "Volley error: ${error.message}")
            }
        )
        queue.add(request)
    }

    private fun renderFilteredList() {
        val filtered = when (binding.rgOrderFilter.checkedRadioButtonId) {
            R.id.rbFilterReserved -> ArrayList(allOrders.filter { it.status == "RESERVED" })
            R.id.rbFilterCompleted -> ArrayList(allOrders.filter { it.status == "COMPLETED" })
            else -> ArrayList(allOrders)
        }

        binding.rvMyOrders.adapter = ReservationAdapter(filtered)
        binding.txtOrdersEmpty.text = getString(R.string.belum_ada_tiket_klaim_rescue)
        binding.layoutOrdersEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }
}
