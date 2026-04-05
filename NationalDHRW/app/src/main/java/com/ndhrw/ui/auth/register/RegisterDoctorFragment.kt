package com.ndhrw.ui.auth.register

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.ndhrw.databinding.FragmentRegisterDoctorBinding
import com.ndhrw.ui.MainActivity
import com.ndhrw.ui.auth.AuthViewModel
import com.ndhrw.utils.Resource
import com.ndhrw.utils.isValidEmail
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterDoctorFragment : Fragment() {
    private var _binding: FragmentRegisterDoctorBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterDoctorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnRegisterDoctor.setOnClickListener {
            if (validateForm()) {
                viewModel.createDoctorProfile(
                    fullName = binding.etFullName.text.toString().trim(),
                    specialty = binding.etSpecialty.text.toString().trim(),
                    regNumber = binding.etRegNumber.text.toString().trim(),
                    hospital = binding.etHospital.text.toString().trim(),
                    email = binding.etEmail.text.toString().trim(),
                    pass = binding.etPassword.text.toString().trim()
                )
            }
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true
        val name = binding.etFullName.text.toString().trim()
        val specialty = binding.etSpecialty.text.toString().trim()
        val regNo = binding.etRegNumber.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()

        if (name.isEmpty()) {
            binding.etFullName.error = "Full name is required"
            isValid = false
        }
        if (specialty.isEmpty()) {
            binding.etSpecialty.error = "Specialty is required"
            isValid = false
        }
        if (regNo.isEmpty()) {
            binding.etRegNumber.error = "Registration number is required"
            isValid = false
        }
        if (email.isEmpty() || !email.isValidEmail()) {
            binding.etEmail.error = "Enter a valid email"
            isValid = false
        }
        if (pass.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            isValid = false
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegisterDoctor.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Doctor profile created successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireActivity(), MainActivity::class.java))
                    requireActivity().finish()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegisterDoctor.isEnabled = true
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
