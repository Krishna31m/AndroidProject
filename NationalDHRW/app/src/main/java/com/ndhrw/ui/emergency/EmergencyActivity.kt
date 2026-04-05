package com.ndhrw.ui.emergency

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ndhrw.databinding.ActivityEmergencyBinding
import com.ndhrw.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmergencyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmergencyBinding
    private val viewModel: EmergencyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Show over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Prevent screenshots for privacy
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)

        binding = ActivityEmergencyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
        
        Log.d("EmergencyActivity", "Loading emergency data...")
        viewModel.loadEmergencyData()
    }

    private fun setupClickListeners() {
        binding.btnClose.setOnClickListener { finish() }
        
        binding.btnCallEmergency.setOnClickListener {
            try {
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                intent.data = android.net.Uri.parse("tel:112")
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Could not open dialer", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnCallContact.setOnClickListener {
            val state = viewModel.emergencyState.value
            if (state is Resource.Success) {
                val phone = state.data.emergencyContactPhone
                if (phone.isNotEmpty()) {
                    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL)
                    intent.data = android.net.Uri.parse("tel:$phone")
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "No emergency contact phone available", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.emergencyState.observe(this) { resource ->
            Log.d("EmergencyActivity", "State changed: ${resource::class.java.simpleName}")
            when (resource) {
                is Resource.Loading -> {
                    binding.loadingGroup.visibility = View.VISIBLE
                    binding.contentGroup.visibility = View.GONE
                }
                is Resource.Success -> {
                    val it = resource.data
                    binding.tvPatientName.text = it.fullName
                    binding.tvHealthId.text = "Health ID: ${it.healthId}"
                    binding.tvBloodGroup.text = it.bloodGroup
                    binding.tvAge.text = "Age: ${com.ndhrw.utils.DateUtils.getAge(it.dateOfBirth)}"
                    binding.tvAllergies.text = if (it.allergies.isEmpty()) "None known"
                        else it.allergies.joinToString(", ")
                    binding.tvConditions.text = if (it.chronicConditions.isEmpty()) "None"
                        else it.chronicConditions.joinToString(", ")
                    binding.tvEmergencyContact.text = "${it.emergencyContactName} (${it.emergencyContactRelation})"
                    binding.tvEmergencyPhone.text = it.emergencyContactPhone
                    
                    binding.loadingGroup.visibility = View.GONE
                    binding.contentGroup.visibility = View.VISIBLE
                }
                is Resource.Error -> {
                    binding.loadingGroup.visibility = View.GONE
                    Log.e("EmergencyActivity", "Error loading data: ${resource.message}")
                    Toast.makeText(this, "Error: ${resource.message}", Toast.LENGTH_LONG).show()
                    
                    // Show basic UI even on error so user can still call 112
                    binding.contentGroup.visibility = View.VISIBLE
                    binding.tvPatientName.text = "Error loading details"
                    binding.tvHealthId.text = resource.message
                }
            }
        }
    }
}
