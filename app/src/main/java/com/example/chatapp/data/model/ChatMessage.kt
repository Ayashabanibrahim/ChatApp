package com.example.chatapp.data.model

data class ChatMessage(
    val message: String,
    val isFromCurrentUser: Boolean,
    val time: String
)
