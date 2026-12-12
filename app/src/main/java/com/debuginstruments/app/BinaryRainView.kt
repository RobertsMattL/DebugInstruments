package com.debuginstruments.app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.random.Random

class BinaryRainView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 28f
        typeface = android.graphics.Typeface.MONOSPACE
    }

    private val columns = mutableListOf<Column>()
    private var columnCount = 0
    private val columnWidth = 32f
    private var animator: ValueAnimator? = null

    private class Column(
        val x: Float,
        var y: Float,
        val speed: Float,
        val chars: List<Char>,
        val brightness: Float
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        columnCount = (w / columnWidth).toInt()
        initColumns(h)
        startAnimation()
    }

    private fun initColumns(viewHeight: Int) {
        columns.clear()
        for (i in 0 until columnCount) {
            columns.add(createColumn(i, viewHeight, randomizeStart = true))
        }
    }

    private fun createColumn(index: Int, viewHeight: Int, randomizeStart: Boolean): Column {
        val length = Random.nextInt(8, 24)
        val chars = List(length) { if (Random.nextBoolean()) '0' else '1' }
        val startY = if (randomizeStart) {
            Random.nextFloat() * (viewHeight + length * 34f) - length * 34f
        } else {
            -length * 34f
        }
        return Column(
            x = index * columnWidth + columnWidth / 2f,
            y = startY,
            speed = Random.nextFloat() * 3f + 2f,
            chars = chars,
            brightness = Random.nextFloat() * 0.5f + 0.5f
        )
    }

    private fun startAnimation() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 16L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                updateColumns()
                invalidate()
            }
            start()
        }
    }

    private fun updateColumns() {
        val h = height
        for (i in columns.indices) {
            val col = columns[i]
            columns[i] = Column(col.x, col.y + col.speed, col.speed, col.chars, col.brightness)
            if (columns[i].y - columns[i].chars.size * 34f > h) {
                columns[i] = createColumn(i, h, randomizeStart = false)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)

        for (col in columns) {
            val charCount = col.chars.size
            for (j in col.chars.indices) {
                val charY = col.y - (charCount - 1 - j) * 34f
                if (charY < -34f || charY > height + 34f) continue

                val fade = j.toFloat() / charCount
                val alpha = (fade * col.brightness * 255).toInt().coerceIn(0, 255)

                if (j == charCount - 1) {
                    paint.color = Color.argb((col.brightness * 255).toInt().coerceIn(0, 255), 255, 255, 255)
                } else {
                    paint.color = Color.argb(alpha, 0, 255, 70)
                }

                canvas.drawText(col.chars[j].toString(), col.x, charY, paint)
            }
        }
    }

    fun stopAnimation() {
        animator?.cancel()
        animator = null
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}
