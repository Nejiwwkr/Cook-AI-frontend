package com.nejiwwkr.chatwithdeepseek.fork.ui.manager

import android.app.Activity
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleCoroutineScope
import com.nejiwwkr.chatwithdeepseek.fork.CANCEL
import com.nejiwwkr.chatwithdeepseek.fork.NEW_DIALOG
import com.nejiwwkr.chatwithdeepseek.fork.NEW_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.NON_SAVE_AND_NEW
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.SAVE
import com.nejiwwkr.chatwithdeepseek.fork.SAVE_AND_NEW
import com.nejiwwkr.chatwithdeepseek.fork.SAVE_DIALOG
import com.nejiwwkr.chatwithdeepseek.fork.SAVE_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.UNNAMED_DIALOG
import com.nejiwwkr.chatwithdeepseek.fork.UNSAVED_CHECK
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ChatViewModel
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import kotlinx.coroutines.launch

class DialogManager(
    private val context: Activity,
    private val viewModel: ChatViewModel,
    private val configManager: ConfigManager,
    private val lifecycleScope: LifecycleCoroutineScope
) {
    fun showSaveChatDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_save_chat, null)
        val editText = dialogView.findViewById<EditText>(R.id.titleEditText)

        val currentMessages = viewModel.chatMessages.value
        val defaultTitle = if (currentMessages.isNotEmpty()) {
            val userMessages = currentMessages.filter { it.role == "user" }
            if (userMessages.isNotEmpty()) {
                userMessages.first().content.take(30) + "..."
            } else {
                context.UNNAMED_DIALOG
            }
        } else {
            context.UNNAMED_DIALOG
        }

        editText.setText(defaultTitle)

        AlertDialog.Builder(context)
            .setTitle(context.SAVE_DIALOG)
            .setView(dialogView)
            .setPositiveButton(context.SAVE) { _, _ ->
                val title = editText.text.toString().trim()
                lifecycleScope.launch {
                    try {
                        viewModel.saveCurrentChat(title)
                        Toast.makeText(
                            context,
                            context.SAVE_SUCCESS,
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            context.SAVE_SUCCESS.format(e.message),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton(context.CANCEL, null)
            .show()
    }

    fun showNewChatDialog() {
        val currentMessages = viewModel.chatMessages.value
        if (currentMessages.any { it.role == "user" || it.role == "assistant" }) {
            if (configManager.getConfig().disableAlert) {
                viewModel.createNewChat()
                return
            }
            AlertDialog.Builder(context)
                .setTitle(context.NEW_DIALOG)
                .setMessage(context.UNSAVED_CHECK)
                .setPositiveButton(context.SAVE_AND_NEW) { _, _ ->
                    showSaveChatDialog()
                }
                .setNegativeButton(context.NON_SAVE_AND_NEW) { _, _ ->
                    viewModel.createNewChat()
                    Toast.makeText(context, context.NEW_SUCCESS, Toast.LENGTH_SHORT).show()
                }
                .setNeutralButton(context.CANCEL, null)
                .show()
        }
    }

    fun autoSaveIfNeeded() {
        lifecycleScope.launch {
            val messages = viewModel.chatMessages.value
            if (messages.isNotEmpty() && messages.size % 5 == 0) {
                viewModel.currentHistoryId.value?.also {
                    viewModel.updateCurrentHistory()
                } ?: run {
                    if (messages.size >= 2) {
                        viewModel.saveCurrentChat()
                    }
                }
            }
        }
    }

}