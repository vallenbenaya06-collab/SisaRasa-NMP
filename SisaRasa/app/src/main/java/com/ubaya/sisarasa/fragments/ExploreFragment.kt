package com.ubaya.sisarasa.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ubaya.sisarasa.R
import com.ubaya.sisarasa.activities.ServerUrlActivity
import com.ubaya.sisarasa.adapters.MerchantAdapter
import com.ubaya.sisarasa.databinding.FragmentExploreBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.utils.ApiConfig
import com.ubaya.sisarasa.utils.SessionManager
import org.json.JSONObject
import java.util.Calendar

class ExploreFragment : Fragment() {
    private lateinit var binding: FragmentExploreBinding
    private var chipsOn: Array<TextView> = arrayOf()
    private var chipsOff: Array<TextView> = arrayOf()

    private val cities = arrayOf(
        "Semua Wilayah",
        "Surabaya Timur",
        "Surabaya Pusat",
        "Surabaya Selatan",
        "Surabaya Barat",
        "Sidoarjo"
    )

    private val categories = arrayOf(
        "Semua Kategori",
        "Bakery & Pastry",
        "Hotel Buffet",
        "Rice Bowl & Resto",
        "Katering & Prasmanan",
        "Coffee & Snacks"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvMerchants.layoutManager = LinearLayoutManager(requireContext())

        val cityAdapter = ArrayAdapter(
            requireContext(),
            R.layout.item_spinner_compact,
            cities
        )
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCity.adapter = cityAdapter

        val categoryAdapter = ArrayAdapter(
            requireContext(),
            R.layout.item_spinner_compact,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter

        chipsOn = arrayOf(
            binding.chipCatAllOn,
            binding.chipCatBakeryOn,
            binding.chipCatHotelOn,
            binding.chipCatRiceBowlOn,
            binding.chipCatCateringOn,
            binding.chipCatCoffeeOn
        )
        chipsOff = arrayOf(
            binding.chipCatAll,
            binding.chipCatBakery,
            binding.chipCatHotel,
            binding.chipCatRiceBowl,
            binding.chipCatCatering,
            binding.chipCatCoffee
        )
        for (i in 0 until chipsOff.size) {
            chipsOff[i].setOnClickListener {
                binding.spinnerCategory.setSelection(i)
                updateQuickCategoryChips(i)
                fetchMerchants()
            }
            chipsOn[i].setOnClickListener {
                binding.spinnerCategory.setSelection(i)
                updateQuickCategoryChips(i)
                fetchMerchants()
            }
        }

        binding.edtSearchMerchant.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                fetchMerchants()
            }
        })

        binding.btnToggleFilter.setOnClickListener {
            val showOptions = binding.layoutFilterOptions.visibility != View.VISIBLE
            binding.layoutFilterOptions.visibility = if (showOptions) View.VISIBLE else View.GONE
            binding.btnToggleFilter.setText(
                if (showOptions) R.string.tutup_filter else R.string.filter_pencarian
            )
        }
        binding.btnApplyFilter.setOnClickListener {
            updateQuickCategoryChips(binding.spinnerCategory.selectedItemPosition)
            fetchMerchants()
            binding.layoutFilterOptions.visibility = View.GONE
            binding.btnToggleFilter.setText(R.string.filter_pencarian)
        }
        binding.btnResetFilter.setOnClickListener {
            binding.edtSearchMerchant.setText("")
            binding.spinnerCity.setSelection(0)
            binding.spinnerCategory.setSelection(0)
            binding.chkOnlyHalal.isChecked = false
            binding.chkOnlyAvailable.isChecked = false
            binding.chkOnlyByoc.isChecked = false
            binding.rgSortMerchants.check(R.id.rbSortDefault)
            updateQuickCategoryChips(0)
            fetchMerchants()
        }
        binding.btnExploreRetry.setOnClickListener { fetchMerchants() }
        binding.btnExploreServerUrl.setOnClickListener {
            startActivity(Intent(requireContext(), ServerUrlActivity::class.java))
        }
    }

    private fun updateQuickCategoryChips(selectedIdx: Int) {
        for (i in 0 until chipsOff.size) {
            if (i == selectedIdx) {
                chipsOn[i].visibility = View.VISIBLE
                chipsOff[i].visibility = View.GONE
            } else {
                chipsOn[i].visibility = View.GONE
                chipsOff[i].visibility = View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchMerchants()
    }

    fun fetchMerchants() {
        val ctx = context ?: return

        binding.progressExplore.visibility = View.VISIBLE
        binding.layoutExploreEmpty.visibility = View.GONE

        val search = binding.edtSearchMerchant.text.toString().trim()
        val city = binding.spinnerCity.selectedItem?.toString() ?: "Semua Wilayah"
        val category = binding.spinnerCategory.selectedItem?.toString() ?: "Semua Kategori"
        val onlyHalal = if (binding.chkOnlyHalal.isChecked) 1 else 0
        val onlyAvailable = if (binding.chkOnlyAvailable.isChecked) 1 else 0
        val onlyByoc = if (binding.chkOnlyByoc.isChecked) 1 else 0
        val sort = when (binding.rgSortMerchants.checkedRadioButtonId) {
            R.id.rbSortCheapest -> "cheapest"
            R.id.rbSortDiscount -> "discount"
            R.id.rbSortRating -> "rating"
            else -> "default"
        }

        val url = ApiConfig.endpoint(ctx, "get_merchants.php")

        val queue = Volley.newRequestQueue(ctx)
        val request = object : StringRequest(
            Method.POST,
            url,
            { response ->
                binding.progressExplore.visibility = View.GONE
                try {
                    val json = JSONObject(response)
                    if (json.getString("result") == "SUCCESS") {
                        val arr = json.getJSONArray("data")
                        val listType = object : TypeToken<ArrayList<Merchant>>() {}.type
                        val list: ArrayList<Merchant> = Gson().fromJson(arr.toString(), listType)

                        binding.rvMerchants.adapter = MerchantAdapter(list)
                        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        var greeting = "Selamat malam"
                        if (hour < 11) {
                            greeting = "Selamat pagi"
                        } else if (hour < 15) {
                            greeting = "Selamat siang"
                        } else if (hour < 18) {
                            greeting = "Selamat sore"
                        }
                        val userName = SessionManager(ctx).getUser()?.name?.trim() ?: ""
                        val firstName = if (userName.isNotEmpty()) userName.split(" ")[0] else ""
                        binding.txtExploreCount.text = if (firstName.isNotEmpty()) {
                            "$greeting, $firstName • ${list.size} mitra kuliner surplus aktif"
                        } else {
                            "Menampilkan ${list.size} mitra kuliner surplus aktif"
                        }

                        if (list.isEmpty()) {
                            binding.layoutExploreEmpty.visibility = View.VISIBLE
                            binding.txtExploreEmptyMsg.text = "Belum ada mitra yang cocok dengan filter ini. Coba klik Reset."
                        } else {
                            binding.layoutExploreEmpty.visibility = View.GONE
                        }
                    } else {
                        binding.layoutExploreEmpty.visibility = View.VISIBLE
                        val msg = if (json.has("message")) json.getString("message") else "Gagal memuat data mitra"
                        binding.txtExploreEmptyMsg.text = msg
                    }
                } catch (e: Exception) {
                    Log.e("ExploreFragment", "Parse error: ${e.message}")
                    binding.layoutExploreEmpty.visibility = View.VISIBLE
                    binding.txtExploreEmptyMsg.text = "Gagal memparsing respons server."
                }
            },
            { error ->
                binding.progressExplore.visibility = View.GONE
                binding.layoutExploreEmpty.visibility = View.VISIBLE
                binding.txtExploreCount.text = "Gagal terhubung ke server"
                binding.txtExploreEmptyMsg.text = "Tidak dapat menghubungi ${ApiConfig.getBaseUrl(ctx)}. Pastikan Apache & MySQL XAMPP berjalan."
                Log.e("ExploreFragment", "Volley error: ${error.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> = hashMapOf(
                "search" to search,
                "city" to city,
                "category" to category,
                "only_halal" to onlyHalal.toString(),
                "only_available" to onlyAvailable.toString(),
                "only_byoc" to onlyByoc.toString(),
                "sort" to sort
            )
        }
        queue.add(request)
    }
}
