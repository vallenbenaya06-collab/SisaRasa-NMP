package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.databinding.ActivityEcoImpactDetailBinding
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager

class EcoImpactDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEcoImpactDetailBinding

    companion object {
        const val EXTRA_FOCUS = "extra_focus"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEcoImpactDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarImpactDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val user = SessionManager(this).getUser()
        if (user == null) {
            finish()
            return
        }

        val meals = user.saved_meals_count
        val kg = user.saved_food_kg
        val kgText = FormatUtils.twoDecimals(kg) + " kg"
        val co2Kg = kg * 2.5
        val co2Text = FormatUtils.twoDecimals(co2Kg) + " kg"
        val kmMotor = (co2Kg * 9.5).toInt()
        val plastic = user.saved_plastic_count
        val moneyText = FormatUtils.toRupiah(user.saved_money_idr)

        val rankLabel = if (meals >= 10) {
            getString(R.string.tier_duta)
        } else if (meals >= 5) {
            getString(R.string.tier_andal)
        } else {
            getString(R.string.tier_pemula)
        }

        val focus = intent.getStringExtra(EXTRA_FOCUS) ?: "rank"
        when (focus) {
            "meals" -> {
                binding.imgDetailSpotlightIcon.setImageResource(R.drawable.ic_rescue_bag)
                binding.txtDetailSpotlightLabel.text = "Pangan Surplus Diselamatkan"
                binding.txtDetailSpotlightValue.text = "$meals Porsi"
                binding.txtDetailSpotlightDesc.text =
                    "Rescue Bag terverifikasi kasir mitra • Mendukung target SDGs 12.3."
            }
            "kg" -> {
                binding.imgDetailSpotlightIcon.setImageResource(R.drawable.ic_eco_weight)
                binding.txtDetailSpotlightLabel.text = "Berat Surplus Dicegah"
                binding.txtDetailSpotlightValue.text = kgText
                binding.txtDetailSpotlightDesc.text =
                    "Makanan layak konsumsi terselamatkan agar tidak terbuang ke TPA."
            }
            "co2" -> {
                binding.imgDetailSpotlightIcon.setImageResource(R.drawable.ic_co2_cloud)
                binding.txtDetailSpotlightLabel.text = "Emisi Karbon Dicegah"
                binding.txtDetailSpotlightValue.text = "$co2Text CO2e"
                binding.txtDetailSpotlightDesc.text =
                    "Setara mencegah emisi perjalanan sepeda motor sejauh ≈ $kmMotor km."
            }
            "plastic" -> {
                binding.imgDetailSpotlightIcon.setImageResource(R.drawable.ic_eco_container)
                binding.txtDetailSpotlightLabel.text = "Kemasan Plastik Dicegah"
                binding.txtDetailSpotlightValue.text = "$plastic Wadah"
                binding.txtDetailSpotlightDesc.text =
                    "Hasil centang Bawa Wadah Sendiri (BYOC) saat klaim di toko mitra."
            }
            "money" -> {
                binding.imgDetailSpotlightIcon.setImageResource(R.drawable.ic_money_saved)
                binding.txtDetailSpotlightLabel.text = "Total Penghematan Belanja"
                binding.txtDetailSpotlightValue.text = moneyText
                binding.txtDetailSpotlightDesc.text =
                    "Akumulasi potongan harga Rescue Bag ditambah diskon wadah BYOC."
            }
            else -> {
                binding.imgDetailSpotlightIcon.visibility = View.GONE
                binding.imgDetailSpotlightStar.visibility = View.VISIBLE
                binding.txtDetailSpotlightLabel.text = "Level Food Hero Kamu"
                binding.txtDetailSpotlightValue.text = rankLabel
                binding.txtDetailSpotlightDesc.text =
                    "${user.name} (${user.email})\n$meals porsi • $kgText terselamatkan bersama mitra Surabaya & Sidoarjo."
            }
        }

        binding.progressDetailTier.max = 10
        binding.progressDetailTier.progress = if (meals > 10) 10 else meals
        if (meals < 5) {
            binding.txtDetailTierProgress.text = "Progres $meals/10 porsi • ${5 - meals} porsi lagi ke Penyelamat Andal"
        } else if (meals < 10) {
            binding.txtDetailTierProgress.text = "Progres $meals/10 porsi • ${10 - meals} porsi lagi ke Duta Zero-Waste"
        } else {
            binding.txtDetailTierProgress.text = "Progres 10/10 porsi • Level tertinggi telah tercapai!"
        }

        val tier1Text = if (meals < 5) "Aktif" else "Tercapai"
        var tier2Text = "Target"
        if (meals >= 10) {
            tier2Text = "Tercapai"
        } else if (meals >= 5) {
            tier2Text = "Aktif"
        }
        val tier3Text = if (meals >= 10) "Aktif" else "Target"

        applyTierRow(binding.imgTier1Icon, binding.imgTier1IconPending, binding.txtTier1Status, binding.txtTier1StatusPending, tier1Text, true)
        applyTierRow(binding.imgTier2Icon, binding.imgTier2IconPending, binding.txtTier2Status, binding.txtTier2StatusPending, tier2Text, meals >= 5)
        applyTierRow(binding.imgTier3Icon, binding.imgTier3IconPending, binding.txtTier3Status, binding.txtTier3StatusPending, tier3Text, meals >= 10)

        binding.txtFormulaCo2Value.text = if (kmMotor > 0) "≈ $kmMotor km sepeda motor" else "$co2Text CO2e"
        binding.txtFormulaCo2Sub.text = "${FormatUtils.twoDecimals(kg)} kg × 2,5 = $co2Text CO2e dicegah"

        binding.txtFormulaMoneyValue.text = "$moneyText dihemat"
        binding.txtFormulaMoneySub.text = "Selisih (Nilai Asli − Harga Rescue) + diskon BYOC"

        binding.txtFormulaPlasticValue.text = "$plastic wadah plastik dicegah"
        binding.txtFormulaPlasticSub.text = "Dari transaksi dengan opsi Bawa Wadah Sendiri"

        binding.btnDetailShareImpact.setOnClickListener {
            val msg = "Saya berstatus $rankLabel di SisaRasa! Sudah menyelamatkan $meals porsi pangan surplus " +
                "($kgText), mencegah $co2Text CO2e & $plastic wadah plastik, serta berhemat $moneyText."
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, msg)
            }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Sertifikat Eco-Impact"))
        }
    }

    private fun applyTierRow(
        icon: ImageView,
        iconPending: ImageView,
        badge: TextView,
        badgePending: TextView,
        label: String,
        achieved: Boolean
    ) {
        badge.text = label
        badgePending.text = label
        if (achieved) {
            icon.visibility = View.VISIBLE
            badge.visibility = View.VISIBLE
            iconPending.visibility = View.GONE
            badgePending.visibility = View.GONE
        } else {
            icon.visibility = View.GONE
            badge.visibility = View.GONE
            iconPending.visibility = View.VISIBLE
            badgePending.visibility = View.VISIBLE
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
