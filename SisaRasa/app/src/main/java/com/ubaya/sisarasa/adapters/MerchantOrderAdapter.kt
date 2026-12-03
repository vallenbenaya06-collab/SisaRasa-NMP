package com.ubaya.sisarasa.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.activities.MerchantDashboardActivity
import com.ubaya.sisarasa.databinding.CardMerchantOrderBinding
import com.ubaya.sisarasa.models.Reservation
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class MerchantOrderAdapter(
    private val orders: ArrayList<Reservation>
) : RecyclerView.Adapter<MerchantOrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: CardMerchantOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = CardMerchantOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val p = position
        val r = orders[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtMerchantOrderPin.text = "PIN: ${r.pickup_code}"
            txtMerchantOrderCustomer.text = "${r.customer_name} (${r.customer_phone})"
            txtMerchantOrderBag.text = "${r.quantity}x ${r.bag_name} • ${FormatUtils.toRupiah(r.total_paid_idr)}"
            val byocTxt = if (r.use_own_container == 1) "Bawa Wadah Sendiri" else "Kemasan Toko"
            txtMerchantOrderNote.text = "ETA: ${r.pickup_eta} • $byocTxt • Catatan: ${r.allergy_note}"

            when (r.status) {
                "RESERVED" -> {
                    txtMerchantOrderStatus.text = "MENUNGGU PICKUP"
                    txtMerchantOrderStatus.setTextColor(ctx.getColor(R.color.sr_urgent_amber))
                    layoutMerchantOrderActions.visibility = View.VISIBLE
                }
                "COMPLETED" -> {
                    txtMerchantOrderStatus.text = "SELESAI"
                    txtMerchantOrderStatus.setTextColor(ctx.getColor(R.color.sr_available_green))
                    layoutMerchantOrderActions.visibility = View.GONE
                }
                else -> {
                    txtMerchantOrderStatus.text = "DIBATALKAN"
                    txtMerchantOrderStatus.setTextColor(ctx.getColor(R.color.sr_discount_red))
                    layoutMerchantOrderActions.visibility = View.GONE
                }
            }

            btnMerchantApprove.setOnClickListener { verifyPickup(ctx as MerchantDashboardActivity, orders[p].id, "COMPLETE") }
            btnMerchantReject.setOnClickListener { verifyPickup(ctx as MerchantDashboardActivity, orders[p].id, "REJECT") }
        }
    }

    private fun verifyPickup(activity: MerchantDashboardActivity, reservationId: Int, action: String) {
        val user = SessionManager(activity).getUser()
        if (user != null) {
            val q = Volley.newRequestQueue(activity)
            val url = ApiConfig.endpoint(activity, "verify_pickup.php")
            val sr = object : StringRequest(
                Request.Method.POST,
                url,
                { response ->
                    try {
                        val json = JSONObject(response)
                        val msg = if (json.has("message")) json.getString("message") else ""
                        Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
                        activity.loadDashboard()
                    } catch (e: Exception) {
                        Toast.makeText(activity, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                    }
                },
                {
                    Toast.makeText(activity, "Gagal memverifikasi pickup", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams() = hashMapOf(
                    "merchant_id" to user.merchant_id.toString(),
                    "reservation_id" to reservationId.toString(),
                    "action" to action
                )
            }
            q.add(sr)
        }
    }
}
