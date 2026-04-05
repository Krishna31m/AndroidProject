package com.ndhrw.presentation.records.add
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.*
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ndhrw.databinding.FragmentAddRecordBinding
import com.ndhrw.utils.*
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddRecordFragment : Fragment() {
    private var _binding: FragmentAddRecordBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddRecordViewModel by viewModels()
    private var selectedFileUri: Uri? = null
    private var selectedDate: Long = System.currentTimeMillis()

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedFileUri = result.data?.data
            binding.tvFileName.text = selectedFileUri?.lastPathSegment ?: "File selected"
            binding.tvFileName.show()
        }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentAddRecordBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinners()
        binding.btnPickFile.setOnClickListener { pickFile() }
        binding.etDate.setText(selectedDate.toDateString())
        binding.btnSave.setOnClickListener { saveRecord() }
        viewModel.saveState.observe(viewLifecycleOwner) { res ->
            when (res) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> { binding.progressBar.hide(); toast("Record saved!"); findNavController().navigateUp() }
                is Resource.Error -> { binding.progressBar.hide(); toast(res.message) }
                else -> {}
            }
        }
    }

    private fun setupSpinners() {
        binding.spinnerType.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("PRESCRIPTION", "LAB_REPORT", "DISCHARGE", "VACCINATION", "SCAN", "OTHER"))
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) }
        pickFileLauncher.launch(intent)
    }

    private fun saveRecord() {
        viewModel.saveRecord(
            title = binding.etTitle.text.toString().trim(),
            type = binding.spinnerType.selectedItem.toString(),
            issuedBy = binding.etIssuedBy.text.toString().trim(),
            hospitalName = binding.etHospital.text.toString().trim(),
            description = binding.etDescription.text.toString().trim(),
            date = selectedDate,
            fileUri = selectedFileUri,
            fileType = if (selectedFileUri?.toString()?.endsWith("pdf") == true) "PDF" else "IMAGE"
        )
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
