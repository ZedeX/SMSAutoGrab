package com.smscodereader.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smscodereader.data.CodeHistory
import com.smscodereader.databinding.ItemCodeHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CodeHistoryAdapter(
    private val onClick: (CodeHistory) -> Unit,
    private val onDelete: (CodeHistory) -> Unit
) : ListAdapter<CodeHistory, CodeHistoryAdapter.ViewHolder>(DiffCallback) {

    companion object DiffCallback : DiffUtil.ItemCallback<CodeHistory>() {
        override fun areItemsTheSame(oldItem: CodeHistory, newItem: CodeHistory): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: CodeHistory, newItem: CodeHistory): Boolean {
            return oldItem == newItem
        }
    }

    class ViewHolder(val binding: ItemCodeHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCodeHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        with(holder.binding) {
            tvSender.text = "发送方: ${item.sender}"
            tvCode.text = "验证码: ${item.code}"
            tvTime.text = "时间: ${sdf.format(Date(item.timestamp))}"

            root.setOnClickListener { onClick(item) }
            btnCopy.setOnClickListener { onClick(item) }
            btnDelete.setOnClickListener { onDelete(item) }
        }
    }
}
