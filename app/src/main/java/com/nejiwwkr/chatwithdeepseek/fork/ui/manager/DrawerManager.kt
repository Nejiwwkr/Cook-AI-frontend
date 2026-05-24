package com.nejiwwkr.chatwithdeepseek.fork.ui.manager

import android.app.Activity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import com.nejiwwkr.chatwithdeepseek.fork.CANCEL
import com.nejiwwkr.chatwithdeepseek.fork.DELETE
import com.nejiwwkr.chatwithdeepseek.fork.DELETE_DIALOG
import com.nejiwwkr.chatwithdeepseek.fork.DELETE_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.LOAD_FAIL
import com.nejiwwkr.chatwithdeepseek.fork.NON_SAVE
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.SAVE
import com.nejiwwkr.chatwithdeepseek.fork.SAVE_DIALOG
import com.nejiwwkr.chatwithdeepseek.fork.SELECT_DELETE_CHECK
import com.nejiwwkr.chatwithdeepseek.fork.SELECT_TO_DELETE_FIRST
import com.nejiwwkr.chatwithdeepseek.fork.UNSAVED_CHECK
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.ChatHistoryRepository
import com.nejiwwkr.chatwithdeepseek.fork.ui.adapter.ChatHistoryAdapter
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ChatViewModel
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import kotlinx.coroutines.launch

class DrawerManager(
    private val context: Activity,
    private val drawerLayout: DrawerLayout,
    private val navigationView: NavigationView,
    private val configManager: ConfigManager,
    private val lifecycleScope: LifecycleCoroutineScope,
    private val chatHistoryRepository: ChatHistoryRepository,
    private val viewModel: ChatViewModel,
    private val dialogManager: DialogManager
) {
    private lateinit var historyAdapter: ChatHistoryAdapter
    private val drawerListener = object : DrawerLayout.SimpleDrawerListener() {
        override fun onDrawerClosed(drawerView: View) {
            exitDeleteMode()
        }
    }
    private var isDeletingMode = false

    fun setup() {
        setupDrawerMenu()
        setupHistoryList()
    }

    private fun setupDrawerMenu() {
        navigationView.setNavigationItemSelectedListener { false }

        navigationView.findViewById<LinearLayout>(R.id.menu_save_chat_layout)?.setOnClickListener {
            dialogManager.showSaveChatDialog()
            drawerLayout.closeDrawer(GravityCompat.START)
        }
    }

    private fun setupHistoryList() {
        drawerLayout.addDrawerListener(drawerListener)

        val historyRecyclerView = navigationView.findViewById<RecyclerView>(R.id.history_recycler_view)
        historyRecyclerView.layoutManager = LinearLayoutManager(context)

        historyAdapter =
            ChatHistoryAdapter(
                onItemClick = { history ->
                    loadChatHistory(history)
                    drawerLayout.closeDrawer(GravityCompat.START)
                },
                onItemLongClick = { _, isSelectionChange ->
                    if (!isSelectionChange) {
                        isDeletingMode = true
                        showDeleteModeUI()
                    }
                    updateDeleteButtonState()
                },
                context = context
            )

        historyRecyclerView.adapter = historyAdapter

        lifecycleScope.launch {
            chatHistoryRepository.getAllHistories().collect { histories ->
                historyAdapter.submitList(histories)
            }
        }
    }

    private fun updateDeleteButtonState() {
        val selectedIds = historyAdapter.getSelectedIds()
        val selectedCountText = navigationView.findViewById<TextView>(R.id.selected_count_text)
        val deleteButton = navigationView.findViewById<Button>(R.id.delete_button)

        selectedCountText?.text = context.resources.getQuantityString(R.plurals.select_delete, selectedIds.size, selectedIds.size)
        deleteButton?.isEnabled = selectedIds.isNotEmpty()
    }

    private fun exitDeleteMode() {
        isDeletingMode = false
        historyAdapter.clearSelection()
        context.findViewById<LinearLayout>(R.id.delete_layout).visibility = View.GONE
        context.findViewById<LinearLayout>(R.id.menu_save_chat_layout).visibility = View.VISIBLE
    }

    private fun showDeleteModeUI() {
        context.findViewById<LinearLayout>(R.id.delete_layout).visibility = View.VISIBLE
        context.findViewById<LinearLayout>(R.id.menu_save_chat_layout).visibility = View.GONE
        val deleteButton = context.findViewById<Button>(R.id.delete_button)
        val cancelButton = context.findViewById<Button>(R.id.cancel_button)
        val selectedCountText = context.findViewById<TextView>(R.id.selected_count_text)

        selectedCountText.text = context.resources.getQuantityString(R.plurals.select_delete, 0, 0)

        deleteButton.setOnClickListener {
            deleteSelectedHistories()
        }

        cancelButton.setOnClickListener {
            exitDeleteMode()
        }

        historyAdapter.getSelectedIds().also { ids ->
            selectedCountText.text = context.resources.getQuantityString(R.plurals.select_delete, ids.size, ids.size)
            deleteButton.isEnabled = ids.isNotEmpty()
        }
    }

    private fun deleteSelectedHistories() {
        val selectedIds = historyAdapter.getSelectedIds()
        if (selectedIds.isEmpty()) {
            Toast.makeText(context, context.SELECT_TO_DELETE_FIRST, Toast.LENGTH_SHORT)
                .show()
            return
        }

        fun deleteHistory() {
            lifecycleScope.launch {
                chatHistoryRepository.deleteHistories(selectedIds)
                historyAdapter.clearSelection()
                exitDeleteMode()
                Toast.makeText(
                    context,
                    context.DELETE_SUCCESS,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        if (configManager.getConfig().disableAlert) {
            deleteHistory()
            return
        }
        AlertDialog.Builder(context)
            .setTitle(context.DELETE_DIALOG)
            .setMessage(context.SELECT_DELETE_CHECK.format(selectedIds.size))
            .setPositiveButton(context.DELETE) { _, _ -> deleteHistory()}
            .setNegativeButton(context.CANCEL, null)
            .show()
    }

    private fun loadChatHistory(history: ChatHistory) {
        lifecycleScope.launch {
            try {
                if (viewModel.chatMessages.value.any { it.role == "user" || it.role == "assistant" }) {
                    if (configManager.getConfig().disableAlert) {
                        lifecycleScope.launch {
                            viewModel.loadChatHistory(history.id)
                        }
                        return@launch
                    }

                    AlertDialog.Builder(context)
                        .setTitle(context.SAVE_DIALOG)
                        .setMessage(context.UNSAVED_CHECK)
                        .setPositiveButton(context.SAVE) { _, _ ->
                            lifecycleScope.launch {
                                viewModel.saveCurrentChat()
                                viewModel.loadChatHistory(history.id)
                            }
                        }
                        .setNegativeButton(context.NON_SAVE) { _, _ ->
                            lifecycleScope.launch {
                                viewModel.loadChatHistory(history.id)
                            }
                        }
                        .setNeutralButton(context.CANCEL, null)
                        .show()
                } else {
                    viewModel.loadChatHistory(history.id)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    context.LOAD_FAIL.format(e.message),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun onDestroy() {
        drawerLayout.removeDrawerListener(drawerListener)
    }
}