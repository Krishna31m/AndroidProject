package com.ndhrw.presentation.auth.login

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.R
import com.ndhrw.databinding.FragmentLoginBinding
import com.ndhrw.presentation.MainActivity
import com.ndhrw.utils.Resource
import com.ndhrw.utils.SessionManager
import com.ndhrw.utils.hide
import com.ndhrw.utils.isValidEmail
import com.ndhrw.utils.show
import com.ndhrw.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()
    
    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var sessionManager: SessionManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        // Email Login
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()
            if (!email.isValidEmail()) { toast("Enter valid email"); return@setOnClickListener }
            if (pass.length < 6) { toast("Password must be at least 6 characters"); return@setOnClickListener }
            viewModel.loginWithEmail(email, pass)
        }

        // Forgot Password
        binding.tvForgotPassword.setOnClickListener { showForgotPasswordDialog() }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    private fun showForgotPasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_forgot_password, null)
        val etEmail = dialogView.findViewById<TextInputEditText>(R.id.etEmailReset)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Reset Password")
            .setMessage("Enter your email to receive a reset link")
            .setView(dialogView)
            .setPositiveButton("Send") { _, _ ->
                val email = etEmail.text.toString().trim()
                if (email.isValidEmail()) viewModel.resetPassword(email)
                else toast("Invalid email")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> {
                    binding.progressBar.hide()
                    if (auth.currentUser != null) {
                        navigateToMain()
                    } else {
                        toast("Password reset email sent!")
                    }
                }
                is Resource.Error -> { 
                    binding.progressBar.hide()
                    toast(res.message) 
                }
                else -> {}
            }
        }
    }

    private fun navigateToMain() {
        if (sessionManager.isProfileComplete) {
            startActivity(Intent(requireActivity(), MainActivity::class.java))
            requireActivity().finish()
        } else {
            // If profile not found in Firestore/Local, redirect to register to complete it
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
