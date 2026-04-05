package com.ndhrw.presentation.profile
import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.ndhrw.databinding.FragmentProfileBinding
import com.ndhrw.ui.auth.AuthActivity
import com.ndhrw.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var sessionManager: SessionManager

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvName.text = sessionManager.userName
        binding.tvHealthId.text = "Health ID: ${sessionManager.healthId}"
        binding.tvPhone.text = auth.currentUser?.email ?: ""
        
        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun performLogout() {
        auth.signOut()
        sessionManager.clearSession()
        sessionManager.isLoggedIn = false
        
        val intent = Intent(requireActivity(), AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
