package com.ndhrw.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ndhrw.R
import com.ndhrw.databinding.FragmentHomeBinding
import com.ndhrw.ui.emergency.EmergencyActivity
import com.ndhrw.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var recentRecordsAdapter: RecentRecordsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
        viewModel.loadProfile()
    }

    private fun setupRecyclerViews() {
        recentRecordsAdapter = RecentRecordsAdapter { record ->
            val bundle = Bundle().apply { putString("recordId", record.recordId) }
            findNavController().navigate(R.id.action_homeFragment_to_recordDetailFragment, bundle)
        }
        binding.rvRecentRecords.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentRecordsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnEmergency.setOnClickListener {
            startActivity(Intent(requireActivity(), EmergencyActivity::class.java))
        }
        binding.btnAddRecord.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addRecordFragment)
        }
        binding.btnShareQR.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_qrGenerateFragment)
        }
        binding.cardVitals.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_vitalsFragment)
        }
        binding.cardMedications.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_medicationsFragment)
        }
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.syncData()
        }
    }

    private fun observeViewModel() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> binding.shimmerLayout.startShimmer()
                is Resource.Success -> {
                    binding.shimmerLayout.stopShimmer()
                    binding.shimmerLayout.visibility = View.GONE
                    binding.mainContent.visibility = View.VISIBLE
                    val profile = state.data
                    binding.tvWelcome.text = "Hello, ${profile.fullName.split(" ").first()} 👋"
                    binding.tvHealthId.text = "Health ID: ${profile.healthId}"
                    binding.tvBloodGroup.text = profile.bloodGroup
                    binding.tvAge.text = com.ndhrw.utils.DateUtils.getAge(profile.dateOfBirth)
                    loadRecordsForProfile(profile.healthId)
                }
                is Resource.Error -> {
                    binding.shimmerLayout.stopShimmer()
                }
            }
        }

        viewModel.syncState.observe(viewLifecycleOwner) { state ->
            if (state !is Resource.Loading) {
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun loadRecordsForProfile(healthId: String) {
        viewModel.getRecentRecords(healthId).observe(viewLifecycleOwner) { records ->
            recentRecordsAdapter.submitList(records)
            binding.tvNoRecords.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.getActiveMedications(healthId).observe(viewLifecycleOwner) { meds ->
            binding.tvActiveMeds.text = "${meds.size} Active"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
