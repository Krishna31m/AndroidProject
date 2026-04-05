package com.ndhrw.ui.wallet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.ndhrw.R
import com.ndhrw.databinding.FragmentWalletBinding
import com.ndhrw.utils.Constants
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletFragment : Fragment() {
    private var _binding: FragmentWalletBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WalletViewModel by viewModels()
    private var healthId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWalletBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Get healthId from shared prefs or ViewModel
        healthId = arguments?.getString("healthId") ?: ""

        binding.fabAddRecord.setOnClickListener {
            findNavController().navigate(R.id.action_walletFragment_to_addRecordFragment)
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadRecords(null)
                    1 -> loadRecords(Constants.RECORD_PRESCRIPTION)
                    2 -> loadRecords(Constants.RECORD_LAB_REPORT)
                    3 -> loadRecords(Constants.RECORD_SCAN)
                    4 -> loadRecords(Constants.RECORD_VACCINATION)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
        loadRecords(null)
    }

    private fun loadRecords(type: String?) {
        val liveData = if (type == null) viewModel.getAllRecords(healthId)
        else viewModel.getRecordsByType(healthId, type)
        // observe and update RecyclerView
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}