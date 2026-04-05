package com.ndhrw.ui.auth.register

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.ndhrw.R
import com.ndhrw.databinding.FragmentRegisterPatientBinding
import com.ndhrw.ui.MainActivity
import com.ndhrw.ui.auth.AuthViewModel
import com.ndhrw.utils.Resource
import com.ndhrw.utils.isValidEmail
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
class RegisterPatientFragment : Fragment() {

    private var _binding: FragmentRegisterPatientBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()
    private var selectedDob = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterPatientBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDropdowns()
        setupDatePicker()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupDropdowns() {
        val bloodGroups = arrayOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        binding.actvBloodGroup.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, bloodGroups)
        )

        val genders = arrayOf("Male", "Female", "Other", "Prefer not to say")
        binding.actvGender.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genders)
        )

        val relations = arrayOf("Spouse", "Parent", "Sibling", "Child", "Friend", "Other")
        binding.actvRelation.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, relations)
        )
    }

    private fun setupDatePicker() {
        binding.etDob.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDob = String.format("%02d/%02d/%04d", day, month + 1, year)
                binding.etDob.setText(selectedDob)
            }, cal.get(Calendar.YEAR) - 25, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun setupClickListeners() {
        binding.btnCreateProfile.setOnClickListener {
            if (!validateForm()) return@setOnClickListener
            viewModel.createPatientProfile(
                email = binding.etEmail.text.toString().trim(),
                pass = binding.etPassword.text.toString().trim(),
                fullName = binding.etFullName.text.toString().trim(),
                dob = selectedDob,
                gender = binding.actvGender.text.toString(),
                bloodGroup = binding.actvBloodGroup.text.toString(),
                address = binding.etAddress.text.toString().trim(),
                emergencyName = binding.etEmergencyName.text.toString().trim(),
                emergencyPhone = binding.etEmergencyPhone.text.toString().trim(),
                emergencyRelation = binding.actvRelation.text.toString()
            )
        }
    }

    private fun validateForm(): Boolean {
        var valid = true
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()

        if (binding.etFullName.text.isNullOrBlank()) {
            binding.tilFullName.error = "Full name required"; valid = false
        } else { binding.tilFullName.error = null }

        if (selectedDob.isEmpty()) {
            binding.tilDob.error = "Date of birth required"; valid = false
        } else { binding.tilDob.error = null }

        if (binding.actvBloodGroup.text.isNullOrBlank()) {
            binding.tilBloodGroup.error = "Blood group required"; valid = false
        } else { binding.tilBloodGroup.error = null }

        if (email.isEmpty() || !email.isValidEmail()) {
            binding.tilEmail.error = "Valid email required"; valid = false
        } else { binding.tilEmail.error = null }

        if (pass.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"; valid = false
        } else { binding.tilPassword.error = null }

        if (binding.etEmergencyPhone.text?.length != 10) {
            binding.tilEmergencyPhone.error = "Valid phone required"; valid = false
        } else { binding.tilEmergencyPhone.error = null }

        return valid
    }

    private fun observeViewModel() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnCreateProfile.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Profile created successfully! 🎉", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireActivity(), MainActivity::class.java))
                    requireActivity().finish()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnCreateProfile.isEnabled = true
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
