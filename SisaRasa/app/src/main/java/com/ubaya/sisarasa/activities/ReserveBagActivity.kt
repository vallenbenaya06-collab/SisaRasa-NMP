package com.ubaya.sisarasa.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.databinding.ActivityReserveBagBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class ReserveBagActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReserveBagBinding
    private lateinit var merchant: Merchant
    private lateinit var bag: RescueBag
    private var quantity = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReserveBagBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        val m = intent.getSerializableExtra(EXTRA_MERCHANT) as Merchant?
        @Suppress("DEPRECATION")
        val b = intent.getSerializableExtra(EXTRA_BAG) as RescueBag?
        if (m == null || b == null) {
            finish()
            return
        }
        merchant = m
        bag = b

        setSupportActionBar(binding.toolbarReserve)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.txtReserveMerchantName.text = merchant.name
        binding.txtReserveBagName.text = bag.bag_name
        binding.txtReserveGuarantee.text = "Jaminan isi senilai min. ${FormatUtils.toRupiah(bag.original_value_idr)} • Sisa kuota: ${bag.quota_available}"
        binding.txtReserveSafety.text = "${bag.production_time} • Baik s/d ${bag.consume_before} • Alergen: ${bag.allergens}"

        binding.spinnerPickupEta.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            buildEtaOptions(bag.pickup_window)
        )

        if (merchant.allows_byoc == 1) {
            binding.chkByoc.isEnabled = true
            binding.chkByoc.text = "Saya bawa wadah sendiri (BYOC — Hemat ekstra ${FormatUtils.toRupiah(merchant.byoc_discount_idr)}/porsi)"
        } else {
            binding.chkByoc.isEnabled = false
            binding.chkByoc.isChecked = false
            binding.chkByoc.text = "Toko ini menggunakan kemasan tertutup standar (BYOC tidak aktif)"
        }

        binding.btnReserveMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                updateSummary()
            }
        }
        binding.btnReservePlus.setOnClickListener {
            if (quantity < bag.quota_available) {
                quantity++
                updateSummary()
            } else {
                Toast.makeText(this, "Maksimal sesuai sisa kuota (${bag.quota_available})", Toast.LENGTH_SHORT).show()
            }
        }
        binding.chkByoc.setOnCheckedChangeListener { _, _ -> updateSummary() }

        binding.btnSubmitReservation.setOnClickListener {
            if (!binding.chkAgreePickup.isChecked) {
                Toast.makeText(this, "Centang kesiapan mengambil pesanan sebelum tutup", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            submitReservation()
        }

        updateSummary()
    }

    // Pilihan jam datang tiap 30 menit di dalam jendela pickup, contoh "19:30 - 21:20 WIB"
    private fun buildEtaOptions(window: String): ArrayList<String> {
        val options = ArrayList<String>()
        val parts = window.replace("WIB", "").split("-")
        if (parts.size == 2) {
            var minutes = toMinutes(parts[0])
            val end = toMinutes(parts[1])
            while (minutes < end) {
                options.add(formatTime(minutes))
                minutes += 30
            }
            options.add(formatTime(end))
        } else {
            options.add(window)
        }
        return options
    }

    private fun toMinutes(time: String): Int {
        val parts = time.trim().split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    private fun formatTime(minutes: Int): String {
        return String.format("%02d:%02d WIB", minutes / 60, minutes % 60)
    }

    private fun updateSummary() {
        binding.txtReserveQty.text = quantity.toString()
        val byocUnit = if (binding.chkByoc.isChecked && merchant.allows_byoc == 1) merchant.byoc_discount_idr else 0
        val rawPaid = (bag.rescue_price_idr - byocUnit) * quantity
        val totalPaid = if (rawPaid < 0) 0 else rawPaid
        val rawSaved = (bag.original_value_idr * quantity) - totalPaid
        val totalSaved = if (rawSaved < 0) 0 else rawSaved
        val totalKg = bag.weight_kg * quantity

        binding.txtReserveSummaryTotal.text = "Total Bayar: ${FormatUtils.toRupiah(totalPaid)}"
        binding.txtReserveSummarySaved.text = String.format(
            "Kamu hemat %s & selamatkan %.2f kg pangan!",
            FormatUtils.toRupiah(totalSaved),
            totalKg
        )
    }

    private fun submitReservation() {
        val user = SessionManager(this).getUser() ?: return
        binding.progressReserve.visibility = View.VISIBLE
        binding.btnSubmitReservation.isEnabled = false

        val paymentMethod = if (binding.rgPaymentMethod.checkedRadioButtonId == R.id.rbPayQris) {
            "QRIS_PREPAY"
        } else {
            "CASH_AT_STORE"
        }
        val pickupEta = binding.spinnerPickupEta.selectedItem?.toString() ?: bag.pickup_window
        val useOwnContainer = if (binding.chkByoc.isChecked && merchant.allows_byoc == 1) "1" else "0"
        val rawNote = binding.edtAllergyNote.text.toString().trim()
        val allergyNote = if (rawNote.isEmpty()) "-" else rawNote

        val url = ApiConfig.endpoint(this, "create_reservation.php")
        val req = object : StringRequest(
            Method.POST,
            url,
            { response ->
                binding.progressReserve.visibility = View.GONE
                binding.btnSubmitReservation.isEnabled = true
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        val data = json.getJSONObject("data")
                        val pin = data.getString("pickup_code")
                        val totalPaid = data.getInt("total_paid_idr")
                        val origTotal = bag.original_value_idr * quantity
                        val savedIdr = if (origTotal > totalPaid) origTotal - totalPaid else 0
                        val kgSaved = FormatUtils.twoDecimals(bag.weight_kg * quantity)
                        val dialogBinding = binding.includeClaimSuccess
                        dialogBinding.txtDialogSavedBadge.text =
                            "Hemat ${FormatUtils.toRupiah(savedIdr)} • $kgSaved kg pangan"
                        dialogBinding.txtDialogPin.text = pin
                        dialogBinding.txtDialogMerchant.text = merchant.name
                        dialogBinding.txtDialogTotalPaid.text = FormatUtils.toRupiah(totalPaid)
                        dialogBinding.txtDialogEta.text = pickupEta

                        dialogBinding.btnDialogShare.setOnClickListener {
                            binding.layoutClaimSuccess.visibility = View.GONE
                            val shareText = "Saya baru saja menyelamatkan $kgSaved kg makanan surplus dari ${merchant.name} dan hemat ${FormatUtils.toRupiah(savedIdr)} lewat SisaRasa!"
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            startActivity(Intent.createChooser(shareIntent, "Bagikan Aksi Penyelamatan Pangan"))
                            finish()
                        }

                        dialogBinding.btnDialogViewTickets.setOnClickListener {
                            binding.layoutClaimSuccess.visibility = View.GONE
                            val intent = Intent(this, MainActivity::class.java)
                            intent.putExtra(MainActivity.EXTRA_TAB_INDEX, 1)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }

                        binding.layoutClaimSuccess.setOnClickListener {
                            binding.layoutClaimSuccess.visibility = View.GONE
                        }
                        binding.layoutClaimSuccess.visibility = View.VISIBLE
                    } else {
                        val msg = if (json.has("message")) json.getString("message") else "Gagal memesan"
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal memparsing respons server", Toast.LENGTH_SHORT).show()
                }
            },
            {
                binding.progressReserve.visibility = View.GONE
                binding.btnSubmitReservation.isEnabled = true
                Toast.makeText(this, "Koneksi ke server gagal", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> = hashMapOf(
                "user_id" to user.id.toString(),
                "merchant_id" to merchant.id.toString(),
                "bag_id" to bag.id.toString(),
                "quantity" to quantity.toString(),
                "payment_method" to paymentMethod,
                "pickup_eta" to pickupEta,
                "use_own_container" to useOwnContainer,
                "allergy_note" to allergyNote
            )
        }
        Volley.newRequestQueue(this).add(req)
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
        const val EXTRA_BAG = "extra_bag"
    }
}
