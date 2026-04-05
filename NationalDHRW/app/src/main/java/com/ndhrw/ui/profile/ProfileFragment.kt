package com.ndhrw.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.ndhrw.databinding.FragmentProfileBinding
import com.ndhrw.ui.home.HomeViewModel
import com.ndhrw.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadProfile()
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            if (state is Resource.Success) {
                val p = state.data
                binding.tvName.text = p.fullName
                binding.tvHealthId.text = p.healthId
                binding.tvPhone.text = p.phone
                binding.tvBloodGroup.text = "Blood Group: ${p.bloodGroup}"
                binding.tvDob.text = "DOB: ${p.dateOfBirth}"
                binding.tvAllergies.text = "Allergies: ${if (p.allergies.isEmpty()) "None" else p.allergies.joinToString(", ")}"
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

class ProfileEditFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(com.ndhrw.R.layout.fragment_profile, container, false)
}
