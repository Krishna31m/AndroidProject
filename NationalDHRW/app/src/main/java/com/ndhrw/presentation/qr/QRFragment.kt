package com.ndhrw.presentation.qr
import android.graphics.Bitmap
import android.os.Bundle
import android.os.CountDownTimer
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.ndhrw.databinding.FragmentQrBinding
import com.ndhrw.utils.Resource
import com.ndhrw.utils.hide
import com.ndhrw.utils.show
import com.ndhrw.utils.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QRFragment : Fragment() {
    private var _binding: FragmentQrBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QRViewModel by viewModels()
    private var countDownTimer: CountDownTimer? = null

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentQrBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btn30Min.setOnClickListener { viewModel.generateQR(30) }
        binding.btn2Hours.setOnClickListener { viewModel.generateQR(120) }
        binding.btn24Hours.setOnClickListener { viewModel.generateQR(1440) }
        observeQR()
    }

    private fun observeQR() {
        viewModel.qrState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> {
                    binding.progressBar.hide()
                    generateQRBitmap(res.data)
                    startCountdown()
                }
                is Resource.Error -> { binding.progressBar.hide(); toast(res.message) }
                else -> {}
            }
        }
    }

    private fun generateQRBitmap(content: String) {
        try {
            val matrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, 600, 600)
            val bitmap = BarcodeEncoder().createBitmap(matrix)
            binding.ivQrCode.setImageBitmap(bitmap)
            binding.layoutQr.show()
            binding.tvQrInfo.text = "Show this QR to your doctor for secure access"
        } catch (e: Exception) { toast("QR generation error") }
    }

    private fun startCountdown() {
        countDownTimer?.cancel()
        // Default 30 min countdown
        countDownTimer = object : CountDownTimer(30 * 60 * 1000L, 1000) {
            override fun onTick(ms: Long) {
                val min = ms / 60000; val sec = (ms % 60000) / 1000
                binding.tvTimer.text = String.format("Expires in: %02d:%02d", min, sec)
            }
            override fun onFinish() {
                binding.tvTimer.text = "QR Expired"
                binding.ivQrCode.alpha = 0.3f
            }
        }.start()
    }

    override fun onDestroyView() { countDownTimer?.cancel(); super.onDestroyView(); _binding = null }
}
