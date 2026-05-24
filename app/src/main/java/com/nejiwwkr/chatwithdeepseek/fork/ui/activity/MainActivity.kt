package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.os.Bundle
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.navigation.NavigationView
import com.nejiwwkr.chatwithdeepseek.fork.BaseActivity
import com.nejiwwkr.chatwithdeepseek.fork.MAIN_INPUT_HINT
import com.nejiwwkr.chatwithdeepseek.fork.MAIN_SEND
import com.nejiwwkr.chatwithdeepseek.fork.data.local.AppDatabase
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.ChatHistoryRepository
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityMainBinding
import com.nejiwwkr.chatwithdeepseek.fork.ui.adapter.ChatAdapter
import com.nejiwwkr.chatwithdeepseek.fork.ui.manager.ChatUIManager
import com.nejiwwkr.chatwithdeepseek.fork.ui.manager.DialogManager
import com.nejiwwkr.chatwithdeepseek.fork.ui.manager.DrawerManager
import com.nejiwwkr.chatwithdeepseek.fork.ui.manager.SwipeManager
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ChatViewModel
import com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel.ChatViewModelFactory
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import com.nejiwwkr.chatwithdeepseek.fork.utils.getTheme
import kotlinx.coroutines.launch

// TODO talkback support

class MainActivity : BaseActivity() {
    private lateinit var viewModel: ChatViewModel
    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var chatHistoryRepository: ChatHistoryRepository

    private lateinit var configManager: ConfigManager
    private lateinit var drawerManager: DrawerManager
    private lateinit var chatUIManager: ChatUIManager
    private lateinit var dialogManager: DialogManager

    var photoUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setup()

        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_MASK_STATE)
        loadResult()
    }


    private val parsePhoto = """\[IMAGE-50484F544F ([^]]*?)]([^\[]*?)\[/IMAGE-50484F544F]""".toRegex(RegexOption.DOT_MATCHES_ALL)
    private fun loadResult() {
        val result = intent.getStringExtra("photo_res") ?: return


        val matchResult = parsePhoto.find(result)
        val url = matchResult?.groupValues?.getOrNull(1) ?: ""
        photoUrl = url
        viewModel.sendMessage(result)
    }

    private fun setup() {
        drawerLayout = binding.drawerLayout
        navigationView = binding.navigationView

        chatHistoryRepository = ChatHistoryRepository(AppDatabase.getDatabase(this))

        viewModel = ViewModelProvider(this, ChatViewModelFactory(chatHistoryRepository,this))[ChatViewModel::class.java]

        configManager = ConfigManager(this)

        AppCompatDelegate.setDefaultNightMode(configManager.getTheme())

        chatAdapter = ChatAdapter(
            this,
            configManager.getConfig(),
            viewModel::deleteMessage,
            viewModel::undoOperation,
            viewModel::modifyMessage,
            viewModel::uidToContent
        )

        dialogManager = DialogManager(this,viewModel, configManager, lifecycleScope)
        drawerManager = DrawerManager(this, drawerLayout, navigationView, configManager, lifecycleScope, chatHistoryRepository, viewModel,dialogManager)
        chatUIManager = ChatUIManager(this, binding, viewModel, chatAdapter, lifecycleScope,dialogManager)

        viewModel.updateConfig(configManager.getConfig())
        viewModel.initialize()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = ""
        }

        drawerManager.setup()
        chatUIManager.setup()
        SwipeManager(drawerLayout,binding).setup()
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
//                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
//                    drawerLayout.closeDrawer(GravityCompat.START)
//                } else {
//                    drawerLayout.openDrawer(GravityCompat.START)
//                }弃用的入口
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        val c = configManager.getConfig()
        binding.sendButton.text = MAIN_SEND
        binding.messageInput.hint = MAIN_INPUT_HINT
        updateLanguage()
        viewModel.updateConfig(c)
        chatAdapter.updateConfig(c)
    }

    override fun onDestroy() {
        super.onDestroy()
        drawerManager.onDestroy()
    }
}