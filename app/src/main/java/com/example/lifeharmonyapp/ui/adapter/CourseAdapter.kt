// АДАПТЕР СПИСКА КУРСОВ: связывает данные курсов с XML-карточкой (item_course_card) для отображения в RecyclerView
package com.example.lifeharmonyapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeharmonyapp.data.model.Course
import com.example.lifeharmonyapp.databinding.ItemCourseCardBinding // Убедитесь, что имя соответствует вашей XML-разметке карточки

class CourseAdapter(
    private var courses: List<Course>,
    private val onCourseClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    inner class CourseViewHolder(val binding: ItemCourseCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courses[position]
        holder.binding.apply {
            tvCourseTitle.text = course.title

            root.setOnClickListener { onCourseClick(course) }
        }
    }

    override fun getItemCount(): Int = courses.size

    fun updateData(newCourses: List<Course>) {
        this.courses = newCourses
        notifyDataSetChanged()
    }
}