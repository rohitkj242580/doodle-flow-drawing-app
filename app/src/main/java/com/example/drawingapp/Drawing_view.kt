package com.example.drawingapp

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View

class Drawing_view(context: Context, attrs: AttributeSet) : View(context, attrs) {

    // Brush paint
    private lateinit var drawPaint: Paint
    private lateinit var canvasPaint: Paint

    // Canvas
    private lateinit var canvas: Canvas
    private lateinit var canvasBitmap: Bitmap

    // Paths
    private var paths = mutableListOf<FingerPath>()
    private lateinit var drawpath: FingerPath

    // Brush settings
    private var color = Color.BLACK
    private var brushSize: Float = 20f

    init {
        setUpDrawing()
    }

    private fun setUpDrawing() {
        drawPaint = Paint().apply {
            color = color
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        canvasPaint = Paint(Paint.DITHER_FLAG)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        canvas = Canvas(canvasBitmap)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchX = event?.x ?: return false
        val touchY = event?.y ?: return false

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // New path starts immediately and goes into paths list
                drawpath = FingerPath(color, brushSize)
                drawpath.moveTo(touchX, touchY)
                paths.add(drawpath)
            }

            MotionEvent.ACTION_MOVE -> {
                drawpath.lineTo(touchX, touchY)
            }

            MotionEvent.ACTION_UP -> {
                // Do nothing special, path is already saved
            }
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawBitmap(canvasBitmap, 0f, 0f, canvasPaint)

        for (path in paths) {
            drawPaint.color = path.color
            drawPaint.strokeWidth = path.brushThickness
            canvas.drawPath(path, drawPaint)
        }
    }

    fun changeBrushSize(newSize: Float) {
        brushSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            newSize,
            resources.displayMetrics
        )
        drawPaint.strokeWidth = brushSize
    }

    fun setcolor(newColor: Any) {

        if (newColor is String) {
            color = Color.parseColor(newColor)
        } else if (newColor is Int) {
            color = newColor
        }
    }

    fun undoPath() {
        if (paths.isNotEmpty()) {
            paths.removeAt(paths.size - 1)
            invalidate()
        }
    }



    internal inner class FingerPath(var color: Int, var brushThickness: Float) : Path()
}
