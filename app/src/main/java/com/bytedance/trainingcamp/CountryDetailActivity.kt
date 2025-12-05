package com.bytedance.trainingcamp

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 国家详情页面 Activity
 * 显示指定国家的 GDP 增长率数据
 */
class CountryDetailActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: View
    private lateinit var errorText: TextView
    private lateinit var emptyLayout: View
    private lateinit var gdpRecyclerView: RecyclerView
    private lateinit var titleText: TextView
    private lateinit var countryCodeBadge: TextView
    
    private val gdpDataList = mutableListOf<GdpGrowthData>()
    private lateinit var adapter: GdpDataAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_country_detail)

        // 从 Intent 获取国家信息
        val countryId = intent.getStringExtra("country_id") ?: ""
        val countryName = intent.getStringExtra("country_name") ?: "国家详情"
        val countryIso2 = intent.getStringExtra("country_iso2") ?: ""

        initViews(countryName, countryIso2)
        setupRecyclerView()
        loadGdpData(countryId)
    }

    private fun initViews(countryName: String, countryIso2: String) {
        progressBar = findViewById(R.id.progress_bar)
        errorLayout = findViewById(R.id.error_layout)
        errorText = findViewById(R.id.error_text)
        emptyLayout = findViewById(R.id.empty_layout)
        gdpRecyclerView = findViewById(R.id.gdp_recycler_view)
        titleText = findViewById(R.id.title_text)
        countryCodeBadge = findViewById(R.id.country_code_badge)

        titleText.text = countryName
        countryCodeBadge.text = countryIso2

        // 设置返回按钮
        findViewById<ImageButton>(R.id.back_button).setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = GdpDataAdapter(gdpDataList)
        gdpRecyclerView.layoutManager = LinearLayoutManager(this)
        gdpRecyclerView.adapter = adapter
    }

    private fun loadGdpData(countryId: String) {
        showLoading()
        
        WorldBankApi.getGdpGrowthData(countryId, object : WorldBankApi.ApiCallback<List<GdpGrowthData>> {
            override fun onSuccess(data: List<GdpGrowthData>) {
                // 按年份降序排序（最新的在前面）
                val sortedData = data.sortedByDescending { it.date }
                
                gdpDataList.clear()
                gdpDataList.addAll(sortedData)
                
                runOnUiThread {
                    hideLoading()
                    if (gdpDataList.isEmpty()) {
                        showEmpty()
                    } else {
                        showGdpData()
                    }
                }
            }

            override fun onError(e: Exception) {
                runOnUiThread {
                    hideLoading()
                    showError("加载失败: ${e.message}")
                }
            }
        })
    }


    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        emptyLayout.visibility = View.GONE
        gdpRecyclerView.visibility = View.GONE
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    private fun showGdpData() {
        gdpRecyclerView.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        emptyLayout.visibility = View.GONE
        adapter.notifyDataSetChanged()
    }

    private fun showError(message: String) {
        errorLayout.visibility = View.VISIBLE
        errorText.text = message
        progressBar.visibility = View.GONE
        emptyLayout.visibility = View.GONE
        gdpRecyclerView.visibility = View.GONE
    }

    private fun showEmpty() {
        emptyLayout.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        progressBar.visibility = View.GONE
        gdpRecyclerView.visibility = View.GONE
    }
}