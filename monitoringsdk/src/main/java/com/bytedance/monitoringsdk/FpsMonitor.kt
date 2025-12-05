package com.bytedance.monitoringsdk

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Choreographer

interface FpsListener {
    fun onFpsUpdated(
        fps: Float,
        droppedFrameRate: Float, // 丢帧率 0~1
        droppedFrames: Float,    // 丢帧数
        expectedFrames: Float   // 理论帧数
    )
}

class FpsMonitor(
    private val listener: FpsListener,
    private val windowMillis: Long = 1000L,
    private val refreshRateHz: Float = 60f
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var running = false
    private var frameCount = 0
    private var windowStart = 0L
    private var choreographer: Choreographer? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val now = SystemClock.elapsedRealtime()
            if (windowStart == 0L) windowStart = now
            frameCount++
            val elapsed = now - windowStart

            if (elapsed >= windowMillis) {
                // 1.  FPS 计算
                val fps = (frameCount * 1000f) / elapsed
                // 2. 计算理论帧数
                val expectedFrames = (elapsed / 1000f) * refreshRateHz
                // 3. 计算丢帧数（注意不能为负）
                val droppedFrames = (expectedFrames - frameCount).coerceAtLeast(0f)
                // 4. 计算丢帧率
                val droppedFrameRate = if (expectedFrames > 0f) {
                    droppedFrames / expectedFrames
                } else {
                    0f
                }

                listener.onFpsUpdated(
                    fps = fps,
                    droppedFrameRate = droppedFrameRate,
                    droppedFrames = droppedFrames,
                    expectedFrames = expectedFrames
                )

                frameCount = 0
                windowStart = now
            }

            choreographer?.postFrameCallback(this)
        }
    }

    fun start() {
        if (running) return
        running = true
        frameCount = 0
        windowStart = 0L
        if (Looper.myLooper() == Looper.getMainLooper()) {
            choreographer = Choreographer.getInstance()
            choreographer?.postFrameCallback(frameCallback)
        } else {
            mainHandler.post {
                choreographer = Choreographer.getInstance()
                choreographer?.postFrameCallback(frameCallback)
            }
        }
    }

    fun stop() {
        if (!running) return
        running = false
        mainHandler.post { choreographer?.removeFrameCallback(frameCallback) }
    }
}

