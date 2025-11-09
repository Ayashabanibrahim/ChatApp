package com.example.chatapp.data.model

data class RecentChats(
    val friendId: String="",
    val friendImage:String="",
    val name:String="",
    val time:Long=System.currentTimeMillis(),
    val message:String="",
    val senderName:String="",
    val status:String =""
)
