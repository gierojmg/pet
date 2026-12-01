package com.example.pet

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(PetView(this))
    }
}

class PetView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var x = 300f
    private var y = 600f
    private var targetX = 300f
    private var targetY = 600f
    private var waitFrames = 0
    private var frame = 0
    private var hunger = 100f   // 100 = najedzony, 0 = głodny
    private var hearts = 0

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.rgb(225, 242, 255))
        frame++

        // ruch w stronę celu
        val dx = targetX - x
        val dy = targetY - y
        val dist = hypot(dx, dy)
        if (dist > 6f) {
            val speed = if (hunger > 30f) 5f else 2f
            x += dx / dist * speed
            y += dy / dist * speed
        } else if (waitFrames-- <= 0) {
            targetX = 120f + Random.nextFloat() * (width - 240f)
            targetY = 250f + Random.nextFloat() * (height - 500f)
            waitFrames = Random.nextInt(30, 120)
        }

        hunger = (hunger - 0.03f).coerceAtLeast(0f)
        if (hearts > 0) hearts--

        // ciało (podskakuje przy chodzeniu)
        val bounce = if (dist > 6f) sin(frame * 0.3f) * 8f else 0f
        val cy = y + bounce
        paint.style = Paint.Style.FILL
        paint.color = if (hunger > 30f) Color.rgb(255, 200, 80) else Color.rgb(200, 180, 120)
        c.drawCircle(x, cy, 90f, paint)

        // oczy
        paint.color = Color.BLACK
        c.drawCircle(x - 30f, cy - 20f, 11f, paint)
        c.drawCircle(x + 30f, cy - 20f, 11f, paint)

        // buzia: uśmiech albo smutek
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 7f
        val mouth = RectF(x - 35f, cy + 5f, x + 35f, cy + 55f)
        if (hunger > 30f) c.drawArc(mouth, 0f, 180f, false, paint)
        else c.drawArc(mouth, 180f, 180f, false, paint)

        // serduszko po nakarmieniu
        if (hearts > 0) {
            paint.style = Paint.Style.FILL
            paint.color = Color.RED
            paint.textSize = 70f
            c.drawText("♥", x - 25f, cy - 110f, paint)
        }

        // pasek sytości
        paint.style = Paint.Style.FILL
        paint.color = Color.LTGRAY
        c.drawRect(40f, 60f, width - 40f, 100f, paint)
        paint.color = if (hunger > 30f) Color.rgb(80, 200, 120) else Color.RED
        c.drawRect(40f, 60f, 40f + (width - 80f) * hunger / 100f, 100f, paint)

        paint.color = Color.DKGRAY
        paint.textSize = 40f
        c.drawText("Dotknij zwierzaka, żeby go nakarmić", 40f, height - 60f, paint)

        postInvalidateOnAnimation()
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN &&
            hypot(e.x - x, e.y - y) < 130f) {
            hunger = 100f
            hearts = 60
        }
        return true
    }
}
