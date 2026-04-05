package com.ndhrw.presentation.records.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.ndhrw.databinding.FragmentRecordDetailBinding
import com.ndhrw.utils.toDateString
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecordDetailFragment : Fragment() {
    private var _binding: FragmentRecordDetailBinding? = null
    private val binding get() = _binding!!
    private val args: RecordDetailFragmentArgs by navArgs()
    private val viewModel: RecordDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadRecord(args.recordId)

        viewModel.record.observe(viewLifecycleOwner) { record ->
            record ?: return@observe
            binding.apply {
                tvTitle.text = record.title
                tvType.text = record.recordType.replace("_", " ")
                tvIssuedBy.text = "By: ${record.issuedBy}"
                tvHospital.text = record.issuedByHospital // Fixed field name
                tvDate.text = record.issuedDate.toDateString()
                tvDescription.text = record.description.ifEmpty { "No description" }
            }
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
