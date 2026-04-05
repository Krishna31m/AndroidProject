package com.ndhrw.presentation.emergency
import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.ndhrw.databinding.FragmentEmergencyBinding
import com.ndhrw.ui.emergency.EmergencyActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmergencyFragment : Fragment() {
    private var _binding: FragmentEmergencyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentEmergencyBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnOpenEmergency.setOnClickListener {
            startActivity(Intent(requireActivity(), EmergencyActivity::class.java))
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
