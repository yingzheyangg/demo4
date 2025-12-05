package com.bytedance.monitoringsdk

data class PerfMonitorConfig(
    val enableFps: Boolean = true, // 是否启用 FPS 监控
    val fpsWindowMs: Long = 1000L, // 统计 FPS 的时间窗口长度
    val enableAnr: Boolean = true, // 是否启用 ANR 监控
    val anrTimeoutMs: Long = 2000L // ANR 判断的时间阈值
)

object PerfMonitor {
    private var fpsMonitor: FpsMonitor? = null
    private var anrWatchDog: AnrWatchDog? = null

    fun start(
        config: PerfMonitorConfig = PerfMonitorConfig(),
        fpsListener: FpsListener? = null,
        anrListener: AnrListener? = null
    ) {
        if (config.enableFps && fpsListener != null) {
            fpsMonitor = FpsMonitor(fpsListener, config.fpsWindowMs).also { it.start() }
        }

        if (config.enableAnr && anrListener != null) {
            anrWatchDog = AnrWatchDog(config.anrTimeoutMs, anrListener).also { it.startWatch() }
        }
    }

    fun stop() {
        fpsMonitor?.stop()
        fpsMonitor = null
        anrWatchDog?.stopWatch()
        anrWatchDog = null
    }
}

