package com.example.lifeharmonyapp.com.example.lifeharmonyapp.ui.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.databinding.ItemMeditationBinding

class MeditationAdapter(
    private val onMeditationClick: (Meditation) -> Unit
) : ListAdapter<Meditation, MeditationAdapter.MeditationViewHolder>(MeditationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeditationViewHolder {
        val binding = ItemMeditationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MeditationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MeditationViewHolder, position: Int) = holder.bind(getItem(position))

    inner class MeditationViewHolder(private val binding: ItemMeditationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Meditation) {
            binding.tvName.text = item.title
            binding.tvDuration.text = "${item.durationMinutes} минут"
            binding.ivMeditation.setImageResource(item.imageResId)
            binding.root.setOnClickListener { onMeditationClick(item) }
        }
    }

    class MeditationDiffCallback : DiffUtil.ItemCallback<Meditation>() {
        override fun areItemsTheSame(o: Meditation, n: Meditation) = o.id == n.id
        override fun areContentsTheSame(o: Meditation, n: Meditation) = o == n
    }
}