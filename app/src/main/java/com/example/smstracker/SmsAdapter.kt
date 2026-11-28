package com.example.smstracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smstracker.databinding.ItemSmsMessageBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsAdapter(
    private var items: List<SmsMessageItem>
) : RecyclerView.Adapter<SmsAdapter.SmsViewHolder>() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    inner class SmsViewHolder(val binding: ItemSmsMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SmsViewHolder {
        val binding = ItemSmsMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SmsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SmsViewHolder, position: Int) {
        val item = items[position]
        holder.binding.textSender.text = item.sender
        holder.binding.textTimestamp.text = dateFormat.format(Date(item.timestamp))
        holder.binding.textBody.text = item.body
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<SmsMessageItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
