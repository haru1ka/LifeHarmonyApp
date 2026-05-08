package com.example.lifeharmonyapp
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class BalanceWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    // Теперь 6 сфер, у каждой начальный score = 5
    // Угол для каждой сферы: 360 / 6 = 60 градусов
    var sectors = mutableListOf<Sector>(
        Sector("Здоровье", listOf("Вопрос 1", "Вопрос 2"), 5, 0f),
        Sector("Карьера", listOf("Вопрос 1", "Вопрос 2"), 5, 60f),
        Sector("Окружение", listOf("Вопрос 1", "Вопрос 2"), 5, 120f),
        Sector("Отношения", listOf("Вопрос 1", "Вопрос 2"), 5, 180f),
        Sector("Деньги", listOf("Вопрос 1", "Вопрос 2"), 5, 240f),
        Sector("Саморазвитие", listOf("Вопрос 1", "Вопрос 2"), 5, 300f)
    )

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#A3846B")
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#F5EDE3")
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = Math.min(centerX, centerY) * 0.85f

        sectors.forEach { sector ->
            // Радиус зависит от оценки (от 1 до 10)
            val currentRadius = maxRadius * (sector.score / 10f).coerceAtLeast(0.1f)

            val rect = RectF(
                centerX - currentRadius,
                centerY - currentRadius,
                centerX + currentRadius,
                centerY + currentRadius
            )

            // Рисуем дугу в 60 градусов
            canvas.drawArc(rect, sector.startAngle, 60f, true, fillPaint)
            canvas.drawArc(rect, sector.startAngle, 60f, true, linePaint)
        }

        // Центральный декоративный круг
        canvas.drawCircle(centerX, centerY, maxRadius * 0.15f, fillPaint)
        canvas.drawCircle(centerX, centerY, maxRadius * 0.15f, linePaint)
    }

    fun updateScore(index: Int, score: Int) {
        if (index in sectors.indices) {
            sectors[index].score = score
            invalidate() // Перерисовка при изменении ползунка
        }
    }
}