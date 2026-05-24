package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.recipe

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nejiwwkr.chatwithdeepseek.fork.R

data class RecipeSearched(val id: Int,val name: String)

class SearchedRecipeAdapter(val context: Context): ListAdapter<RecipeSearched, RecyclerView.ViewHolder>(DiffCallback) {
    override fun getItemViewType(position: Int): Int = getItem(position).id
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recommend_horizental, parent, false)
        return ContentViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as ContentViewHolder).bind(getItem(position))
    }

    inner class ContentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(recommend: RecipeSearched) {
            itemView.findViewById<ImageView>(R.id.image_recommend).setImageDrawable(ContextCompat.getDrawable(context, recommend.id))
            itemView.findViewById<TextView>(R.id.text_recommend).text = recommend.name
        }
    }
    companion object {
        object DiffCallback : DiffUtil.ItemCallback<RecipeSearched>() {
            override fun areItemsTheSame(oldItem: RecipeSearched, newItem: RecipeSearched): Boolean = false
            override fun areContentsTheSame(oldItem: RecipeSearched, newItem: RecipeSearched): Boolean = false
        }
    }
}