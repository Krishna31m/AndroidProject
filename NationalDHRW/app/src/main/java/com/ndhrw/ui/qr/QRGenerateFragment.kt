package com.ndhrw.ui.qr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ndhrw.R
import com.ndhrw.databinding.FragmentQrGenerateBinding
import com.ndhrw.utils.Constants
import com.ndhrw.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QRGenerateFragment : Fragment() {

    private var _binding: FragmentQrGenerateBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QRViewModel by viewModels()
    private var healthId = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQrGenerateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        healthId = arguments?.getString("healthId") ?: ""
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnGenerateQR.setOnClickListener {
            val selectedTypes = mutableListOf<String>()
            if (binding.cbPrescriptions.isChecked) selectedTypes.add(Constants.RECORD_PRESCRIPTION)
            if (binding.cbLabReports.isChecked) selectedTypes.add(Constants.RECORD_LAB_REPORT)
            if (binding.cbScans.isChecked) selectedTypes.add(Constants.RECORD_SCAN)
            if (binding.cbVaccinations.isChecked) selectedTypes.add(Constants.RECORD_VACCINATION)
            if (binding.cbDischarge.isChecked) selectedTypes.add(Constants.RECORD_DISCHARGE)

            if (selectedTypes.isEmpty()) {
                Toast.makeText(requireContext(), "Select at least one record type to share", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val duration = when (binding.rgExpiry.checkedRadioButtonId) {
                R.id.rb30min -> Constants.QR_EXPIRY_30_MIN
                R.id.rb1hr -> Constants.QR_EXPIRY_1_HOUR
                R.id.rb2hr -> Constants.QR_EXPIRY_2_HOURS
                else -> Constants.QR_EXPIRY_1_HOUR
            }

            viewModel.generateQR(
                healthId = healthId,
                ownerName = "",
                selectedRecordTypes = selectedTypes,
                expiryDurationMs = duration,
                purpose = binding.etPurpose.text.toString().ifEmpty { "Medical consultation" }
            )
        }

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
    }

    private fun observeViewModel() {
        viewModel.qrState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.qrCard.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.qrCard.visibility = View.VISIBLE
                    binding.ivQrCode.setImageBitmap(state.data)
                    binding.tvQrInstructions.visibility = View.VISIBLE
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
