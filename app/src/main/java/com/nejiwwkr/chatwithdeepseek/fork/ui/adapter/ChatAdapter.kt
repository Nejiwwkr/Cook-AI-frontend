package com.nejiwwkr.chatwithdeepseek.fork.ui.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_FOLD_TOOL
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_PHOTO_INTERPRETER
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_SPOKEN_BY
import com.nejiwwkr.chatwithdeepseek.fork.ACCESSIBILITY_UNFOLD_TOOL
import com.nejiwwkr.chatwithdeepseek.fork.CANCEL
import com.nejiwwkr.chatwithdeepseek.fork.DEFAULT_ASSIST_NAME
import com.nejiwwkr.chatwithdeepseek.fork.DELETE_INFO
import com.nejiwwkr.chatwithdeepseek.fork.DELETE_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.GO_FOR_PREPARATION
import com.nejiwwkr.chatwithdeepseek.fork.MODIFY_CONTENT
import com.nejiwwkr.chatwithdeepseek.fork.MODIFY_INFO
import com.nejiwwkr.chatwithdeepseek.fork.MODIFY_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.SAVE
import com.nejiwwkr.chatwithdeepseek.fork.UNDO_INFO
import com.nejiwwkr.chatwithdeepseek.fork.UNDO_SUCCESS
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.SteppedDataPack
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.PreparationActivity
import com.nejiwwkr.chatwithdeepseek.fork.utils.toStringList
import com.nejiwwkr.chatwithdeepseek.fork.utils.truncate
import io.noties.markwon.Markwon
import io.noties.markwon.ext.tables.TablePlugin
import org.json.JSONObject


