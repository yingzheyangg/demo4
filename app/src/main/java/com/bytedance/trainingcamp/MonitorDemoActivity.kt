package com.bytedance.trainingcamp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bytedance.monitoringsdk.AnrListener
import com.bytedance.monitoringsdk.FpsListener
import com.bytedance.monitoringsdk.PerfMonitor
import com.bytedance.monitoringsdk.PerfMonitorConfig

class MonitorDemoActivity : AppCompatActivity() {

    private lateinit var tvFps: TextView
    private lateinit var btnBlockMain: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_monitor_demo)

        tvFps = findViewById(R.id.tv_fps)
        btnBlockMain = findViewById(R.id.btn_block_main)

        btnBlockMain.setOnClickListener {
            // 模拟主线程阻塞，触发 ANR 监控
            val start = System.currentTimeMillis()
            val blockMs = 6000L
            while (System.currentTimeMillis() - start < blockMs) {
                // 忙等待阻塞主线程
            }
        }

        PerfMonitor.start(
            config = PerfMonitorConfig(
                enableFps = true,
                enableAnr = true,
                anrTimeoutMs = 5000L
            ),
            fpsListener = object : FpsListener {
                override fun onFpsUpdated(
                    fps: Float,
                    droppedFrameRate: Float,
                    droppedFrames: Float,
                    expectedFrames: Float
                ) {
                    // 这里可以只用 fps，也可以同时展示丢帧信息
                    runOnUiThread {
                        tvFps.text = String.format(
                            "FPS: %.1f | 丢帧率: %.1f%% | 丢帧: %.1f/%.1f",
                            fps,
                            droppedFrameRate * 100f, // 转成百分比
                            droppedFrames,
                            expectedFrames
                        )
                    }
                }
            },
            anrListener = object : AnrListener {
                override fun onAnrDetected(durationMs: Long, mainThreadStack: String) {
                    Log.e("AnrWatchDog", "ANR detected, block >= ${durationMs}ms\n$mainThreadStack")

                    runOnUiThread {
                        Toast.makeText(
                            this@MonitorDemoActivity,
                            "ANR 触发，主线程阻塞约 ${durationMs}ms",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        PerfMonitor.stop()
    }
}
