package com.nejiwwkr.chatwithdeepseek.fork.ui.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.HomeCardData
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.SteppedDataPack
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.PreparationActivity

class HomeCardAdapter(private val cardList: List<HomeCardData>) :
    RecyclerView.Adapter<HomeCardAdapter.CardViewHolder>() {

    inner class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.homeCardImage)
        private val titleView: TextView = itemView.findViewById(R.id.homeCardTitle)

        fun bind(cardData: HomeCardData) {
            titleView.text = cardData.title

            imageView.load(cardData.imageUrl) {
                crossfade(true)                // 淡入淡出效果
                placeholder(R.drawable.placeholder) // 占位图
                error(R.drawable.placeholder)        // 加载失败图
                transformations(RoundedCornersTransformation(16f)) // 圆角
            }
            itemView.findViewById<View>(R.id.clickOverlay).apply {
                setOnClickListener {
                    val intent = Intent(itemView.context, PreparationActivity::class.java).apply {
                        putExtra(
                            "prep_data",
                            SteppedDataPack(
                                cardData.title,
                                cardData.imageUrl,
                                cardData.prepTime,
                                cardData.cookTime,
                                cardData.complexity,
                                cardData.ingredients,
                                cardData.steps
                            )
                        )
                    }
                    startActivity(itemView.context, intent, null)
                }
                contentDescription = cardData.title
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.home_item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(cardList[position])
    }

    override fun getItemCount() = cardList.size
}