//TODO 美化tool item
class ChatAdapter(
    context: Activity,
    private var config: AppConfig,
    private val delete: (String) -> Unit,
    private val undo: (String) -> Unit,
    private val modify: (String,String) -> Unit,
    private val uidToContent: (String) -> String
) : ListAdapter<ChatMessage, RecyclerView.ViewHolder>(DiffCallback) {
    private val markwon = Markwon.builder(context).usePlugin(TablePlugin.create(context)).build()
    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).role) {
            "user" -> if (getItem(position).content.startsWith("[IMAGE-50484F544F")) VIEW_TYPE_PHOTO else VIEW_TYPE_USER
            "system" -> VIEW_TYPE_SYSTEM
            "tool" -> if (getItem(position).content.startsWith("[INTENT")) VIEW_TYPE_TOOL_PREP else VIEW_TYPE_TOOL
            "operation" -> VIEW_TYPE_OPERATION
            else -> VIEW_TYPE_ASSISTANT
        }
    }

    fun updateConfig(newConfig: AppConfig) {
        val userNameChanged = config.userName != newConfig.userName
        val assistantNameChanged = config.assistantName != newConfig.assistantName

        if (userNameChanged || assistantNameChanged) {
            for (i in 0 until itemCount) {
                when (getItem(i).role) {
                    "user" -> if (userNameChanged) notifyItemChanged(i)
                    "assistant" -> if (assistantNameChanged) notifyItemChanged(i)
                }
            }
        }
        config = newConfig
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_USER -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_user, parent, false)
                UserViewHolder(view,markwon)
            }
            VIEW_TYPE_SYSTEM -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_system, parent, false)
                SystemViewHolder(view)
            }
            VIEW_TYPE_TOOL -> {
                //TODO foldableTool
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_tool, parent, false)
                ToolViewHolder(view,markwon)
            }
            VIEW_TYPE_TOOL_PREP -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_preparation, parent, false)
                ToolPreparationViewHolder(view)
            }
            VIEW_TYPE_OPERATION -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_operation, parent, false)
                OperationViewHolder(view)
            }
            VIEW_TYPE_ASSISTANT -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_assist, parent, false)
                AssistantViewHolder(view, markwon)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_message_item_photo, parent, false)
                PhotoViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        if (message.role == "assistant" && message.content.isEmpty()) {
            holder.itemView.visibility = View.GONE
            holder.itemView.layoutParams = RecyclerView.LayoutParams(0, 0)
            return
        } else {
            holder.itemView.visibility = View.VISIBLE
            holder.itemView.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        when (holder) {
            is UserViewHolder -> holder.bind(message)
            is SystemViewHolder -> holder.bind()
            is AssistantViewHolder -> holder.bind(message)
            is ToolViewHolder -> holder.bind(message)
            is OperationViewHolder -> holder.bind(message)
            is PhotoViewHolder -> holder.bind(message)
            is ToolPreparationViewHolder -> holder.bind(message)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            when (holder) {
                is AssistantViewHolder -> {
                    val content = payloads.first() as? String
                    content?.let {
                        holder.updateContent(it)
                        return
                    }
                }
            }
        }
        onBindViewHolder(holder, position)
    }

    inner class UserViewHolder(itemView: View, private val markwon: Markwon) : RecyclerView.ViewHolder(itemView) {
        private val contentText: TextView = itemView.findViewById(R.id.contentText)
        private val roleText: TextView = itemView.findViewById(R.id.roleText)
        private val container: LinearLayout = itemView.findViewById(R.id.userMessageContainer)
        private val context = itemView.context

        fun bind(message: ChatMessage) {
            roleText.text = config.userName
            markwon.setMarkdown(contentText,message.content)

            contentText.setOnLongClickListener {
                it.showBasicPopupMenu(message.uid)
                true
            }

            container.contentDescription = context.ACCESSIBILITY_SPOKEN_BY.format(config.userName, message.content)
        }
    }

    private fun View.showBasicPopupMenu(uid:String) {
        val popup = PopupMenu(context, this)

        popup.menuInflater.inflate(R.menu.user_menu, popup.menu)

        popup.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_edit -> {
                    val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_modify_item, null)
                    val editText = dialogView.findViewById<EditText>(R.id.modifyEditText)
                    editText.setText(uidToContent(uid))

                    AlertDialog.Builder(context)
                        .setCancelable(false)
                        .setTitle(context.MODIFY_CONTENT).setView(dialogView)
                        .setPositiveButton(context.SAVE) { _, _ ->
                            modify(uid,editText.text.toString().trim())
                        }
                        .setNegativeButton(context.CANCEL, null)
                        .show()
                    true
                }
                R.id.action_delete -> {
                    delete(uid)
                    true
                }
                R.id.action_copy -> {
                    if (this is TextView) this.copyToClipboard()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun TextView.copyToClipboard() {
        val clipboard: ClipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("label", text)
        clipboard.setPrimaryClip(clip)
    }

    inner class AssistantViewHolder(itemView: View, private val markwon: Markwon) : RecyclerView.ViewHolder(itemView) {
        private val contentText: TextView = itemView.findViewById(R.id.contentText)
        private val container: LinearLayout = itemView.findViewById(R.id.assistantMessageContainer)
        private val context = itemView.context

        fun bind(message: ChatMessage) {
            if (message.content.isNotEmpty()) {
                markwon.setMarkdown(contentText, message.content)
            } else {
                contentText.text = ""
            }

            if (message.content.isNotEmpty()) {
                contentText.setOnLongClickListener {
                    it.showBasicPopupMenu(message.uid)
                    true
                }
            } else {
                contentText.setOnLongClickListener(null)
            }

            container.contentDescription = context.ACCESSIBILITY_SPOKEN_BY.format(context.DEFAULT_ASSIST_NAME, message.content)
        }
        fun updateContent(content: String) {
            markwon.setMarkdown(contentText, content)
            container.contentDescription = context.ACCESSIBILITY_SPOKEN_BY.format(context.DEFAULT_ASSIST_NAME, content)
        }
    }

    inner class SystemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind() {
        }
    }

    inner class OperationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val contentText: TextView = itemView.findViewById(R.id.contentText)
        private val roleText: TextView = itemView.findViewById(R.id.roleText)
        private var uid: String? = null

        @SuppressLint("SetTextI18n")
        fun bind(message: ChatMessage) {
            val tokens = message.content.split(",", limit = 3)
            uid = message.uid
            roleText.text = when(tokens[0]) {
                "delete" -> itemView.context.DELETE_SUCCESS
                "modify" -> itemView.context.MODIFY_SUCCESS
                else -> itemView.context.UNDO_SUCCESS
            }
            contentText.text = when(tokens[0]) {
                "delete" -> itemView.context.DELETE_INFO.format(uidToContent(tokens[1]).truncate(30))
                "modify" -> itemView.context.MODIFY_INFO.format(uidToContent(tokens[1]).truncate(30),tokens[2].truncate(30))
                else -> itemView.context.UNDO_INFO.format(uidToContent(tokens[1]))
            }

            itemView.setOnLongClickListener {
                it.showPopupMenu()
                true
            }
        }

        private fun View.showPopupMenu() {
            val popup = PopupMenu(context, this)

            popup.menuInflater.inflate(R.menu.undo_menu, popup.menu)

            popup.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.action_edit -> {
                        undo(uid!!)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    inner class ToolViewHolder(itemView: View, private val markwon: Markwon) : RecyclerView.ViewHolder(itemView) {
        private val contentText: TextView = itemView.findViewById(R.id.contentText)
        private val normalToolContainer: ConstraintLayout = itemView.findViewById(R.id.normalToolContainer)
        private val context = itemView.context

        fun bind(message: ChatMessage) {
            markwon.setMarkdown(contentText, message.content)
            contentText.setOnLongClickListener{
                (it as TextView).copyToClipboard();
                true
            }

            normalToolContainer.contentDescription = context.ACCESSIBILITY_UNFOLD_TOOL
            normalToolContainer.setOnClickListener {
                contentText.visibility = if (contentText.visibility == View.VISIBLE) {
                    normalToolContainer.contentDescription = context.ACCESSIBILITY_UNFOLD_TOOL
                    View.GONE
                } else {
                    normalToolContainer.contentDescription = context.ACCESSIBILITY_FOLD_TOOL.format(message.content)
                    View.VISIBLE
                }
            }

            contentText.setOnLongClickListener {
                it.showBasicPopupMenu(message.uid)
                true
            }

        }
    }

    inner class ToolPreparationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val context = itemView.context
        private val button: Button = itemView.findViewById(R.id.toolPreparation)

        fun bind(message: ChatMessage) {
            val matchResult = parseIntent.find(message.content)
            val photoUrl = matchResult?.groupValues?.getOrNull(1) ?: ""
            val arguments = matchResult?.groupValues?.getOrNull(2) ?: ""

            try {
                val json = JSONObject(arguments)
                val title = json.getString("title")
                val ingredients = json.getJSONArray("ingredients")
                val steps = json.getJSONArray("steps")
                val preparationTime = json.getString("preparation_time")
                val cookTime = json.getString("cook_time")
                val complexity = json.getInt("complexity")

                button.setOnClickListener {
                    context.startActivity(Intent(context, PreparationActivity::class.java).apply {
                        Log.i("NEJIWWKR TEST", "OK")
                        putExtra(
                            "prep_data",
                            SteppedDataPack(
                                title,
                                photoUrl,
                                preparationTime,
                                cookTime,
                                complexity,
                                ingredients.toStringList(),
                                steps.toStringList()
                            )
                        )
                    })
                }
                button.text = context.GO_FOR_PREPARATION
            } catch (e: Exception) {
                Log.e("NEJIWWKR TEST", "ERROR ${e.message}")
                Log.e("NEJIWWKR TEST", "CONTENT ${message.content}")
            }
            return

        }
    }

    inner class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val content: ImageView = itemView.findViewById(R.id.imageViewInChat)
        private val container: LinearLayout = itemView.findViewById(R.id.photoMessageContainer)
        private val context = itemView.context

        fun bind(message: ChatMessage) {
            val matchResult = parsePhoto.find(message.content)
            val photoUrl = matchResult?.groupValues?.getOrNull(1) ?: ""

            val bitmap = BitmapFactory.decodeFile(photoUrl)
            content.setImageBitmap(bitmap)


            container.contentDescription = context.ACCESSIBILITY_PHOTO_INTERPRETER.format(matchResult?.groupValues?.getOrNull(2))

            // role -> image path
            // content -> content
        }
    }

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_ASSISTANT = 2
        private const val VIEW_TYPE_SYSTEM = 3
        private const val VIEW_TYPE_TOOL = 4
        private const val VIEW_TYPE_TOOL_PREP = 7
        private const val VIEW_TYPE_OPERATION = 5
        private const val VIEW_TYPE_PHOTO = 6

        val parseIntent = """\[INTENT (.*?)](.*?)\[/INTENT]""".toRegex(RegexOption.DOT_MATCHES_ALL)
        val parsePhoto = """\[IMAGE-50484F544F ([^]]*?)]([^\[]*?)\[/IMAGE-50484F544F]""".toRegex(RegexOption.DOT_MATCHES_ALL)

        object DiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
            override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
                return when {
                    oldItem.role == "system" && newItem.role == "system" -> oldItem.content == newItem.content
                    oldItem.role == "user" && newItem.role == "user" -> oldItem.content == newItem.content
                    oldItem.role == "assistant" && newItem.role == "assistant" -> true
                    oldItem.role == "tool" && newItem.role == "tool" -> oldItem.content == newItem.content
                    oldItem.role == "operation" && newItem.role == "operation" -> oldItem.content == newItem.content
                    else -> false
                }
            }

            override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean = oldItem.content == newItem.content && oldItem.role == newItem.role

            override fun getChangePayload(oldItem: ChatMessage, newItem: ChatMessage): Any? {
                return if (oldItem.role == newItem.role && oldItem.content != newItem.content) {
                    newItem.content
                } else {
                    null
                }
            }
        }
    }
}
