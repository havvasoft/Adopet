package com.example.adopet

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class FilterAdapter(
    private val categoryList: ArrayList<String>,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<FilterAdapter.FilterHolder>() {

    private var selectedPosition = 0

    class FilterHolder(v: View) : RecyclerView.ViewHolder(v) {
        val card: CardView = v.findViewById(R.id.cardChip)
        val text: TextView = v.findViewById(R.id.tvChipName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilterHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_filter_chip, parent, false)
        return FilterHolder(view)
    }

    override fun onBindViewHolder(holder: FilterHolder, position: Int) {
        val category = categoryList[position]
        holder.text.text = category


        if (selectedPosition == position) {

            holder.card.setCardBackgroundColor(Color.parseColor("#E64A19"))
            holder.text.setTextColor(Color.WHITE)
        } else {

            holder.card.setCardBackgroundColor(Color.WHITE)
            holder.text.setTextColor(Color.parseColor("#333333"))
        }


        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onCategoryClick(category)
        }
    }

    override fun getItemCount() = categoryList.size
}