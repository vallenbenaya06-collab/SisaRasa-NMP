package com.ubaya.sisarasa.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.squareup.picasso.Picasso
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.adapters.ViewPagerAdapter
import com.ubaya.sisarasa.databinding.ActivityMerchantDetailBinding
import com.ubaya.sisarasa.fragments.MerchantBagsFragment
import com.ubaya.sisarasa.fragments.MerchantInfoFragment
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.utils.FormatUtils

class MerchantDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMerchantDetailBinding
    private var merchant: Merchant? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMerchantDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        merchant = intent.getSerializableExtra(EXTRA_MERCHANT) as Merchant?
        val m = merchant
        if (m == null) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        binding.txtDetailHeroTitle.text = m.name

        binding.txtDetailSubtitle.text = "${m.category} • ${m.district}, ${m.city} • ★ ${m.rating}"
        binding.txtDetailAddress.text = m.address
        binding.txtDetailTileClose.text = "${m.closing_time} WIB"
        binding.txtDetailTileByoc.text = if (m.allows_byoc == 1) {
            "-${FormatUtils.toRupiah(m.byoc_discount_idr)}"
        } else {
            "Tidak aktif"
        }
        binding.txtDetailTileHalal.text = if (m.is_halal == 1) "Halal" else "Non-Halal"

        if (m.image_url.isNotEmpty()) {
            Picasso.get()
                .load(m.image_url)
                .placeholder(R.drawable.ic_bag_placeholder)
                .error(R.drawable.ic_bag_placeholder)
                .into(binding.imgDetailHero)
        }

        // Implicit Intent 1: Google Maps Route
        binding.btnDetailMaps.setOnClickListener {
            val geoUri = Uri.parse("geo:0,0?q=${m.latitude},${m.longitude}(${Uri.encode(m.name)})")
            try {
                startActivity(Intent(Intent.ACTION_VIEW, geoUri))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Aplikasi peta tidak tersedia", Toast.LENGTH_SHORT).show()
            }
        }

        // Implicit Intent 2: Dial Store Phone
        binding.btnDetailCall.setOnClickListener {
            val dialUri = Uri.parse("tel:${m.phone_store}")
            try {
                startActivity(Intent(Intent.ACTION_DIAL, dialUri))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Aplikasi telepon tidak tersedia", Toast.LENGTH_SHORT).show()
            }
        }

        // Implicit Intent 3: Share Promo
        binding.btnDetailShare.setOnClickListener {
            val text = "Ada Rescue Bag hemat s/d ${m.max_discount_percent}% di ${m.name} (${m.district})! " +
                "Mulai ${FormatUtils.toRupiah(m.lowest_price_idr)}, ambil sebelum ${m.closing_time} WIB di SisaRasa."
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Info Surplus"))
        }

        // Setup TabLayout + ViewPager2 with Serializable Fragments (Week 8 & 14)
        val frags = ArrayList<Fragment>().apply {
            add(MerchantBagsFragment.newInstance(m))
            add(MerchantInfoFragment.newInstance(m))
        }
        binding.viewPagerDetail.adapter = ViewPagerAdapter(this, frags)
        binding.viewPagerDetail.isUserInputEnabled = false

        binding.tabLayoutDetail.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.viewPagerDetail.currentItem = tab?.position ?: 0
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_MERCHANT = "extra_merchant"
    }
}
