package com.example.chatapp.data.model

data class User(
    val name: String="",
    val email: String="",
    val status:String="Offline",
    val imageBase64:String?= "",
    val id: String="",
    val playerId:String="",
    val currentChatWith: String=""

)
