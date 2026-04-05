package com.ndhrw.presentation.records.list
import android.os.Bundle
import android.view.*
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.ndhrw.R
import com.ndhrw.databinding.FragmentRecordsBinding
import com.ndhrw.presentation.records.RecordAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecordsFragment : Fragment() {
    private var _binding: FragmentRecordsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RecordsViewModel by viewModels()
    private lateinit var adapter: RecordAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentRecordsBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupChips()
        observeRecords()
        binding.fabAdd.setOnClickListener { findNavController().navigate(R.id.action_records_to_addRecord) }
    }

    private fun setupRecyclerView() {
        adapter = RecordAdapter { record ->
            val action = RecordsFragmentDirections.actionRecordsToRecordDetail(record.recordId)
            findNavController().navigate(action)
        }
        binding.rvRecords.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecords.adapter = adapter
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = false
            override fun onQueryTextChange(q: String?): Boolean { viewModel.search(q ?: ""); return true }
        })
    }

    private fun setupChips() {
        val types = listOf("ALL" to null, "Prescription" to "PRESCRIPTION", "Lab Report" to "LAB_REPORT",
            "Discharge" to "DISCHARGE", "Vaccination" to "VACCINATION", "Scan" to "SCAN")
        types.forEach { (label, type) ->
            val chip = Chip(requireContext()).apply {
                text = label
                isCheckable = true
                setOnClickListener { viewModel.filterByType(type) }
            }
            binding.chipGroup.addView(chip)
        }
        (binding.chipGroup.getChildAt(0) as? Chip)?.isChecked = true
    }

    private fun observeRecords() {
        viewModel.records.observe(viewLifecycleOwner) { records ->
            adapter.submitList(records)
            binding.tvEmpty.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
