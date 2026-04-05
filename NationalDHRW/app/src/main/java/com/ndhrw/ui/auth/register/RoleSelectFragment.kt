package com.ndhrw.ui.auth.register

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ndhrw.R
import com.ndhrw.databinding.FragmentRoleSelectBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RoleSelectFragment : Fragment() {
    private var _binding: FragmentRoleSelectBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRoleSelectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.cardPatient.setOnClickListener {
            findNavController().navigate(R.id.action_roleSelect_to_registerPatient)
        }
        binding.cardDoctor.setOnClickListener {
            findNavController().navigate(R.id.action_roleSelect_to_registerDoctor)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
