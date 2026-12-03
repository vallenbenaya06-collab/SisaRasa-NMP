package com.ubaya.sisarasa.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.activities.RescueBagDetailActivity
import com.ubaya.sisarasa.activities.ReserveBagActivity
import com.ubaya.sisarasa.databinding.CardRescueBagBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.utils.FormatUtils

class RescueBagAdapter(
    private val merchant: Merchant,
    private val bags: ArrayList<RescueBag>
) : RecyclerView.Adapter<RescueBagAdapter.BagViewHolder>() {

    class BagViewHolder(val binding: CardRescueBagBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BagViewHolder {
        val binding = CardRescueBagBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BagViewHolder(binding)
    }

    override fun getItemCount(): Int = bags.size

    override fun onBindViewHolder(holder: BagViewHolder, position: Int) {
        val bag = bags[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtBagTitle.text = bag.bag_name
            txtBagDiscount.text = "-${bag.discountPercent()}%"
            txtBagRescuePrice.text = FormatUtils.toRupiah(bag.rescue_price_idr)
            txtBagOriginalPrice.text = FormatUtils.toRupiah(bag.original_value_idr)

            if (bag.quota_available > 0) {
                txtBagQuota.text = "Ambil ${bag.pickup_window} • Sisa ${bag.quota_available} paket"
                txtBagQuota.setTextColor(ctx.getColor(R.color.sr_muted_gray))
                btnClaimBag.isEnabled = true
                btnClaimBag.text = "Klaim"
            } else {
                txtBagQuota.text = "Ambil ${bag.pickup_window} • STOK HABIS"
                txtBagQuota.setTextColor(ctx.getColor(R.color.sr_discount_red))
                btnClaimBag.isEnabled = false
                btnClaimBag.text = "Habis"
            }

            if (bag.bag_image_url.isNotEmpty()) {
                Picasso.get()
                    .load(bag.bag_image_url)
                    .placeholder(R.drawable.ic_bag_placeholder)
                    .error(R.drawable.ic_bag_placeholder)
                    .into(imgBagCover)
            } else {
                imgBagCover.setImageResource(R.drawable.ic_bag_placeholder)
            }

            holder.itemView.setOnClickListener {
                val intent = Intent(ctx, RescueBagDetailActivity::class.java)
                intent.putExtra(RescueBagDetailActivity.EXTRA_MERCHANT, merchant)
                intent.putExtra(RescueBagDetailActivity.EXTRA_BAG, bag)
                ctx.startActivity(intent)
            }

            btnClaimBag.setOnClickListener {
                val intent = Intent(ctx, ReserveBagActivity::class.java)
                intent.putExtra(ReserveBagActivity.EXTRA_MERCHANT, merchant)
                intent.putExtra(ReserveBagActivity.EXTRA_BAG, bag)
                ctx.startActivity(intent)
            }
        }
    }
}
