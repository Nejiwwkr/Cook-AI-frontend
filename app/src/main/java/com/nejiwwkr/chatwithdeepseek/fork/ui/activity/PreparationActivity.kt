package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.webkit.URLUtil.isNetworkUrl
import coil.load
import coil.transform.RoundedCornersTransformation
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityPreparationBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.SteppedDataPack
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.displayComplexity
import com.nejiwwkr.chatwithdeepseek.fork.ui.compose.StringList
import com.nejiwwkr.chatwithdeepseek.fork.ui.compose.TwoColumnCheckboxList

class PreparationActivity : BaseActivity() {
    private lateinit var binding: ActivityPreparationBinding

    private lateinit var steps: ArrayList<String>
    private lateinit var title: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPreparationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadResult()

        binding.buttonBackPrep.setOnClickListener {
            finish()
        }
        binding.buttonStart.setOnClickListener {
            startActivity(Intent(this, SteppedActivity::class.java).apply {
                putStringArrayListExtra("steps", steps)
                putExtra("title", title)
            })
        }
    }


    private fun loadResult() {
        val result = intent.getSerializableExtra("prep_data") as? SteppedDataPack
            ?: return

        // 显示图片
        if (result.imageUrl.isNotBlank()) {
            if (isNetworkUrl(result.imageUrl)) {
                binding.imageViewPrep.load(result.imageUrl) {
                    crossfade(true)                // 淡入淡出效果
                    placeholder(R.drawable.placeholder) // 占位图
                    error(R.drawable.placeholder)        // 加载失败图
                    transformations(RoundedCornersTransformation(16f)) // 圆角
                }
            } else {
                val bitmap = BitmapFactory.decodeFile(result.imageUrl)
                binding.imageViewPrep.setImageBitmap(bitmap)
            }
        } else {
            binding.imageViewContainer.visibility = View.GONE
        }

        // 显示分析结果
        binding.titlePrep.text = result.title
        title = result.title
        binding.textViewPrepTime.text = result.prepTime
        binding.textViewCookTime.text = result.cookTime
        binding.textViewComplexity.text = result.complexity.displayComplexity()
        binding.selectIngredients.setContent {
            TwoColumnCheckboxList(result.ingredients)
        }
        binding.stepsPreview.setContent {
            StringList(result.steps)
        }
        steps = result.steps.toCollection(ArrayList())
    }
}