package com.ubaya.sisarasa.fragments

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ubaya.sisarasa.adapters.RescueBagAdapter
import com.ubaya.sisarasa.databinding.FragmentMerchantBagsBinding
import com.ubaya.sisarasa.models.Merchant

class MerchantBagsFragment : Fragment() {
    private lateinit var binding: FragmentMerchantBagsBinding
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
        binding = FragmentMerchantBagsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val m = merchant ?: return
        binding.rvMerchantBags.layoutManager = LinearLayoutManager(requireContext())
        if (m.rescue_bags.isEmpty()) {
            binding.txtBagsTabEmpty.visibility = View.VISIBLE
        } else {
            binding.txtBagsTabEmpty.visibility = View.GONE
            binding.rvMerchantBags.adapter = RescueBagAdapter(m, m.rescue_bags)
        }
    }

    companion object {
        private const val ARG_MERCHANT = "arg_merchant"

        @JvmStatic
        fun newInstance(merchant: Merchant) = MerchantBagsFragment().apply {
            arguments = Bundle().apply {
                putSerializable(ARG_MERCHANT, merchant)
            }
        }
    }
}
