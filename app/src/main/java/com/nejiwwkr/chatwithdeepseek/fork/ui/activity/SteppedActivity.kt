package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.os.Bundle
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_STEPPED
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.NEXT_STEP
import com.nejiwwkr.chatwithdeepseek.fork.PREV_STEP
import com.nejiwwkr.chatwithdeepseek.fork.TITLE_STEPPED
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivitySteppedBinding

class SteppedActivity : BaseActivity() {
    private lateinit var binding: ActivitySteppedBinding
    private lateinit var steps: ArrayList<String>
    private lateinit var title: String

    private var index: Int = 0
    private var length: Int = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySteppedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadResult()
        binding.nextLayer.setOnClickListener {
            nextStep()
        }
        binding.prevLayer.setOnClickListener {
            prevStep()
        }
        binding.prevLayer.contentDescription = PREV_STEP
        binding.nextLayer.contentDescription = NEXT_STEP
    }

    private fun loadResult() {
        steps = intent.getStringArrayListExtra("steps") as? ArrayList<String> ?: return
        title = intent.getStringExtra("title") ?: ""

        binding.textStepped.text = steps[0]
        length = steps.size
        step()
    }

    private fun nextStep() {
        if (index < length-1) {
            index++
            val step = steps[index]
            binding.textStepped.text = step
            step()
        }
    }

    private fun prevStep() {
        if (index > 0) {
            index--
            val step = steps[index]
            binding.textStepped.text = step
            step()
        }
    }

    private fun step() {
        binding.titleStepped.text = TITLE_STEPPED.format(title,index+1,length)
        binding.textStepped.contentDescription = ACCESSIBILITY_STEPPED.format(title,index+1,length,steps[index])
    }
}