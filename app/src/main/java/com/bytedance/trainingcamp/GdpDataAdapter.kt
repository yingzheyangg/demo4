package com.bytedance.trainingcamp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * GDP 数据列表适配器
 */
class GdpDataAdapter(private val gdpDataList: List<GdpGrowthData>) : 
    RecyclerView.Adapter<GdpDataAdapter.GdpDataViewHolder>() {

    inner class GdpDataViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.card_view)
        val yearText: TextView = itemView.findViewById(R.id.year_text)
        val gdpValueText: TextView = itemView.findViewById(R.id.gdp_value_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GdpDataViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gdp_data, parent, false)
        return GdpDataViewHolder(view)
    }

    override fun onBindViewHolder(holder: GdpDataViewHolder, position: Int) {
        val gdpData = gdpDataList[position]
        
        holder.yearText.text = gdpData.date
        
        val value = gdpData.value ?: 0.0
        val formattedValue = String.format(Locale.US, "%.2f%%", value)
        holder.gdpValueText.text = formattedValue
        
        // 根据值选择背景资源
        val backgroundResource = when {
            value >= 5.0 -> R.drawable.bg_rounded_gdp_green  // 绿色 - 高增长
            value >= 3.0 -> R.drawable.bg_rounded_gdp_light_green  // 浅绿色 - 中高增长
            value >= 0.0 -> R.drawable.bg_rounded_gdp_yellow  // 黄色 - 低增长
            value >= -2.0 -> R.drawable.bg_rounded_gdp_light_orange  // 橙色 - 轻微负增长
            else -> R.drawable.bg_rounded_gdp_red  // 红色 - 严重负增长
        }
        holder.gdpValueText.setBackgroundResource(backgroundResource)
    }

    override fun getItemCount() = gdpDataList.size
}