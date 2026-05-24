package com.nejiwwkr.chatwithdeepseek.fork.ui.manager

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nejiwwkr.chatwithdeepseek.fork.MAIN_SEND
import com.nejiwwkr.chatwithdeepseek.fork.MAIN_SENDING
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityMainBinding
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import com.nejiwwkr.chatwithdeepseek.fork.ui.adapter.ChatAdapter
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ChatViewModel
import com.nejiwwkr.chatwithdeepseek.fork.utils.hideKeyboard
import kotlinx.coroutines.launch

class ChatUIManager(
    private val context: Activity,
    private val binding: ActivityMainBinding,
    private val viewModel: ChatViewModel,
    private val chatAdapter: ChatAdapter,
    private val lifecycleScope: LifecycleCoroutineScope,
    private val dialogManager: DialogManager
) {
    private val gson = com.google.gson.Gson()

    fun setup() {
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        binding.chatRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = chatAdapter
        }
    }

    private fun setupClickListeners() {
        binding.sendButton.setOnClickListener {
            val message = binding.messageInput.text.toString().trim()
            if (message.isNotEmpty()) {
                viewModel.sendMessage(message)
                binding.messageInput.text.clear()

                // 强制收起键盘
                binding.messageInput.hideKeyboard()

                dialogManager.autoSaveIfNeeded()
            }
        }
        binding.copy.setOnClickListener {
            val clipboard: ClipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("label", gson.toJson(viewModel.chatMessages.value))
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "已复制", Toast.LENGTH_SHORT).show()
        }
//        弃用的入口
//        binding.moreButton.setOnClickListener {
//            context.startActivity(Intent(context, SettingActivity::class.java))
//        }

        binding.clearButton.setOnClickListener {
            dialogManager.showNewChatDialog()
        }

//
//        fun appendJsonToFile(jsonString: String, filePath: String = "H:\\cache\\android_data.json") {
//            try {
//                val file = File(filePath)
//                // 确保父目录存在
//                file.parentFile?.mkdirs()
//                // 追加写入，每个 JSON 对象占一行
//                file.appendText(jsonString + "\n")
//            } catch (e: Exception) {
//                Log.e("FileWriteError", "写入文件失败: ${e.message}")
//            }
//        }
//
//        binding.testButton.setOnClickListener {
//            val mapper: ObjectMapper = jacksonObjectMapper()
//                .configure(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT, false)
//
//            val wrapper = mapOf("messages" to viewModel.chatMessages.value.map { if (it.role!="system") it else it.copy(content = "你是CookAI，一个专业的厨房助手。") })
//
//            // 转换为 JSON 单行字符串
//            val jsonString: String = mapper.writeValueAsString(wrapper)
//            appendJsonToFile(jsonString)
//        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.chatMessages.collect { messages ->
                updateChatUI(messages)
                dialogManager.autoSaveIfNeeded()
            }
        }

        lifecycleScope.launch {
            viewModel.currentStreamingMessage.collect { streamingContent ->
                streamingContent?.also { content ->
                    val currentMessages = viewModel.chatMessages.value.toMutableList()
                    if (currentMessages.isNotEmpty() && currentMessages.last().role == "assistant") {
                        val updatedMessages = currentMessages.toMutableList().apply {
                            this[this.size - 1] = ChatMessage("assistant", content)
                        }
                        updateChatUI(updatedMessages)
                        dialogManager.autoSaveIfNeeded()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isLoading.collect { loading ->
                binding.progressBar.isVisible = loading
                binding.sendButton.isEnabled = !loading

                if (loading) {
                    binding.sendButton.text = context.MAIN_SENDING
                } else {
                    binding.sendButton.text = context.MAIN_SEND
                }
            }
        }

        lifecycleScope.launch {
            viewModel.errorMessage.collect { error ->
                binding.errorText.isVisible = !error.isNullOrEmpty()
                binding.errorText.text = error
                if (!error.isNullOrEmpty()) {
                    binding.errorText.postDelayed(viewModel::clearError, 3000)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.title.collect {
                binding.title.text = it
            }
        }
    }

    private fun updateChatUI(messages: List<ChatMessage>) {
        chatAdapter.submitList(messages.toMutableList())
    }

}