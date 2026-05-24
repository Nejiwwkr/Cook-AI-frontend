package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityDetailBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IntoDetailDataPack

@Deprecated("skipped by photo activity")
class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //全屏
//        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
        loadResult()
    }

    private fun initViews() {

        binding.buttonBackDetail.setOnClickListener {
            finish()
        }
    }

    private fun loadResult() {
        val result = intent.getSerializableExtra(EXTRA_RESULT) as? IntoDetailDataPack
            ?: return

        // 显示图片
        val bitmap = BitmapFactory.decodeFile(result.imagePath)
        binding.imageViewDetail.setImageBitmap(bitmap)

        // 显示分析结果
        binding.textDetail.text = result.text
    }

    companion object {
        private const val EXTRA_RESULT = "extra_result"

        fun newIntent(context: Context, result: IntoDetailDataPack): Intent {
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_RESULT, result)
            }
        }
    }
}