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

    private val columns = mutableListOf<Column>()
    private val charSize = 28f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = charSize
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private var animator: ValueAnimator? = null
    private var columnCount = 0

    private data class Column(
        val x: Float,
        var y: Float,
        val speed: Float,
        val chars: List<Char>,
        val brightness: Float
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        initColumns(w, h)
        startAnimation()
    }

    private fun initColumns(w: Int, h: Int) {
        columns.clear()
        columnCount = (w / charSize).toInt()
        val maxChars = (h / charSize).toInt() + 5

        for (i in 0 until columnCount) {
            val trailLength = Random.nextInt(8, maxChars.coerceAtLeast(12))
            val chars = List(trailLength) { if (Random.nextBoolean()) '0' else '1' }
            columns.add(
                Column(
                    x = i * charSize,
                    y = -Random.nextFloat() * h * 1.5f,
                    speed = Random.nextFloat() * 3f + 2f,
                    chars = chars,
                    brightness = Random.nextFloat() * 0.5f + 0.5f
                )
            )
        }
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
        val h = height.toFloat()
        for (col in columns) {
            col.y += col.speed
            if (col.y - col.chars.size * charSize > h) {
                val newChars = List(col.chars.size) { if (Random.nextBoolean()) '0' else '1' }
                columns[columns.indexOf(col)] = col.copy(
                    y = -col.chars.size * charSize * Random.nextFloat(),
                    chars = newChars,
                    speed = Random.nextFloat() * 3f + 2f,
                    brightness = Random.nextFloat() * 0.5f + 0.5f
                )
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#0A0A0F"))

        for (col in columns) {
            val totalChars = col.chars.size
            for (i in col.chars.indices) {
                val cy = col.y + i * charSize
                if (cy < -charSize || cy > height + charSize) continue

                val progress = i.toFloat() / totalChars
                val alpha: Int
                val green: Int
                val red: Int
                val blue: Int

                if (i == totalChars - 1) {
                    // Leading character: bright white-green
                    alpha = (255 * col.brightness).toInt()
                    red = 200
                    green = 255
                    blue = 200
                } else if (i >= totalChars - 3) {
                    // Near-lead characters: bright green
                    alpha = (220 * col.brightness).toInt()
                    red = 0
                    green = 255
                    blue = 70
                } else {
                    // Trail: fade from green to dark
                    val fade = (1f - progress) * col.brightness
                    alpha = (fade * 180).toInt().coerceIn(0, 255)
                    red = 0
                    green = (200 * fade).toInt().coerceIn(0, 255)
                    blue = (80 * fade * 0.3f).toInt().coerceIn(0, 255)
                }

                paint.color = Color.argb(alpha.coerceIn(0, 255), red, green, blue)
                canvas.drawText(col.chars[i].toString(), col.x, cy, paint)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}
