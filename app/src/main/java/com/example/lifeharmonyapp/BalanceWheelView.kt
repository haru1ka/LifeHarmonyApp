package com.example.lifeharmonyapp

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat

class BalanceWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    // Слушатель для уведомления фрагмента о выборе нового сектора
    var onSectorClickListener: ((Int) -> Unit)? = null

    var sectors = mutableListOf<Sector>(
        Sector("Здоровье", listOf("Что в вашем образе жизни вредит здоровью?", "Когда вы последний раз проходили чек-ап?"), "Здоровье — это состояние полного физического, душевного и социального благополучия.", 5, -90f, R.drawable.ic_heart),
        Sector("Карьера", listOf("Довольны ли вы текущим доходом?", "Видите ли вы перспективы роста?"), "Профессиональное развитие и самореализация в выбранной деятельности.", 5, -30f, R.drawable.ic_money),
        Sector("Окружение", listOf("Поддерживают ли вас близкие?", "Есть ли в окружении токсичные люди?"), "Качество общения с друзьями, коллегами и близким кругом людей.", 5, 30f, R.drawable.ic_fitnes),
        Sector("Отношения", listOf("Чувствуете ли вы любовь?", "Доверяете ли вы партнеру?"), "Личная жизнь, взаимопонимание и эмоциональная близость с партнером.", 5, 90f, R.drawable.ic_heart),
        Sector("Деньги", listOf("Хватает ли вам на базовые нужды?", "Есть ли у вас финансовая подушка?"), "Уровень материального достатка и умение управлять финансами.", 5, 150f, R.drawable.ic_money),
        Sector("Саморазвитие", listOf("Узнаете ли вы что-то новое?", "Развиваете ли новые навыки?"), "Постоянная работа над собой, обучение и расширение кругозора.", 5, 210f, R.drawable.ic_education_thin)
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
        val maxRadius = Math.min(centerX, centerY) * 1f

        sectors.forEachIndexed { index, sector ->
            val currentRadius = maxRadius * (sector.score / 10f).coerceAtLeast(0.1f)
            val rect = RectF(centerX - currentRadius, centerY - currentRadius,
                centerX + currentRadius, centerY + currentRadius)

            val sweepAngle = 60f
            canvas.drawArc(rect, sector.startAngle, sweepAngle, true, fillPaint)

            val paintToUse = if (index == currentActiveIndex) activeLinePaint else linePaint
            canvas.drawArc(rect, sector.startAngle, sweepAngle, true, paintToUse)

            // Иконки секторов на фиксированном расстоянии
            drawStaticIconInSector(canvas, centerX, centerY, maxRadius * 0.75f, sector, sweepAngle)
        }

        // Центр с динамической иконкой
        drawDynamicCenter(canvas, centerX, centerY, maxRadius * 0.22f)
    }

    private fun drawStaticIconInSector(canvas: Canvas, cx: Float, cy: Float, fixedPosRadius: Float, sector: Sector, sweepAngle: Float) {
        val icon = ContextCompat.getDrawable(context, sector.iconResId) ?: return
        val iconSize = (width * 0.07f).toInt()
        val middleAngleRad = Math.toRadians((sector.startAngle + sweepAngle / 2f).toDouble())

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

        val activeIcon = ContextCompat.getDrawable(context, sectors[currentActiveIndex].iconResId)
        activeIcon?.let {
            val size = (centerRadius * 1.2f).toInt()
            it.setBounds((cx - size/2).toInt(), (cy - size/2).toInt(), (cx + size/2).toInt(), (cy + size/2).toInt())
            it.setTint(Color.parseColor("#A3846B"))
            it.draw(canvas)
        }
    }

    // Обработка нажатий на колесо
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val dx = event.x - width / 2f
            val dy = event.y - height / 2f

            // Вычисляем угол нажатия
            var angle = Math.toDegrees(Math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
            if (angle < 0) angle += 360f

            // Проверяем, в какой сектор попали
            sectors.forEachIndexed { index, sector ->
                val start = (sector.startAngle + 360) % 360
                val sweep = 60f
                val end = (start + sweep) % 360

                val isHit = if (start < end) {
                    angle in start..end
                } else {
                    angle >= start || angle <= end
                }

                if (isHit) {
                    currentActiveIndex = index
                    onSectorClickListener?.invoke(index)
                    invalidate()
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    fun updateState(index: Int, score: Int) {
        if (index in sectors.indices) {
            sectors[index].score = score
            currentActiveIndex = index
            invalidate()
        }
    }
}