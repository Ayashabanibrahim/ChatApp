package com.example.chatapp.data.model

data class Message(
    val senderId: String ="",
    val receivedId: String ="",
    val receiverPlayerId: String ="",
    val text: String ="",
    val time: Long = System.currentTimeMillis(),

)
