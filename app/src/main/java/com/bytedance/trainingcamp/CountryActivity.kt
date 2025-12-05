package com.bytedance.trainingcamp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 南亚国家列表页面 Activity
 * 使用 XML 布局显示世界银行 API 返回的南亚地区国家列表
 */
class CountryActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: View
    private lateinit var errorText: TextView
    private lateinit var countryRecyclerView: RecyclerView
    private lateinit var subtitleText: TextView
    
    private val countries = mutableListOf<Country>()
    private lateinit var adapter: CountryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_country)

        initViews()
        setupRecyclerView()
        loadCountries()
    }

    private fun initViews() {
        progressBar = findViewById(R.id.progress_bar)
        errorLayout = findViewById(R.id.error_layout)
        errorText = findViewById(R.id.error_text)
        countryRecyclerView = findViewById(R.id.country_recycler_view)
        subtitleText = findViewById(R.id.subtitle_text)

        // 设置返回按钮
        findViewById<ImageButton>(R.id.back_button).setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = CountryAdapter(countries)
        countryRecyclerView.layoutManager = LinearLayoutManager(this)
        countryRecyclerView.adapter = adapter
    }

    private fun loadCountries() {
        showLoading()
        
        WorldBankApi.getSouthAsiaCountries(object : WorldBankApi.ApiCallback<List<Country>> {
            override fun onSuccess(data: List<Country>) {
                countries.clear()
                countries.addAll(data)
                
                runOnUiThread {
                    hideLoading()
                    if (countries.isEmpty()) {
                        showError("没有找到国家数据")
                    } else {
                        showCountries()
                        updateSubtitle()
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
        countryRecyclerView.visibility = View.GONE
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    private fun showCountries() {
        countryRecyclerView.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        adapter.notifyDataSetChanged()
    }

    private fun showError(message: String) {
        errorLayout.visibility = View.VISIBLE
        errorText.text = message
        countryRecyclerView.visibility = View.GONE
    }

    private fun updateSubtitle() {
        subtitleText.text = "${countries.size} 个国家"
    }
}