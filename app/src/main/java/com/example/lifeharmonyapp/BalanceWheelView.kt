// КАСТОМНАЯ ВЬЮХА КОЛЕСА БАЛАНСА: вручную рисует сектора на Canvas, меняет их размер от оценки и определяет клики по сферам через тригонометрию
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
        Sector("Здоровье", listOf("Что в вашем образе жизни вредит здоровью?", "Когда вы последний раз проходили чек-ап?"), "Здоровье — это состояние полного физического, душевного и социального благополучия.", 5, -90f, R.drawable.ic_heart, iconWidthDp = 28, iconHeightDp = 28),
        Sector("Карьера", listOf("Довольны ли вы текущим доходом?", "Видите ли вы перспективы роста?"), "Профессиональное развитие и самореализация в выбранной деятельности.", 5, -30f, R.drawable.ic_money,iconWidthDp = 28, iconHeightDp = 28),
        Sector("Окружение", listOf("Поддерживают ли вас близкие?", "Есть ли в окружении токсичные люди?"), "Качество общения с друзьями, коллегами и близким кругом людей.", 5, 30f, R.drawable.ic_fitnes,iconWidthDp = 28, iconHeightDp = 28),
        Sector("Отношения", listOf("Чувствуете ли вы любовь?", "Доверяете ли вы партнеру?"), "Личная жизнь, взаимопонимание и эмоциональная близость с партнером.", 5, 90f, R.drawable.ic_heart,iconWidthDp = 28, iconHeightDp = 28),
        Sector("Деньги", listOf("Хватает ли вам на базовые нужды?", "Есть ли у вас финансовая подушка?"), "Уровень материального достатка и умение управлять финансами.", 5, 150f, R.drawable.ic_money,iconWidthDp = 28, iconHeightDp = 28),
        Sector("Саморазвитие", listOf("Узнаете ли вы что-то новое?", "Развиваете ли новые навыки?"), "Постоянная работа над собой, обучение и расширение кругозора.", 5, 210f, R.drawable.ic_education_thin,iconWidthDp = 28, iconHeightDp = 28)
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
        color = Color.WHITE
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = Math.min(centerX, centerY) * 1f

        // Фиксированный радиус центра: 35dp (размер круга будет 70dp)
        val density = context.resources.displayMetrics.density
        val fixedCenterRadius = 35f * density

        val sweepAngle = 360f / sectors.size

        // ЭТАП 1: Рисуем неактивные сектора
        sectors.forEachIndexed { index, sector ->
            if (index != currentActiveIndex) {
                drawSectorPath(canvas, centerX, centerY, maxRadius, sector, sweepAngle, false, fixedCenterRadius)
            }
        }

        // ЭТАП 2: Рисуем активный сектор поверх
        if (currentActiveIndex in sectors.indices) {
            drawSectorPath(canvas, centerX, centerY, maxRadius, sectors[currentActiveIndex], sweepAngle, true, fixedCenterRadius)
        }

        // ЭТАП 3: Иконки и центр
        sectors.forEachIndexed { index, sector ->
            // Убираем лишний расчет радиуса здесь, так как функция сделает его сама внутри
            drawStaticIconInSector(
                canvas,
                centerX,
                centerY,
                sector,
                sweepAngle,
                fixedCenterRadius,
                maxRadius
            )
        }

        drawDynamicCenter(canvas, centerX, centerY, fixedCenterRadius)
    }

    // Вынесенная функция для отрисовки геометрии сектора
    private fun drawSectorPath(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        maxR: Float,
        sector: Sector,
        sweep: Float,
        isActive: Boolean,
        centerCircleRadius: Float
    ) {
        val startRadius = centerCircleRadius

        // 1. Устанавливаем базовый коэффициент для "1" на уровне 0.24 (24% длины)
        val factorForOne = 0.24f

        // 2. Рассчитываем коэффициент:
        // Если 1 -> 0.24
        // Если больше 1 -> плавно растем от 0.24 до 1.0
        val scoreRatio = if (sector.score <= 1) {
            factorForOne
        } else {
            // Формула: стартовая точка (0.24) + прогрессия для оставшихся 9 делений
            factorForOne + (1f - factorForOne) * ((sector.score - 1) / 9f)
        }

        val outerRadius = startRadius + (maxR - startRadius) * scoreRatio

        val path = Path()
        val outerRect = RectF(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius)
        val innerRect = RectF(cx - startRadius, cy - startRadius, cx + startRadius, cy + startRadius)

        // Построение контура (убирает эффект "звездочки")
        path.arcTo(outerRect, sector.startAngle, sweep)
        path.arcTo(innerRect, sector.startAngle + sweep, -sweep)
        path.close()

        canvas.drawPath(path, fillPaint)
        val paintToUse = if (isActive) activeLinePaint else linePaint
        canvas.drawPath(path, paintToUse)
    }

    private fun drawStaticIconInSector(
        canvas: Canvas, cx: Float, cy: Float,
        sector: Sector, sweep: Float,
        fixedCenterRadius: Float, maxRadius: Float
    ) {
        // Статичный радиус: ровно 70% пути от центра к краю
        val staticPlacementRadius = fixedCenterRadius + (maxRadius - fixedCenterRadius) * 0.35f

        val angle = sector.startAngle + sweep / 2
        val x = cx + staticPlacementRadius * Math.cos(Math.toRadians(angle.toDouble())).toFloat()
        val y = cy + staticPlacementRadius * Math.sin(Math.toRadians(angle.toDouble())).toFloat()

        val drawable = ContextCompat.getDrawable(context, sector.iconResId)
        val density = context.resources.displayMetrics.density

        // Берем ИНДИВИДУАЛЬНЫЕ размеры из сектора
        val iconW = (sector.iconWidthDp * density).toInt()
        val iconH = (sector.iconHeightDp * density).toInt()

        drawable?.let {
            it.setBounds(x.toInt() - iconW / 2, y.toInt() - iconH / 2, x.toInt() + iconW / 2, y.toInt() + iconH / 2)
            it.setTint(Color.parseColor("#AC7F5E"))
            it.draw(canvas)
        }
    }

    private fun drawDynamicCenter(canvas: Canvas, cx: Float, cy: Float, centerRadius: Float) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, cy, centerRadius, bgPaint)
        canvas.drawCircle(cx, cy, centerRadius, linePaint)

        // Берем иконку текущего активного сектора
        val activeSector = sectors[currentActiveIndex]
        val activeIcon = ContextCompat.getDrawable(context, activeSector.iconResId)
        val density = context.resources.displayMetrics.density

        activeIcon?.let {
            // Используем те же параметры размера, что и для иконок в секторах
            val iconW = (activeSector.iconWidthDp * density).toInt()
            val iconH = (activeSector.iconHeightDp * density).toInt()

            // Центрируем иконку точно по середине круга
            it.setBounds(
                (cx - iconW / 2).toInt(),
                (cy - iconH / 2).toInt(),
                (cx + iconW / 2).toInt(),
                (cy + iconH / 2).toInt()
            )

            it.setTint(Color.parseColor("#AC7F5E"))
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