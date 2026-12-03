package com.example.jsonlab3

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val items: List<Product>
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvSupplier: TextView = view.findViewById(R.id.tvSupplier)
        val tvColors: TextView = view.findViewById(R.id.tvColors)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = items[position]
        holder.tvName.text = p.name
        holder.tvPrice.text = "${p.price} ₽"
        val city = p.supplier?.city
        val companyLine = if (city.isNullOrEmpty()) {
            "Поставщик: ${p.supplier?.company ?: "—"}"
        } else {
            "Поставщик: ${p.supplier?.company ?: "—"} ($city)"
        }
        holder.tvSupplier.text = companyLine
        holder.tvColors.text = "Цветов: ${p.colors.size}"
    }

    override fun getItemCount() = items.size
}
