package com.ndhrw.presentation.vitals
import android.app.AlertDialog
import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.data.*
import com.ndhrw.databinding.FragmentVitalsBinding
import com.ndhrw.utils.Resource
import com.ndhrw.utils.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VitalsFragment : Fragment() {
    private var _binding: FragmentVitalsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: VitalsViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentVitalsBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeVitals()
        binding.btnAddBp.setOnClickListener { showAddBpDialog() }
        binding.btnAddSugar.setOnClickListener { showAddDialog("BLOOD_SUGAR", "Blood Sugar", "mg/dL") }
        binding.btnAddSpo2.setOnClickListener { showAddDialog("SPO2", "SpO2", "%") }
        binding.btnAddWeight.setOnClickListener { showAddDialog("WEIGHT", "Weight", "kg") }
        viewModel.saveState.observe(viewLifecycleOwner) { res ->
            if (res is Resource.Success) toast("Vital saved!")
            else if (res is Resource.Error) toast(res.message)
        }
    }

    private fun observeVitals() {
        viewModel.bpVitals.observe(viewLifecycleOwner) { vitals ->
            val entries = vitals.reversed().mapIndexed { i, v -> Entry(i.toFloat(), v.value) }
            if (entries.isNotEmpty()) {
                val dataSet = LineDataSet(entries, "Systolic BP").apply { color = 0xFF1565C0.toInt(); setCircleColor(0xFF1565C0.toInt()) }
                binding.chartBp.data = LineData(dataSet)
                binding.chartBp.invalidate()
            }
            binding.tvLatestBp.text = vitals.firstOrNull()?.let { "${it.value.toInt()}/${it.value2.toInt()} mmHg" } ?: "No data"
        }
        viewModel.sugarVitals.observe(viewLifecycleOwner) { vitals ->
            val entries = vitals.reversed().mapIndexed { i, v -> Entry(i.toFloat(), v.value) }
            if (entries.isNotEmpty()) {
                binding.chartSugar.data = LineData(LineDataSet(entries, "Blood Sugar").apply { color = 0xFF00897B.toInt() })
                binding.chartSugar.invalidate()
            }
            binding.tvLatestSugar.text = vitals.firstOrNull()?.let { "${it.value} mg/dL" } ?: "No data"
        }
    }

    private fun showAddBpDialog() {
        val layout = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(48,16,48,0) }
        val etSystolic = EditText(requireContext()).apply { hint = "Systolic (e.g. 120)" }
        val etDiastolic = EditText(requireContext()).apply { hint = "Diastolic (e.g. 80)" }
        layout.addView(etSystolic); layout.addView(etDiastolic)
        AlertDialog.Builder(requireContext()).setTitle("Add Blood Pressure").setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val s = etSystolic.text.toString().toFloatOrNull() ?: return@setPositiveButton
                val d = etDiastolic.text.toString().toFloatOrNull() ?: return@setPositiveButton
                viewModel.addVital("BP", s, d, "mmHg", "")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showAddDialog(type: String, title: String, unit: String) {
        val et = EditText(requireContext()).apply { hint = "Enter value" }
        val layout = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL; setPadding(48,16,48,0); addView(et) }
        AlertDialog.Builder(requireContext()).setTitle("Add $title").setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val v = et.text.toString().toFloatOrNull() ?: return@setPositiveButton
                viewModel.addVital(type, v, 0f, unit, "")
            }.setNegativeButton("Cancel", null).show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
