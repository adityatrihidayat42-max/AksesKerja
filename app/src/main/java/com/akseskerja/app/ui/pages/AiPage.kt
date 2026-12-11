package com.akseskerja.app.ui.pages

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.ai.LocalAiEngine
import com.akseskerja.app.data.ChatMessage
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.repository.ApplicationRepository
import com.akseskerja.app.repository.ChatRepository
import com.akseskerja.app.repository.JobRepository
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.util.Ui

class AiPage(
    private val activity: Activity,
    private val store: LocalStore
) : MainPage {

    override val view: View =
        LayoutInflater.from(activity).inflate(R.layout.page_ai, null, false)

    private val engine = LocalAiEngine()
    private val chatRepository = ChatRepository(store)
    private val jobRepository = JobRepository(store)
    private val applicationRepository = ApplicationRepository(store)

    private val chatList: ListView = view.findViewById(R.id.chatList)
    private val input: EditText = view.findViewById(R.id.chatInput)
    private val sendButton: ImageButton = view.findViewById(R.id.sendButton)
    private val typingIndicator: TextView = view.findViewById(R.id.typingIndicator)
    private val suggestionsScroll: View = view.findViewById(R.id.suggestionsScroll)

    private val messages = mutableListOf<ChatMessage>()
    private val adapter = ChatAdapter()
    private var waitingForReply = false

    init {
        if (chatRepository.messages().isEmpty()) {
            val greeting = ChatMessage(
                fromUser = false,
                text = engine.greeting(store.profile().name)
            )
            chatRepository.save(listOf(greeting))
        }
        messages.addAll(chatRepository.messages())
        chatList.adapter = adapter
        buildSuggestions()
        scrollToBottom()

        sendButton.contentDescription = "Kirim pesan"
        sendButton.setOnClickListener { send(input.text.toString()) }
        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE) {
                send(input.text.toString())
                true
            } else {
                false
            }
        }
        view.findViewById<View>(R.id.clearChat).setOnClickListener {
            Ui.confirm(
                activity,
                "Hapus riwayat?",
                "Semua percakapan dengan asisten akan dihapus dari perangkat ini.",
                "Hapus"
            ) {
                clearChat()
            }
        }
    }

    override fun onShow() {
        scrollToBottom()
    }

    private fun buildSuggestions() {
        val container = view.findViewById<LinearLayout>(R.id.suggestionsContainer)
        container.removeAllViews()
        engine.suggestions().forEach { suggestion ->
            val chip = Ui.chip(activity, suggestion, false) { send(suggestion) }
            chip.maxLines = 1
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = Ui.dp(activity, 8)
            container.addView(chip, params)
        }
    }

    private fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) {
            Ui.toast(activity, "Tulis pertanyaan terlebih dahulu.")
            return
        }
        if (waitingForReply) {
            Ui.toast(activity, "Tunggu sebentar, asisten sedang menyiapkan jawaban.")
            return
        }
        messages.add(ChatMessage(fromUser = true, text = text))
        input.setText("")
        persist()
        suggestionsScroll.visibility = View.GONE
        typingIndicator.visibility = View.VISIBLE
        waitingForReply = true
        hideKeyboard()

        val delay = if (store.reduceMotion) 200L else 700L
        Handler(Looper.getMainLooper()).postDelayed({
            if (activity.isFinishing || activity.isDestroyed) return@postDelayed
            val reply = engine.respond(
                text,
                store.profile(),
                jobRepository.all,
                applicationRepository.all()
            )
            messages.add(ChatMessage(fromUser = false, text = reply))
            persist()
            typingIndicator.visibility = View.GONE
            waitingForReply = false
        }, delay)
    }

    private fun persist() {
        chatRepository.save(messages)
        adapter.notifyDataSetChanged()
        scrollToBottom()
    }

    private fun clearChat() {
        chatRepository.clear()
        messages.clear()
        val greeting = ChatMessage(
            fromUser = false,
            text = engine.greeting(store.profile().name)
        )
        messages.add(greeting)
        chatRepository.save(messages)
        adapter.notifyDataSetChanged()
        suggestionsScroll.visibility = View.VISIBLE
        typingIndicator.visibility = View.GONE
        waitingForReply = false
        scrollToBottom()
        Ui.toast(activity, "Riwayat percakapan dihapus.")
    }

    private fun scrollToBottom() {
        chatList.post {
            if (messages.isNotEmpty()) {
                chatList.setSelection(messages.size - 1)
            }
        }
    }

    private fun hideKeyboard() {
        val manager = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as? InputMethodManager
        manager?.hideSoftInputFromWindow(input.windowToken, 0)
    }

    private inner class ChatAdapter : BaseAdapter() {

        override fun getCount(): Int = messages.size

        override fun getItem(position: Int): ChatMessage = messages[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getItemViewType(position: Int): Int =
            if (messages[position].fromUser) TYPE_USER else TYPE_AI

        override fun getViewTypeCount(): Int = 2

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val message = messages[position]
            val layout = if (message.fromUser) R.layout.item_chat_user else R.layout.item_chat_ai
            val row = convertView ?: LayoutInflater.from(activity).inflate(layout, parent, false)
            if (message.fromUser) {
                row.findViewById<TextView>(R.id.chatUserText).text = message.text
            } else {
                row.findViewById<TextView>(R.id.chatAiText).text = message.text
            }
            return row
        }
    }

    companion object {
        private const val TYPE_USER = 0
        private const val TYPE_AI = 1
    }
}
