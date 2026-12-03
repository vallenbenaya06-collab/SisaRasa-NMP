package com.ubaya.sisarasa.adapters

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.sisarasa.activities.MainActivity
import com.ubaya.sisarasa.databinding.CardReservationBinding
import com.ubaya.sisarasa.models.Reservation
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class ReservationAdapter(
    private val items: ArrayList<Reservation>
) : RecyclerView.Adapter<ReservationAdapter.OrderViewHolder>() {

    class OrderViewHolder(val binding: CardReservationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = CardReservationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val p = position
        val r = items[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtOrderMerchantName.text = r.merchant_name
            txtOrderBagDetails.text = "${r.quantity}x ${r.bag_name} (${r.food_saved_kg} kg)"
            txtOrderPickupCode.text = r.pickup_code
            txtOrderTotalPaid.text = FormatUtils.toRupiah(r.total_paid_idr)
            txtOrderSaved.text = "Hemat ${FormatUtils.toRupiah(r.money_saved_idr)}"
            txtOrderEta.text = "Ambil: ${r.pickup_eta}"

            val payLabel = if (r.payment_method == "QRIS_PREPAY") "QRIS (Simulasi)" else "Tunai di Kasir"
            val byocLabel = if (r.use_own_container == 1) "Bawa Wadah Sendiri (BYOC)" else "Kemasan Toko"
            txtOrderFlags.text = "$payLabel • $byocLabel"

            // Tiga badge status, hanya satu yang ditampilkan sesuai status tiket
            txtOrderStatus.visibility = View.GONE
            txtOrderStatusDone.visibility = View.GONE
            txtOrderStatusCancelled.visibility = View.GONE
            when (r.status) {
                "RESERVED" -> {
                    txtOrderStatus.text = "MENUNGGU PICKUP"
                    txtOrderStatus.visibility = View.VISIBLE
                    btnOrderCancel.visibility = View.VISIBLE
                    btnOrderReorder.visibility = View.GONE
                }
                "COMPLETED" -> {
                    txtOrderStatusDone.text = "SELESAI DISELAMATKAN"
                    txtOrderStatusDone.visibility = View.VISIBLE
                    btnOrderCancel.visibility = View.GONE
                    btnOrderReorder.visibility = View.VISIBLE
                }
                else -> {
                    txtOrderStatusCancelled.text = "DIBATALKAN"
                    txtOrderStatusCancelled.visibility = View.VISIBLE
                    btnOrderCancel.visibility = View.GONE
                    btnOrderReorder.visibility = View.GONE
                }
            }

            btnOrderReorder.setOnClickListener {
                (ctx as? MainActivity)?.openExploreTab()
            }

            // Implicit Intent: Google Maps
            btnOrderMaps.setOnClickListener {
                val uri = Uri.parse("geo:0,0?q=${r.merchant_lat},${r.merchant_lng}(${Uri.encode(r.merchant_name)})")
                try {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(ctx, "Aplikasi peta tidak tersedia", Toast.LENGTH_SHORT).show()
                }
            }

            // Implicit Intent: Share Ticket
            btnOrderShare.setOnClickListener {
                val shareText = "Aku baru saja menyelamatkan ${r.quantity}x ${r.bag_name} di ${r.merchant_name} lewat SisaRasa! " +
                    "Hemat ${FormatUtils.toRupiah(r.money_saved_idr)} (${r.food_saved_kg} kg pangan diselamatkan). PIN Pickup: ${r.pickup_code}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                ctx.startActivity(Intent.createChooser(sendIntent, "Bagikan Tiket SisaRasa"))
            }

            btnOrderCancel.setOnClickListener {
                AlertDialog.Builder(ctx)
                    .setTitle("Batalkan Tiket ${r.pickup_code}?")
                    .setMessage("Kuota ${r.quantity} paket akan langsung dikembalikan ke ${r.merchant_name} agar bisa diselamatkan pengguna lain.")
                    .setPositiveButton("Ya, Batalkan") { _, _ ->
                        val user = SessionManager(ctx).getUser()
                        if (user != null) {
                            val q = Volley.newRequestQueue(ctx)
                            val url = ApiConfig.endpoint(ctx, "cancel_reservation.php")
                            val sr = object : StringRequest(
                                Request.Method.POST,
                                url,
                                { response ->
                                    try {
                                        val json = JSONObject(response)
                                        val msg = if (json.has("message")) json.getString("message") else ""
                                        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                                        if (json.getString("result") == "SUCCESS") {
                                            items[p].status = "CANCELLED"
                                            notifyItemChanged(p)
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(ctx, "Gagal memproses pembatalan", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                {
                                    Toast.makeText(ctx, "Koneksi server bermasalah", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                override fun getParams() = hashMapOf(
                                    "reservation_id" to items[p].id.toString(),
                                    "user_id" to user.id.toString()
                                )
                            }
                            q.add(sr)
                        }
                    }
                    .setNegativeButton("Tutup", null)
                    .show()
            }
        }
    }
}
