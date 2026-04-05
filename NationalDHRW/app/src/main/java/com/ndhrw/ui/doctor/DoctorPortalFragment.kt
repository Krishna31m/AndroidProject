package com.ndhrw.ui.doctor

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.ndhrw.databinding.FragmentDoctorPortalBinding
import com.ndhrw.ui.qr.QRViewModel
import com.ndhrw.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DoctorPortalFragment : Fragment() {

    private var _binding: FragmentDoctorPortalBinding? = null
    private val binding get() = _binding!!
    private val qrViewModel: QRViewModel by viewModels()

    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result: ScanIntentResult ->
        if (result.contents != null) {
            qrViewModel.lookupPatientByQR(result.contents)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDoctorPortalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnScanQR.setOnClickListener {
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                setPrompt("Scan Patient's Health QR Code")
                setCameraId(0)
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            barcodeLauncher.launch(options)
        }
    }

    private fun observeViewModel() {
        qrViewModel.patientState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.patientCard.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.patientCard.visibility = View.VISIBLE
                    val p = state.data
                    binding.tvPatientName.text = p.fullName
                    binding.tvPatientId.text = p.healthId
                    binding.tvBloodGroup.text = p.bloodGroup
                    binding.tvAllergies.text = if (p.allergies.isEmpty()) "None" else p.allergies.joinToString(", ")
                    binding.tvConditions.text = if (p.chronicConditions.isEmpty()) "None" else p.chronicConditions.joinToString(", ")
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
