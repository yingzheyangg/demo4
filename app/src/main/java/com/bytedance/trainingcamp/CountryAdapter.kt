package com.bytedance.trainingcamp

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

/**
 * 国家列表适配器
 */
class CountryAdapter(private val countries: List<Country>) : 
    RecyclerView.Adapter<CountryAdapter.CountryViewHolder>() {

    inner class CountryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.card_view)
        val countryNameText: TextView = itemView.findViewById(R.id.country_name_text)
        val countryCodeBadge: TextView = itemView.findViewById(R.id.country_code_badge)
        val capitalLayout: View = itemView.findViewById(R.id.capital_layout)
        val capitalText: TextView = itemView.findViewById(R.id.capital_text)
        val locationLayout: View = itemView.findViewById(R.id.location_layout)
        val locationText: TextView = itemView.findViewById(R.id.location_text)
        val incomeLayout: View = itemView.findViewById(R.id.income_layout)
        val incomeLabel: TextView = itemView.findViewById(R.id.income_label)
        val incomeBadge: TextView = itemView.findViewById(R.id.income_badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_country, parent, false)
        return CountryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
        val country = countries[position]
        
        holder.countryNameText.text = country.name
        holder.countryCodeBadge.text = country.iso2Code
        
        // 设置首都信息
        if (country.capitalCity.isNotEmpty()) {
            holder.capitalLayout.visibility = View.VISIBLE
            holder.capitalText.text = country.capitalCity
        } else {
            holder.capitalLayout.visibility = View.GONE
        }
        
        // 设置经纬度信息
        if (country.latitude.isNotEmpty() && country.longitude.isNotEmpty()) {
            holder.locationLayout.visibility = View.VISIBLE
            holder.locationText.text = "${country.latitude}, ${country.longitude}"
        } else {
            holder.locationLayout.visibility = View.GONE
        }
        
        // 设置收入水平
        if (country.incomeLevel?.value?.isNotEmpty() == true) {
            holder.incomeLayout.visibility = View.VISIBLE
            holder.incomeBadge.text = country.incomeLevel.value
            
            // 根据收入水平设置背景资源
            val backgroundResource = when {
                country.incomeLevel.value.contains("High", ignoreCase = true) -> R.drawable.bg_rounded_income_high
                country.incomeLevel.value.contains("Upper middle", ignoreCase = true) -> R.drawable.bg_rounded_income_upper_middle
                country.incomeLevel.value.contains("Lower middle", ignoreCase = true) -> R.drawable.bg_rounded_income_lower_middle
                country.incomeLevel.value.contains("Low", ignoreCase = true) -> R.drawable.bg_rounded_income_low
                else -> R.drawable.bg_rounded_income_default
            }
            holder.incomeBadge.setBackgroundResource(backgroundResource)
        } else {
            holder.incomeLayout.visibility = View.GONE
        }
        
        // 设置点击事件
        holder.cardView.setOnClickListener {
            val intent = Intent(holder.itemView.context, CountryDetailActivity::class.java).apply {
                putExtra("country_id", country.id)
                putExtra("country_name", country.name)
                putExtra("country_iso2", country.iso2Code)
                putExtra("country_income_level", country.incomeLevel?.value ?: "")
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = countries.size
}