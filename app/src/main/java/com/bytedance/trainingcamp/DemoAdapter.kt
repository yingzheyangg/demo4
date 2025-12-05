package com.bytedance.trainingcamp

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

/**
 * Playground 示例列表适配器
 */
class DemoAdapter(private val demoItems: List<DemoItem>) : 
    RecyclerView.Adapter<DemoAdapter.DemoViewHolder>() {

    inner class DemoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.card_view)
        val titleText: TextView = itemView.findViewById(R.id.title_text)
        val descriptionText: TextView = itemView.findViewById(R.id.description_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DemoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_demo, parent, false)
        return DemoViewHolder(view)
    }

    override fun onBindViewHolder(holder: DemoViewHolder, position: Int) {
        val item = demoItems[position]
        
        holder.titleText.text = item.title
        holder.descriptionText.text = item.description
        
        holder.cardView.setOnClickListener {
            item.action()
        }
    }

    override fun getItemCount() = demoItems.size
}