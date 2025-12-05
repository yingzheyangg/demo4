# Monitoring SDK

轻量级 Android 性能监控 SDK，提供两项能力：

- 流畅性监控：基于 `Choreographer.FrameCallback` 统计帧率（FPS）
- ANR 监控：基于 watch dog 方案检测主线程长时间阻塞并上报主线程堆栈

## 模块结构

- `monitoringsdk/src/main/java/com/bytedance/monitoringsdk/FpsMonitor.kt`：FPS 监控实现
- `monitoringsdk/src/main/java/com/bytedance/monitoringsdk/AnrWatchDog.kt`：ANR 监控实现
- `monitoringsdk/src/main/java/com/bytedance/monitoringsdk/PerfMonitor.kt`：SDK 统一入口与生命周期管理

## 原理与流程

### 流畅性监控（FPS）

- 在主线程获取 `Choreographer` 实例并注册 `FrameCallback`
- 每次帧到达时累加帧数，在配置的时间窗口（默认 1s）计算 `fps = frameCount * 1000 / elapsedMs`
- 通过 `FpsListener.onFpsUpdated(fps)` 将结果回调给业务

关键方法与类：

- `Choreographer.getInstance()`，`Choreographer.postFrameCallback(callback)`，`Choreographer.removeFrameCallback(callback)`
- `SystemClock.elapsedRealtime()`：计算时间窗口
- 参考实现：`monitoringsdk/src/main/java/com/bytedance/monitoringsdk/FpsMonitor.kt:23-37`

### ANR 监控（watch dog）

- 独立线程周期性向主线程 `Handler(Looper.getMainLooper())` 投递心跳（`tick.incrementAndGet()`）
- 看门狗线程 `sleep(timeout)` 后检查心跳是否变化，若未变化则判定主线程在该周期内未处理消息（疑似阻塞）
- 收集主线程堆栈并通过 `AnrListener.onAnrDetected(durationMs, mainThreadStack)` 回调

关键方法与类：

- `Handler(Looper.getMainLooper())`，`Looper.getMainLooper()`
- `AtomicInteger.incrementAndGet()`，`Thread.sleep(timeoutMs)`
- 主线程堆栈：`Looper.getMainLooper().thread.stackTrace`
- 参考实现：`monitoringsdk/src/main/java/com/bytedance/monitoringsdk/AnrWatchDog.kt:20-40`

## 使用方式

### 依赖与初始化

在宿主工程中添加依赖：

```
implementation(project(":monitoringsdk"))
```

在需要的位置启动监控（例如 Activity 或 Application）：

```
PerfMonitor.start(
    config = PerfMonitorConfig(
        enableFps = true,
        fpsWindowMs = 1000,
        enableAnr = true,
        anrTimeoutMs = 5000
    ),
    fpsListener = object : FpsListener {
        override fun onFpsUpdated(fps: Float) { /* 更新UI或上报 */ }
    },
    anrListener = object : AnrListener {
        override fun onAnrDetected(durationMs: Long, mainThreadStack: String) { /* 告警或上报 */ }
    }
)
```

在不再需要时停止：

```
PerfMonitor.stop()
```

### 演示与测试

- 演示页面：`app/src/main/java/com/bytedance/trainingcamp/MonitorDemoActivity.kt`
- 功能：实时显示 FPS；按钮可阻塞主线程 6s 以触发 ANR 检测

## 配置项

- `PerfMonitorConfig`
  - `enableFps`：是否开启 FPS 监控（默认 true）
  - `fpsWindowMs`：FPS 统计窗口毫秒数（默认 1000）
  - `enableAnr`：是否开启 ANR 监控（默认 true）
  - `anrTimeoutMs`：ANR 超时时长毫秒数（默认 5000）

## 生命周期与线程约束

- `Choreographer` 仅应在主线程获取与使用；SDK内部在主线程完成注册/移除
- `PerfMonitor.start()` 与 `PerfMonitor.stop()` 可在任意线程调用，内部处理线程切换
- ANR 监控线程独立运行，停止时会安全中断

## 注意事项

- 构建环境：Android Gradle Plugin 8.x 需使用 JDK 11+（推荐 JDK 17）
- 最低支持：`minSdk 24`
- FPS 监控会按帧回调，避免在回调中做重任务
- ANR 判断基于心跳未变化的启发式，可能存在误报/漏报，应结合实际场景与更完善的信号（如 `ProcessErrorStateInfo`）

## 扩展点

- 增加卡顿统计（如帧耗时分布、丢帧检测）
- 与埋点/日志系统集成，实现统一上报
- 提供后台采样与前台阈值告警策略

