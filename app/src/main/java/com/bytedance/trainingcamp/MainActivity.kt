package com.bytedance.trainingcamp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 示例项数据类
 */
data class DemoItem(
    val title: String,
    val description: String,
    val isError: Boolean = false,
    val action: () -> Unit
)

/**
 */
class MainActivity : AppCompatActivity() {

    private lateinit var demoRecyclerView: RecyclerView
    private lateinit var adapter: DemoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playground)

        initViews()
        setupRecyclerView()
    }

    private fun initViews() {
        demoRecyclerView = findViewById(R.id.demo_recycler_view)
    }

    private fun setupRecyclerView() {
        // 定义示例列表
        val demoItems = listOf(
            DemoItem(
                title = "南亚国家数据",
                description = "探索南亚6个国家的经济数据和 GDP 增长趋势",
                action = {
                    val intent = Intent(this, CountryActivity::class.java)
                    startActivity(intent)
                }
            )
            ,
            DemoItem(
                title = "性能监控 SDK 演示",
                description = "实时查看 FPS，并可模拟 ANR 触发",
                action = {
                    val intent = Intent(this, MonitorDemoActivity::class.java)
                    startActivity(intent)
                }
            )
        )

        adapter = DemoAdapter(demoItems)
        demoRecyclerView.layoutManager = LinearLayoutManager(this)
        demoRecyclerView.adapter = adapter
    }
}
