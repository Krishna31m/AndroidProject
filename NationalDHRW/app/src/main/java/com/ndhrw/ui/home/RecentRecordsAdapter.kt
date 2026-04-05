package com.ndhrw.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ndhrw.R
import com.ndhrw.data.local.entity.HealthRecordEntity
import com.ndhrw.databinding.ItemRecentRecordBinding
import com.ndhrw.utils.Constants
import com.ndhrw.utils.DateUtils

class RecentRecordsAdapter(
    private val onItemClick: (HealthRecordEntity) -> Unit
) : ListAdapter<HealthRecordEntity, RecentRecordsAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemRecentRecordBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: HealthRecordEntity) {
            binding.tvTitle.text = record.title
            binding.tvSubtitle.text = record.issuedBy.ifEmpty { record.issuedByHospital }
            binding.tvDate.text = DateUtils.formatDate(record.issuedDate)
            binding.tvType.text = record.recordType.replace("_", " ")

            val iconRes: Int
            val colorRes: Int
            when (record.recordType) {
                Constants.RECORD_PRESCRIPTION -> {
                    iconRes = R.drawable.ic_medication
                    colorRes = R.color.type_prescription
                }
                Constants.RECORD_LAB_REPORT -> {
                    iconRes = R.drawable.ic_record
                    colorRes = R.color.type_lab
                }
                Constants.RECORD_VACCINATION -> {
                    iconRes = R.drawable.ic_health_cross
                    colorRes = R.color.type_vaccine
                }
                Constants.RECORD_SCAN -> {
                    iconRes = R.drawable.ic_record
                    colorRes = R.color.type_scan
                }
                Constants.RECORD_DISCHARGE -> {
                    iconRes = R.drawable.ic_record
                    colorRes = R.color.type_discharge
                }
                else -> {
                    iconRes = R.drawable.ic_record
                    colorRes = R.color.type_other
                }
            }

            binding.ivRecordIcon.setImageResource(iconRes)
            binding.cardIcon.setCardBackgroundColor(
                binding.root.context.getColor(colorRes)
            )

            binding.root.setOnClickListener { onItemClick(record) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<HealthRecordEntity>() {
        override fun areItemsTheSame(old: HealthRecordEntity, new: HealthRecordEntity) = old.recordId == new.recordId
        override fun areContentsTheSame(old: HealthRecordEntity, new: HealthRecordEntity) = old == new
    }
}
