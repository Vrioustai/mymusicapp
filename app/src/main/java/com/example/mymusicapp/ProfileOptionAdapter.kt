package com.example.mymusicapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// CẬP NHẬT: Thêm "onItemClick" vào hàm khởi tạo
class ProfileOptionAdapter(
    private val options: List<ProfileOption>,
    private val onItemClick: (ProfileOption) -> Unit // Một hàm sẽ được gọi khi click
) : RecyclerView.Adapter<ProfileOptionAdapter.OptionViewHolder>() {

    inner class OptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.imgOptionIcon)
        val title: TextView = itemView.findViewById(R.id.tvOptionTitle)

        // CẬP NHẬT: Thêm khối "init"
        init {
            itemView.setOnClickListener {
                // Khi item được click, gọi hàm "onItemClick"
                // và truyền "ProfileOption" tương ứng
                onItemClick(options[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_profile_option, parent, false)
        return OptionViewHolder(view)
    }

    override fun getItemCount(): Int = options.size

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        val option = options[position]
        holder.icon.setImageResource(option.icon)
        holder.title.text = option.title
    }
}