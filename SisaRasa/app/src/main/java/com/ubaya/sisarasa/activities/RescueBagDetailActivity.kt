package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.databinding.ActivityRescueBagDetailBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.utils.FormatUtils

class RescueBagDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRescueBagDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRescueBagDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val merchant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_MERCHANT, Merchant::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_MERCHANT) as Merchant?
        }

        val bag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_BAG, RescueBag::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_BAG) as RescueBag?
        }

        if (merchant == null || bag == null) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbarBagDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        with(binding) {
            txtBagDetailDiscount.text = "-${bag.discountPercent()}%"
            txtBagDetailMerchant.text = merchant.name
            txtBagDetailTitle.text = bag.bag_name
            txtBagDetailPrice.text = FormatUtils.toRupiah(bag.rescue_price_idr)
            txtBagDetailOriginal.text = FormatUtils.toRupiah(bag.original_value_idr)
            txtBagDetailPickup.text = "Jam ambil: ${bag.pickup_window}"
            txtBagDetailWeight.text = "Perkiraan berat surplus: ${bag.weight_kg} kg"
            txtBagDetailDesc.text = bag.description
            txtBagDetailProdTime.text = "Produksi: ${bag.production_time}"
            txtBagDetailConsumeBefore.text = "Baik dikonsumsi s/d: ${bag.consume_before}"
            txtBagDetailAllergens.text = "Alergen: ${bag.allergens}"

            val saved = bag.original_value_idr - bag.rescue_price_idr
            txtBagDetailBottomPrice.text = FormatUtils.toRupiah(bag.rescue_price_idr)
            txtBagDetailBottomSaved.text = "Hemat ${FormatUtils.toRupiah(saved)}"

            if (bag.quota_available > 0) {
                txtBagDetailQuotaBadge.text = "Sisa ${bag.quota_available} porsi"
                txtBagDetailQuotaBadge.setTextColor(
                    getColor(R.color.sr_pill_white_text)
                )
                btnBagDetailClaim.isEnabled = true
                btnBagDetailClaim.setText(R.string.klaim_paket_ini)
            } else {
                txtBagDetailQuotaBadge.text = getString(R.string.stok_habis)
                txtBagDetailQuotaBadge.setTextColor(
                    getColor(R.color.sr_discount_red)
                )
                btnBagDetailClaim.isEnabled = false
                btnBagDetailClaim.setText(R.string.stok_habis)
            }

            if (bag.bag_image_url.isNotEmpty()) {
                Picasso.get()
                    .load(bag.bag_image_url)
                    .placeholder(R.drawable.ic_bag_placeholder)
                    .error(R.drawable.ic_bag_placeholder)
                    .into(imgBagDetailCover)
            } else {
                imgBagDetailCover.setImageResource(R.drawable.ic_bag_placeholder)
            }

            btnBagDetailClaim.setOnClickListener {
                val claimIntent = Intent(this@RescueBagDetailActivity, ReserveBagActivity::class.java)
                claimIntent.putExtra(ReserveBagActivity.EXTRA_MERCHANT, merchant)
                claimIntent.putExtra(ReserveBagActivity.EXTRA_BAG, bag)
                startActivity(claimIntent)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_MERCHANT = "extra_merchant"
        const val EXTRA_BAG = "extra_bag"
    }
}
