package com.example.lifeharmonyapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.data.model.Lesson
import com.example.lifeharmonyapp.databinding.ItemLessonBinding

class LessonAdapter(
    private var lessons: List<Lesson>,
    private val onLessonClick: (Lesson) -> Unit,
    private val onToggleComplete: (Lesson) -> Unit
) : RecyclerView.Adapter<LessonAdapter.LessonViewHolder>() {

    inner class LessonViewHolder(val binding: ItemLessonBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LessonViewHolder {
        val binding = ItemLessonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LessonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LessonViewHolder, position: Int) {
        val lesson = lessons[position]
        val context = holder.itemView.context

        holder.binding.apply {
            tvLessonNumber.text = (position + 1).toString()
            tvLessonTitle.text = lesson.title
            tvLessonSubtitle.text = "Урок ${position + 1}"

            root.setOnClickListener { onLessonClick(lesson) }

            if (lesson.isLocked) {
                cvLessonRoot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.bg_lesson_card_locked))
                cvNumberBackground.setCardBackgroundColor(ContextCompat.getColor(context, R.color.bg_number_square_locked))
                tvLessonTitle.setTextColor(ContextCompat.getColor(context, R.color.text_lesson_title_locked))
                val sizeInDp = 20
                val density = context.resources.displayMetrics.density
                val sizeInPx = (sizeInDp * density).toInt()
                val params = ivCompletionStatus.layoutParams
                params.width = sizeInPx
                params.height = sizeInPx
                ivCompletionStatus.layoutParams = params
                ivCompletionStatus.setImageResource(R.drawable.ic_lock2)
                ivCompletionStatus.setOnClickListener(null)
            } else {
                cvLessonRoot.setCardBackgroundColor(ContextCompat.getColor(context, R.color.bg_lesson_card_unlocked))
                cvNumberBackground.setCardBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
                tvLessonTitle.setTextColor(ContextCompat.getColor(context, R.color.dark_brown))

                ivCompletionStatus.setImageResource(
                    if (lesson.isCompleted) R.drawable.ic_circle_checked else R.drawable.ic_circle_unchecked
                )

                ivCompletionStatus.setOnClickListener {
                    onToggleComplete(lesson)
                }
            }
        }
    }
    fun updateLessons(newLessons: List<Lesson>) {
        this.lessons = newLessons
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = lessons.size
}