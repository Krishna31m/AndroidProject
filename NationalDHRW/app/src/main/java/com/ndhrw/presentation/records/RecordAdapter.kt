package com.ndhrw.presentation.records
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ndhrw.R
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.databinding.ItemHealthRecordBinding
import com.ndhrw.utils.toDateString

class RecordAdapter(private val onClick: (HealthRecordEntity) -> Unit) :
    ListAdapter<HealthRecordEntity, RecordAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemHealthRecordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(record: HealthRecordEntity) {
            binding.tvTitle.text = record.title
            binding.tvIssuedBy.text = record.issuedBy.ifEmpty { "Unknown" }
            binding.tvDate.text = record.issuedDate.toDateString()
            binding.tvType.text = record.recordType.replace("_", " ")
            binding.tvType.setBackgroundResource(when (record.recordType) {
                "PRESCRIPTION" -> R.color.type_prescription
                "LAB_REPORT" -> R.color.type_lab
                "VACCINATION" -> R.color.type_vaccine
                "DISCHARGE" -> R.color.type_discharge
                "SCAN" -> R.color.type_scan
                else -> R.color.type_other
            })
            binding.root.setOnClickListener { onClick(record) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemHealthRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<HealthRecordEntity>() {
            override fun areItemsTheSame(a: HealthRecordEntity, b: HealthRecordEntity) = a.recordId == b.recordId
            override fun areContentsTheSame(a: HealthRecordEntity, b: HealthRecordEntity) = a == b
        }
    }
}
