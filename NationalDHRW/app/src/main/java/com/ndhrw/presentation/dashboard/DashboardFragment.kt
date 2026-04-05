package com.ndhrw.presentation.dashboard
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ndhrw.R
import com.ndhrw.databinding.FragmentDashboardBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeData()
        setupQuickActions()
    }

    private fun observeData() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            binding.tvWelcome.text = "Hello, ${user.name.split(" ").first()} 👋"
            binding.tvHealthId.text = "Health ID: ${user.healthId}"
            binding.tvBloodGroup.text = user.bloodGroup.ifEmpty { "Not set" }
        }
        viewModel.allRecords.observe(viewLifecycleOwner) { records ->
            binding.tvRecordsCount.text = "${records.size} Records"
        }
        viewModel.activeMeds.observe(viewLifecycleOwner) { meds ->
            binding.tvMedsCount.text = "${meds.size} Active"
        }
    }

    private fun setupQuickActions() {
        binding.cardWallet.setOnClickListener { findNavController().navigate(R.id.action_dashboard_to_records) }
        binding.cardVitals.setOnClickListener { findNavController().navigate(R.id.action_dashboard_to_vitals) }
        binding.cardEmergency.setOnClickListener { findNavController().navigate(R.id.action_dashboard_to_emergency) }
        binding.cardQr.setOnClickListener { findNavController().navigate(R.id.action_dashboard_to_qr) }
        binding.fabAddRecord.setOnClickListener { findNavController().navigate(R.id.action_dashboard_to_addRecord) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
