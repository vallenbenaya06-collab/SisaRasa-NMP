package com.ubaya.sisarasa.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.sisarasa.activities.AddRescueBagActivity
import com.ubaya.sisarasa.activities.MerchantDashboardActivity
import com.ubaya.sisarasa.databinding.CardMerchantBagManageBinding
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class MerchantBagManageAdapter(
    private val bags: ArrayList<RescueBag>
) : RecyclerView.Adapter<MerchantBagManageAdapter.ManageViewHolder>() {

    class ManageViewHolder(val binding: CardMerchantBagManageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManageViewHolder {
        val binding = CardMerchantBagManageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ManageViewHolder(binding)
    }

    override fun getItemCount(): Int = bags.size

    override fun onBindViewHolder(holder: ManageViewHolder, position: Int) {
        val p = position
        val bag = bags[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtManageBagName.text = bag.bag_name
            txtManageBagPrice.text = "${FormatUtils.toRupiah(bag.rescue_price_idr)} • ${bag.pickup_window}"
            txtManageQuota.text = bag.quota_available.toString()

            btnManageMinus.setOnClickListener {
                if (bag.quota_available > 0) {
                    bag.quota_available--
                    txtManageQuota.text = bag.quota_available.toString()
                }
            }

            btnManagePlus.setOnClickListener {
                bag.quota_available++
                txtManageQuota.text = bag.quota_available.toString()
            }

            btnManageSave.setOnClickListener {
                val user = SessionManager(ctx).getUser()
                if (user != null) {
                    val q = Volley.newRequestQueue(ctx)
                    val url = ApiConfig.endpoint(ctx, "save_rescue_bag.php")
                    val sr = object : StringRequest(
                        Request.Method.POST,
                        url,
                        { response ->
                            try {
                                val json = JSONObject(response)
                                val msg = if (json.has("message")) json.getString("message") else ""
                                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(ctx, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                            }
                        },
                        {
                            Toast.makeText(ctx, "Gagal menyimpan kuota", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        override fun getParams() = hashMapOf(
                            "merchant_id" to user.merchant_id.toString(),
                            "bag_id" to bags[p].id.toString(),
                            "quota_available" to bags[p].quota_available.toString()
                        )
                    }
                    q.add(sr)
                }
            }

            btnManageEdit.setOnClickListener {
                val intent = Intent(ctx, AddRescueBagActivity::class.java)
                intent.putExtra(AddRescueBagActivity.EXTRA_EDIT_BAG, bags[p])
                ctx.startActivity(intent)
            }

            btnManageDelete.setOnClickListener {
                AlertDialog.Builder(ctx)
                    .setTitle("Hapus Paket?")
                    .setMessage("Paket \"${bags[p].bag_name}\" akan dihapus permanen.")
                    .setPositiveButton("Ya, Hapus") { _, _ ->
                        val user = SessionManager(ctx).getUser()
                        if (user != null) {
                            val q = Volley.newRequestQueue(ctx)
                            val url = ApiConfig.endpoint(ctx, "delete_rescue_bag.php")
                            val sr = object : StringRequest(
                                Request.Method.POST,
                                url,
                                { response ->
                                    try {
                                        val json = JSONObject(response)
                                        Toast.makeText(ctx, json.getString("message"), Toast.LENGTH_LONG).show()
                                        if (json.getString("result") == "SUCCESS") {
                                            (ctx as MerchantDashboardActivity).loadDashboard()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(ctx, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                {
                                    Toast.makeText(ctx, "Gagal menghapus paket", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                override fun getParams() = hashMapOf(
                                    "merchant_id" to user.merchant_id.toString(),
                                    "bag_id" to bags[p].id.toString()
                                )
                            }
                            q.add(sr)
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }
}
