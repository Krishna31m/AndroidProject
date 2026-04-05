package com.ndhrw.presentation.auth.register

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ndhrw.R
import com.ndhrw.databinding.FragmentRegisterBinding
import com.ndhrw.presentation.MainActivity
import com.ndhrw.utils.Resource
import com.ndhrw.utils.hide
import com.ndhrw.utils.isValidEmail
import com.ndhrw.utils.show
import com.ndhrw.utils.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinners()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener { validateAndRegister() }
        binding.tvLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> {
                    binding.progressBar.hide()
                    startActivity(Intent(requireActivity(), MainActivity::class.java))
                    requireActivity().finish()
                }
                is Resource.Error -> { binding.progressBar.hide(); toast(res.message) }
                else -> {}
            }
        }
    }

    private fun setupSpinners() {
        binding.spinnerGender.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("Select Gender", "Male", "Female", "Other"))
        binding.spinnerBloodGroup.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"))
    }

    private fun validateAndRegister() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val dob = binding.etDob.text.toString().trim()
        val gender = binding.spinnerGender.selectedItem.toString()
        val bloodGroup = binding.spinnerBloodGroup.selectedItem.toString()
        val address = binding.etAddress.text.toString().trim()

        if (!email.isValidEmail()) { toast("Enter valid email"); return }
        if (pass.length < 6) { toast("Password must be at least 6 characters"); return }
        if (name.isEmpty()) { toast("Enter full name"); return }
        if (dob.isEmpty()) { toast("Enter date of birth"); return }
        if (gender == "Select Gender") { toast("Select gender"); return }

        viewModel.registerWithEmail(email, pass, name, dob, gender, bloodGroup, address)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
