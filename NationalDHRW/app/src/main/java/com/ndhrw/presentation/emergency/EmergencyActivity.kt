package com.ndhrw.presentation.emergency
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.ndhrw.databinding.ActivityEmergencyBinding
import com.ndhrw.data.local.db.NDHRWDatabase
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class EmergencyActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEmergencyBinding
    @Inject lateinit var sessionManager: SessionManager
    @Inject lateinit var db: NDHRWDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        binding = ActivityEmergencyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadEmergencyData()
        binding.btnClose.setOnClickListener { finish() }
    }

    private fun loadEmergencyData() {
        CoroutineScope(Dispatchers.IO).launch {
            val user = db.userDao().getUserByHealthId(sessionManager.healthId)
            withContext(Dispatchers.Main) {
                user?.let {
                    binding.tvPatientName.text = it.name
                    binding.tvBloodGroup.text = it.bloodGroup.ifEmpty { "Unknown" }
                    binding.tvHealthId.text = "Health ID: ${it.healthId}"
                    binding.tvAllergies.text = if (it.allergies == "[]") "None known"
                        else it.allergies.replace("[","").replace("]","").replace("\"","")
                    binding.tvConditions.text = if (it.chronicConditions == "[]") "None"
                        else it.chronicConditions.replace("[","").replace("]","").replace("\"","")
                    binding.tvEmergencyContact.text = "${it.emergencyContactName}\n${it.emergencyContactPhone}"
                }
            }
        }
    }
}
