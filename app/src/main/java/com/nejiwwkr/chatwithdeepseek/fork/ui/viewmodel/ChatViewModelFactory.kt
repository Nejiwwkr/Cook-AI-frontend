package com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.ChatHistoryRepository
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.MainActivity

class ChatViewModelFactory(
    private val repository: ChatHistoryRepository,
    private val context: MainActivity
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(repository,context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}