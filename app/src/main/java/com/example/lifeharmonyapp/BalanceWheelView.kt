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
        strokeWidth = 8f
        color = Color.parseColor("#AC7F5E")
    }

    private val activeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        color = Color.parseColor("#67370C")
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

        // Фиксированный радиус центра: 35dp (итого размер 70dp)
        val fixedCenterRadius = 35.dpToPx(context)

        val sweepAngle = 360f / sectors.size

        sectors.forEachIndexed { index, sector ->
            if (index != currentActiveIndex) {
                // Передаем фиксированный радиус в функцию отрисовки сектора
                drawSectorPath(canvas, centerX, centerY, maxRadius, sector, sweepAngle, false, fixedCenterRadius)
            }
        }

        if (currentActiveIndex in sectors.indices) {
            drawSectorPath(canvas, centerX, centerY, maxRadius, sectors[currentActiveIndex], sweepAngle, true, fixedCenterRadius)
        }

        sectors.forEachIndexed { index, sector ->
            drawStaticIconInSector(canvas, centerX, centerY, maxRadius * 0.4f, sector, sweepAngle)
        }

        // Рисуем центр с новым радиусом
        drawDynamicCenter(canvas, centerX, centerY, fixedCenterRadius)
    }

    // Вынесенная функция для отрисовки геометрии сектора
    private fun drawSectorPath(
        canvas: Canvas, cx: Float, cy: Float, maxR: Float,
        sector: Sector, sweep: Float, isActive: Boolean,
        centerCircleRadius: Float
    ) {
        val startRadius = centerCircleRadius // Сектор начинается ровно от края круга

        // Вычисляем внешний радиус сектора на основе баллов
        val scoreRatio = (sector.score / 10f).coerceAtLeast(0.1f)
        val outerRadius = startRadius + (maxR - startRadius) * scoreRatio

        val path = Path()

        // 1. Создаем прямоугольники для внешней и внутренней дуг
        val outerRect = RectF(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius)
        val innerRect = RectF(cx - startRadius, cy - startRadius, cx + startRadius, cy + startRadius)

        // 2. Строим контур сектора:
        // Рисуем внешнюю дугу
        path.arcTo(outerRect, sector.startAngle, sweep)
        // Соединяем с внутренней дугой (она автоматически создаст боковую линию)
        path.arcTo(innerRect, sector.startAngle + sweep, -sweep)
        path.close() // Замыкаем путь, рисуя вторую боковую линию к началу

        // 3. Отрисовка
        canvas.drawPath(path, fillPaint)

        val paintToUse = if (isActive) activeLinePaint else linePaint
        canvas.drawPath(path, paintToUse)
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
    private fun Int.dpToPx(context: android.content.Context): Float =
        (this * context.resources.displayMetrics.density)
    fun updateState(index: Int, score: Int) {
        if (index in sectors.indices) {
            sectors[index].score = score
            currentActiveIndex = index
            invalidate()
        }
    }
}