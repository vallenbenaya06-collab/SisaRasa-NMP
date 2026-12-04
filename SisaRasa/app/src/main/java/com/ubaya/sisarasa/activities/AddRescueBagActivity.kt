package com.ubaya.sisarasa.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.textfield.TextInputEditText
import com.ubaya.sisarasa.R
import com.squareup.picasso.Picasso
import com.ubaya.sisarasa.databinding.ActivityAddRescueBagBinding
import com.ubaya.sisarasa.models.RescueBag
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.FormatUtils
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject

class AddRescueBagActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddRescueBagBinding
    private var editingBag: RescueBag? = null

    companion object {
        const val EXTRA_EDIT_BAG = "extra_edit_bag"
    }

    private val photoPresetNames = arrayOf(
        "Custom URL (isi sendiri)",
        "Roti & Pastry",
        "Rice Bowl & Bento",
        "Kue & Dessert",
        "Salad & Sehat",
        "Buffet & Katering"
    )
    private val photoPresetUrls = arrayOf(
        "",
        "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=600&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=600&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop",
        "https://images.unsplash.com/photo-1555244162-803834f70033?w=600&auto=format&fit=crop"
    )

    private val pickupWindows = arrayOf(
        "19:30 - 21:20 WIB",
        "20:00 - 21:30 WIB",
        "20:30 - 22:00 WIB"
    )

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            @Suppress("DEPRECATION")
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                binding.imgNewBagPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                binding.imgNewBagPreview.setImageBitmap(bitmap)
                Toast.makeText(this, "Foto batch makanan berhasil diambil!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val REQUEST_IMAGE_CAPTURE = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRescueBagBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarAddBag)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val pickupAdapter = ArrayAdapter(
            this,
            R.layout.item_spinner_compact,
            pickupWindows
        )
        pickupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerNewPickupWindow.adapter = pickupAdapter

        val presetAdapter = ArrayAdapter(
            this,
            R.layout.item_spinner_compact,
            photoPresetNames
        )
        presetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerNewPhotoPreset.adapter = presetAdapter
        binding.spinnerNewPhotoPreset.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) {
                    binding.edtNewImageUrl.setText(photoPresetUrls[position])
                    binding.imgNewBagPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                    Picasso.get().load(photoPresetUrls[position]).into(binding.imgNewBagPreview)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        editingBag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_EDIT_BAG, RescueBag::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_EDIT_BAG) as RescueBag?
        }
        val bagToEdit = editingBag
        if (bagToEdit != null) {
            supportActionBar?.title = "Edit Paket Surplus"
            binding.btnPublishRescueBag.text = "Simpan Perubahan"
            binding.edtNewBagName.setText(bagToEdit.bag_name)
            binding.edtNewBagDesc.setText(bagToEdit.description)
            binding.edtNewOriginalPrice.setText(FormatUtils.formatThousands(bagToEdit.original_value_idr))
            binding.edtNewRescuePrice.setText(FormatUtils.formatThousands(bagToEdit.rescue_price_idr))
            binding.edtNewQuota.setText(bagToEdit.quota_available.toString())
            binding.edtNewProdTime.setText(bagToEdit.production_time)
            binding.edtNewConsumeBefore.setText(bagToEdit.consume_before)
            binding.edtNewAllergens.setText(bagToEdit.allergens)
            binding.edtNewImageUrl.setText(bagToEdit.bag_image_url)
            if (bagToEdit.weight_kg < 0.5) {
                binding.rbWeightSmall.isChecked = true
            } else if (bagToEdit.weight_kg > 0.8) {
                binding.rbWeightLarge.isChecked = true
            } else {
                binding.rbWeightMedium.isChecked = true
            }
            val windowIndex = pickupWindows.indexOf(bagToEdit.pickup_window)
            if (windowIndex >= 0) {
                binding.spinnerNewPickupWindow.setSelection(windowIndex)
            }
            binding.chkNewHygiene.isChecked = bagToEdit.hygiene_verified == 1
            if (bagToEdit.bag_image_url.isNotEmpty()) {
                binding.imgNewBagPreview.scaleType = ImageView.ScaleType.CENTER_CROP
                Picasso.get().load(bagToEdit.bag_image_url).into(binding.imgNewBagPreview)
            }
        }

        // Implicit Intent Week 13: Camera capture with runtime permission check
        binding.btnTakePhotoCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                openCameraIntent()
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), REQUEST_IMAGE_CAPTURE)
            }
        }

        binding.btnDiscount50.setOnClickListener {
            applyQuickDiscount(50)
        }
        binding.btnDiscount60.setOnClickListener {
            applyQuickDiscount(60)
        }

        attachRupiahFormatter(binding.edtNewOriginalPrice)
        attachRupiahFormatter(binding.edtNewRescuePrice)
        updateDiscountPreview()

        binding.btnPublishRescueBag.setOnClickListener {
            publishBag()
        }
    }

    private fun attachRupiahFormatter(editText: TextInputEditText) {
        var isFormatting = false
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return
                val currentText = s?.toString() ?: ""
                val num = FormatUtils.parseDigitsInt(currentText)
                val formatted = if (num >= 0) FormatUtils.formatThousands(num) else ""
                if (formatted != currentText) {
                    isFormatting = true
                    editText.setText(formatted)
                    editText.setSelection(formatted.length)
                    isFormatting = false
                }
                updateDiscountPreview()
            }
        })
    }

    private fun applyQuickDiscount(percentOff: Int) {
        val orig = FormatUtils.parseDigitsInt(binding.edtNewOriginalPrice.text.toString())
        if (orig <= 0) {
            Toast.makeText(this, "Isi Nilai Asli (Rp) terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        val rescuePrice = (orig * (100 - percentOff)) / 100
        binding.edtNewRescuePrice.setText(FormatUtils.formatThousands(rescuePrice))
        updateDiscountPreview()
    }

    private fun updateDiscountPreview() {
        val orig = FormatUtils.parseDigitsInt(binding.edtNewOriginalPrice.text.toString())
        val rescue = FormatUtils.parseDigitsInt(binding.edtNewRescuePrice.text.toString())
        if (orig > 0 && rescue > 0 && rescue < orig) {
            val saved = orig - rescue
            val pct = (saved * 100) / orig
            binding.txtNewDiscountPreview.text = "Hemat ${pct}% • Potongan ${FormatUtils.toRupiah(saved)}"
            binding.txtNewDiscountPreview.visibility = View.VISIBLE
        } else {
            binding.txtNewDiscountPreview.visibility = View.GONE
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_IMAGE_CAPTURE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                    openCameraIntent()
                else
                    Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCameraIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            cameraLauncher.launch(intent)
        } else {
            Toast.makeText(this, "Aplikasi kamera tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
        }
    }

    private fun publishBag() {
        val user = SessionManager(this).getUser() ?: return
        val bagName = binding.edtNewBagName.text.toString().trim()
        val desc = binding.edtNewBagDesc.text.toString().trim()
        val orig = binding.edtNewOriginalPrice.text.toString().trim()
        val rescue = binding.edtNewRescuePrice.text.toString().trim()
        val quota = binding.edtNewQuota.text.toString().trim()
        val prodTime = binding.edtNewProdTime.text.toString().trim()
        val consumeBefore = binding.edtNewConsumeBefore.text.toString().trim()
        val rawAllergens = binding.edtNewAllergens.text.toString().trim()
        val allergens = if (rawAllergens.isEmpty()) "-" else rawAllergens
        val imgUrl = binding.edtNewImageUrl.text.toString().trim()

        if (bagName.isEmpty() || desc.isEmpty() || orig.isEmpty() || rescue.isEmpty() || quota.isEmpty()) {
            Toast.makeText(this, "Lengkapi nama, deskripsi, harga, dan kuota paket", Toast.LENGTH_SHORT).show()
            return
        }

        val origVal = FormatUtils.parseDigitsInt(orig)
        val rescueVal = FormatUtils.parseDigitsInt(rescue)
        val quotaVal = FormatUtils.parseDigitsInt(quota)
        if (origVal <= 0 || rescueVal <= 0) {
            Toast.makeText(this, "Harga asli dan harga rescue harus lebih dari 0", Toast.LENGTH_SHORT).show()
            return
        }
        if (rescueVal >= origVal) {
            Toast.makeText(this, "Harga rescue harus lebih murah daripada nilai asli", Toast.LENGTH_SHORT).show()
            return
        }
        if (quotaVal <= 0) {
            Toast.makeText(this, "Kuota porsi minimal 1 paket", Toast.LENGTH_SHORT).show()
            return
        }
        if (!binding.chkNewHygiene.isChecked) {
            Toast.makeText(this, "Wajib mencentang pernyataan higienitas Food Safety", Toast.LENGTH_SHORT).show()
            return
        }

        val weight = when (binding.rgNewWeight.checkedRadioButtonId) {
            R.id.rbWeightSmall -> "0.4"
            R.id.rbWeightLarge -> "1.0"
            else -> "0.6"
        }
        val pickupWindow = binding.spinnerNewPickupWindow.selectedItem?.toString() ?: "19:30 - 21:20 WIB"

        binding.btnPublishRescueBag.isEnabled = false
        binding.progressPublishBag.visibility = View.VISIBLE

        val url = ApiConfig.endpoint(this, "save_rescue_bag.php")
        val req = object : StringRequest(
            Method.POST,
            url,
            { response ->
                binding.btnPublishRescueBag.isEnabled = true
                binding.progressPublishBag.visibility = View.GONE
                try {
                    val json = JSONObject(response)
                    val msg = if (json.has("message")) json.getString("message") else ""
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    if (json.getString("result") == "SUCCESS") {
                        finish()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal membaca respons server", Toast.LENGTH_SHORT).show()
                }
            },
            {
                binding.btnPublishRescueBag.isEnabled = true
                binding.progressPublishBag.visibility = View.GONE
                Toast.makeText(this, "Gagal menghubungi server API", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> = hashMapOf(
                "merchant_id" to user.merchant_id.toString(),
                "bag_id" to (editingBag?.id ?: 0).toString(),
                "bag_name" to bagName,
                "description" to desc,
                "original_value_idr" to origVal.toString(),
                "rescue_price_idr" to rescueVal.toString(),
                "weight_kg" to weight,
                "quota_available" to quota,
                "production_time" to prodTime,
                "consume_before" to consumeBefore,
                "pickup_window" to pickupWindow,
                "allergens" to allergens,
                "hygiene_verified" to "1",
                "bag_image_url" to imgUrl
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
}
