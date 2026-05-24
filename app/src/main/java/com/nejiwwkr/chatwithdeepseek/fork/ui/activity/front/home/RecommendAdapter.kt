package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nejiwwkr.chatwithdeepseek.fork.R

data class RecipeRecommend(val id: Int)

class RecommendAdapter(val context: Context): ListAdapter<RecipeRecommend, RecyclerView.ViewHolder>(DiffCallback) {
    override fun getItemViewType(position: Int): Int = getItem(position).id
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recommend, parent, false)
        return ContentViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as ContentViewHolder).bind(getItem(position))
    }

    inner class ContentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(recommend: RecipeRecommend) {
            itemView.findViewById<ImageView>(R.id.image_recommend).setImageDrawable(ContextCompat.getDrawable(context, recommend.id))
        }
    }
    companion object {
        object DiffCallback : DiffUtil.ItemCallback<RecipeRecommend>() {
            override fun areItemsTheSame(oldItem: RecipeRecommend, newItem: RecipeRecommend): Boolean = false
            override fun areContentsTheSame(oldItem: RecipeRecommend, newItem: RecipeRecommend): Boolean = false
        }
    }
}