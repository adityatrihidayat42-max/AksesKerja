package com.akseskerja.app.repository

import com.akseskerja.app.data.ChatMessage
import com.akseskerja.app.data.JsonCodec
import com.akseskerja.app.data.LocalStore

class ChatRepository(private val store: LocalStore) {

    fun messages(): List<ChatMessage> = JsonCodec.chatFromJson(store.chatRaw)

    fun save(messages: List<ChatMessage>) {
        val trimmed = if (messages.size > MAX_MESSAGES) {
            messages.takeLast(MAX_MESSAGES)
        } else {
            messages
        }
        store.chatRaw = JsonCodec.chatToJson(trimmed)
    }

    fun add(message: ChatMessage): List<ChatMessage> {
        val updated = messages().toMutableList()
        updated.add(message)
        save(updated)
        return updated
    }

    fun clear() {
        store.chatRaw = ""
    }

    companion object {
        private const val MAX_MESSAGES = 60
    }
}
