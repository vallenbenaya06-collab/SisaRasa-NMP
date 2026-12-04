package com.ubaya.sisarasa.fragments

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ubaya.sisarasa.databinding.FragmentMerchantInfoBinding
import com.ubaya.sisarasa.models.Merchant
import com.ubaya.sisarasa.utils.FormatUtils

class MerchantInfoFragment : Fragment() {
    private lateinit var binding: FragmentMerchantInfoBinding
    private var merchant: Merchant? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            merchant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getSerializable(ARG_MERCHANT, Merchant::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getSerializable(ARG_MERCHANT) as Merchant?
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMerchantInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val m = merchant ?: return
        binding.txtInfoStory.text = m.story
        val byocLine = if (m.allows_byoc == 1) {
            "✓ Mendukung Bawa Wadah Sendiri (BYOC: hemat ekstra ${FormatUtils.toRupiah(m.byoc_discount_idr)}/porsi)"
        } else {
            "• Menggunakan kemasan food-grade tertutup dari toko"
        }
        val halalLine = if (m.is_halal == 1) "✓ Terverifikasi Halal" else "• Non-Halal / Mengandung bahan khusus (cek label alergen)"
        binding.txtInfoSafetyChecklist.text =
            "✓ Surplus produksi segar hari ini (bukan makanan sisa meja)\n" +
            "$halalLine\n" +
            "$byocLine"
        binding.txtInfoAddress.text = "${m.address}\n(${m.district}, ${m.city})"
        binding.txtInfoHours.text = "Jam tutup toko: ${m.closing_time} WIB • Telepon: ${m.phone_store}"
    }

    companion object {
        private const val ARG_MERCHANT = "arg_merchant"

        @JvmStatic
        fun newInstance(merchant: Merchant) = MerchantInfoFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_MERCHANT, merchant)
            }
        }
    }
}
