package com.ubaya.sisarasa.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.activities.MerchantDetailActivity
import com.ubaya.sisarasa.databinding.CardMerchantBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.utils.FormatUtils
import java.util.Calendar

class MerchantAdapter(private val merchants: ArrayList<Merchant>) :
    RecyclerView.Adapter<MerchantAdapter.MerchantViewHolder>() {

    class MerchantViewHolder(val binding: CardMerchantBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MerchantViewHolder {
        val binding = CardMerchantBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MerchantViewHolder(binding)
    }

    override fun getItemCount(): Int = merchants.size

    override fun onBindViewHolder(holder: MerchantViewHolder, position: Int) {
        val m = merchants[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtMerchantName.text = m.name
            txtMerchantLocation.text = "${m.category} • ${m.district}, ${m.city}"
            txtDiscountBadge.text = if (m.max_discount_percent > 0) "Hemat s/d ${m.max_discount_percent}%" else "Surplus Harian"
            txtFavoriteBadge.visibility = if (m.rating >= 4.9) View.VISIBLE else View.GONE
            txtRatingBadge.text = "★ ${m.rating}"
            val remainingMin = minutesUntilClosing(m.closing_time)
            if (remainingMin >= 1 && remainingMin <= 120) {
                txtClosingTime.text = "Tutup $remainingMin menit lagi"
                txtClosingTime.setTextColor(ctx.getColor(R.color.sr_urgent_amber))
            } else {
                txtClosingTime.text = "Ambil sebelum ${m.closing_time} WIB"
                txtClosingTime.setTextColor(ctx.getColor(R.color.sr_muted_gray))
            }
            txtLowestPrice.text = if (m.lowest_price_idr > 0) {
                "Mulai ${FormatUtils.toRupiah(m.lowest_price_idr)}"
            } else {
                "Belum ada paket"
            }

            if (m.total_quota >= 1 && m.total_quota <= 2) {
                txtQuotaBadgeLow.text = "Tinggal ${m.total_quota} lagi!"
                txtQuotaBadge.visibility = View.GONE
                txtQuotaBadgeLow.visibility = View.VISIBLE
                txtQuotaBadgeSoldOut.visibility = View.GONE
            } else if (m.total_quota > 2) {
                txtQuotaBadge.text = "Sisa ${m.total_quota} Porsi"
                txtQuotaBadge.visibility = View.VISIBLE
                txtQuotaBadgeLow.visibility = View.GONE
                txtQuotaBadgeSoldOut.visibility = View.GONE
            } else {
                txtQuotaBadgeSoldOut.text = "Habis Malam Ini"
                txtQuotaBadge.visibility = View.GONE
                txtQuotaBadgeLow.visibility = View.GONE
                txtQuotaBadgeSoldOut.visibility = View.VISIBLE
            }

            txtHalalBadge.visibility = if (m.is_halal == 1) View.VISIBLE else View.GONE
            if (m.allows_byoc == 1) {
                txtByocBadge.visibility = View.VISIBLE
                txtByocBadge.text = "BYOC -${FormatUtils.toRupiah(m.byoc_discount_idr)}"
            } else {
                txtByocBadge.visibility = View.GONE
            }

            // Week 11 Nested JSON preview from composition ArrayList<RescueBag>
            val bagNames = m.rescue_bags.joinToString(", ") { it.bag_name }
            txtBagsPreview.text = if (bagNames.isNotEmpty()) {
                "Rescue Bag: $bagNames"
            } else {
                m.story
            }

            if (m.image_url.isNotEmpty()) {
                Picasso.get()
                    .load(m.image_url)
                    .placeholder(R.drawable.ic_bag_placeholder)
                    .error(R.drawable.ic_bag_placeholder)
                    .into(imgMerchantCover)
            } else {
                imgMerchantCover.setImageResource(R.drawable.ic_bag_placeholder)
            }

            val openDetail = View.OnClickListener {
                val intent = Intent(ctx, MerchantDetailActivity::class.java)
                intent.putExtra(MerchantDetailActivity.EXTRA_MERCHANT, m)
                ctx.startActivity(intent)
            }
            cardMerchantRoot.setOnClickListener(openDetail)
            btnViewMerchant.setOnClickListener(openDetail)
        }
    }

    private fun minutesUntilClosing(closingTime: String): Int {
        val parts = closingTime.trim().split(":")
        if (parts.size < 2) return -1
        val closeHour = parts[0].trim().toInt()
        val closeMin = parts[1].trim().toInt()
        val now = Calendar.getInstance()
        val nowTotal = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val closeTotal = closeHour * 60 + closeMin
        return closeTotal - nowTotal
    }
}
