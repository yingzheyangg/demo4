package com.bytedance.monitoringsdk

import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicInteger

interface AnrListener {
    fun onAnrDetected(durationMs: Long, mainThreadStack: String)
}

class AnrWatchDog(
    private val timeoutMs: Long = 5000L,
    private val listener: AnrListener
) : Thread("AnrWatchDog") {

    @Volatile
    private var running = false
    private val tick = AtomicInteger(0)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val heartbeat = Runnable {
        tick.incrementAndGet()
    }

    override fun run() {
        running = true
        while (running) {
            val before = tick.get()
            // 向主线程投递心跳任务
            mainHandler.post(heartbeat)
            try {
                sleep(timeoutMs)
            } catch (_: InterruptedException) {

            }
            val after = tick.get()
            if (!running) break
            if (before == after) {
                val main = Looper.getMainLooper().thread
                val stack = main.stackTrace.joinToString(separator = "\n") { it.toString() }
                listener.onAnrDetected(timeoutMs, stack)
            }
        }
    }

    fun startWatch() {
        if (isAlive) return
        super.start()
    }

    fun stopWatch() {
        running = false
        interrupt()
    }
}

