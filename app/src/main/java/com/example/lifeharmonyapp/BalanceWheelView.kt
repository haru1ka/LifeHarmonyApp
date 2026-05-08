package com.example.lifeharmonyapp
import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class BalanceWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var sectors = mutableListOf<Sector>(
        Sector("Здоровье", listOf("..."), 5, -90f, R.drawable.ic_heart),
        Sector("Карьера", listOf("..."), 5, -30f, R.drawable.ic_money),
        Sector("Окружение", listOf("..."), 5, 30f, R.drawable.ic_fitnes),
        Sector("Отношения", listOf("..."), 5, 90f, R.drawable.ic_heart),
        Sector("Деньги", listOf("..."), 5, 150f, R.drawable.ic_money),
        Sector("Саморазвитие", listOf("..."), 5, 210f, R.drawable.ic_education_thin)
    )

    var currentActiveIndex = 0

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#A3846B")
    }

    private val activeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
        color = Color.parseColor("#A3846B")
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FDF9F4")
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = Math.min(centerX, centerY) * 0.9f

        sectors.forEachIndexed { index, sector ->
            // Радиус сектора меняется от ползунка
            val currentRadius = maxRadius * (sector.score / 10f).coerceAtLeast(0.1f)
            val rect = RectF(centerX - currentRadius, centerY - currentRadius,
                centerX + currentRadius, centerY + currentRadius)

            val sweepAngle = 60f
            canvas.drawArc(rect, sector.startAngle, sweepAngle, true, fillPaint)

            val paintToUse = if (index == currentActiveIndex) activeLinePaint else linePaint
            canvas.drawArc(rect, sector.startAngle, sweepAngle, true, paintToUse)

            // Иконки секторов: рисуем на ФИКСИРОВАННОМ расстоянии (maxRadius * 0.75),
            // не используя переменную currentRadius
            drawStaticIconInSector(canvas, centerX, centerY, maxRadius * 0.75f, sector, sweepAngle)
        }

        // Центр: иконка меняется в зависимости от currentActiveIndex
        drawDynamicCenter(canvas, centerX, centerY, maxRadius * 0.22f)
    }

    private fun drawStaticIconInSector(canvas: Canvas, cx: Float, cy: Float, fixedPosRadius: Float, sector: Sector, sweepAngle: Float) {
        val icon = ContextCompat.getDrawable(context, sector.iconResId) ?: return
        val iconSize = (width * 0.07f).toInt()
        val middleAngleRad = Math.toRadians((sector.startAngle + sweepAngle / 2f).toDouble())

        // Позиция ВСЕГДА в одном месте
        val iconCx = (cx + fixedPosRadius * Math.cos(middleAngleRad)).toFloat()
        val iconCy = (cy + fixedPosRadius * Math.sin(middleAngleRad)).toFloat()

        icon.setBounds(0, 0, iconSize, iconSize)
        canvas.save()
        canvas.translate(iconCx - iconSize / 2f, iconCy - iconSize / 2f)
        icon.setTint(Color.parseColor("#A3846B"))
        icon.draw(canvas)
        canvas.restore()
    }

    private fun drawDynamicCenter(canvas: Canvas, cx: Float, cy: Float, centerRadius: Float) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, cy, centerRadius, bgPaint)
        canvas.drawCircle(cx, cy, centerRadius, linePaint)

        // Берем иконку ТЕКУЩЕЙ выбранной сферы
        val activeIcon = ContextCompat.getDrawable(context, sectors[currentActiveIndex].iconResId)
        activeIcon?.let {
            val size = (centerRadius * 1.2f).toInt()
            it.setBounds((cx - size/2).toInt(), (cy - size/2).toInt(), (cx + size/2).toInt(), (cy + size/2).toInt())
            it.setTint(Color.parseColor("#A3846B"))
            it.draw(canvas)
        }
    }

    fun updateState(index: Int, score: Int) {
        currentActiveIndex = index
        if (index in sectors.indices) {
            sectors[index].score = score
            invalidate()
        }
    }
}