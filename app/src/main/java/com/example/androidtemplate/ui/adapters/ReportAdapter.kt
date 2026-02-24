package com.example.androidtemplate.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.androidtemplate.R
import com.example.androidtemplate.databinding.ItemReportBinding
import com.example.androidtemplate.model.DisasterReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportAdapter : ListAdapter<DisasterReport, ReportAdapter.ReportViewHolder>(DiffCallback) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReportViewHolder(private val binding: ItemReportBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(report: DisasterReport) {
            binding.tvDescription.text = report.description
            binding.chipDisasterType.text = report.disasterType
            binding.tvTimestamp.text = dateFormat.format(Date(report.timestamp))
            binding.tvLocation.text = String.format(
                Locale.getDefault(),
                "%.4f, %.4f",
                report.latitude,
                report.longitude
            )
            binding.tvUserId.text = if (report.userId.length > 8) {
                "ID: …${report.userId.takeLast(6)}"
            } else {
                "ID: ${report.userId}"
            }

            // Color-code chip by disaster type
            val chipColor = when (report.disasterType.lowercase()) {
                "flood" -> ContextCompat.getColor(binding.root.context, R.color.chipFlood)
                "fire" -> ContextCompat.getColor(binding.root.context, R.color.chipFire)
                "earthquake" -> ContextCompat.getColor(binding.root.context, R.color.chipEarthquake)
                else -> ContextCompat.getColor(binding.root.context, R.color.colorPrimary)
            }
            binding.chipDisasterType.chipBackgroundColor =
                android.content.res.ColorStateList.valueOf(chipColor)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<DisasterReport>() {
        override fun areItemsTheSame(oldItem: DisasterReport, newItem: DisasterReport): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DisasterReport, newItem: DisasterReport): Boolean =
            oldItem == newItem
    }
}
