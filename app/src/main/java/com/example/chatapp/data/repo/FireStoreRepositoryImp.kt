package com.example.chatapp.data.repo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.chatapp.R
import com.example.chatapp.data.model.Message
import com.example.chatapp.data.model.RecentChats
import com.example.chatapp.data.model.User
import com.example.chatapp.utils.Utils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.onesignal.OneSignal
import org.json.JSONArray
import org.json.JSONObject

class FireStoreRepositoryImp {

    private val collection = Firebase.firestore.collection("users")

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    fun getUsers(onResult: (List<User>) -> Unit) {
        collection
            .addSnapshotListener { snapShot, e ->
                if (e != null || snapShot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }

                val users = snapShot?.documents?.mapNotNull {
                    it.toObject(User::class.java)
                }?.filter { it.id!=currentUserId } ?: emptyList()
                onResult(users)
            }
    }

    fun getAllChatList(senderId:String,onResult:(List<RecentChats>)->Unit){
       // val chatId = getChatId(senderId, receiverId)

        Firebase.firestore
            .collection("RecentChats")
            .document(senderId)
            .collection("chats")
            .orderBy("time", Query.Direction.DESCENDING)
            .addSnapshotListener { snapShot, e ->
                if (e != null || snapShot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }

                val chatList = snapShot?.documents?.mapNotNull {
                    it.toObject(RecentChats::class.java)
                } ?: emptyList()
                onResult(chatList)
            }

    }
    fun updateUserChats(
        senderId: String,
        receiverId: String,
        lastMessage: String,
        senderName: String,
        time: Long,
    ) {

        Firebase.firestore.collection("users")
            .document(receiverId)
            .get()
            .addOnSuccessListener { doc ->
                if(!doc.exists()){
                    return@addOnSuccessListener
                }
                val friendName = doc.getString("name") ?: ""
                val friendImage = doc.getString("imageBase64") ?: ""
                val friendState = doc.getString("status") ?: "Offline"
                val recentChats = RecentChats(
                    friendId = receiverId,
                    friendImage = friendImage,
                    time = time,
                    name = friendName,
                    message = lastMessage,
                    senderName = senderName,
                    status = friendState,
                )

                Firebase.firestore.collection("RecentChats")
                    .document(senderId)
                    .collection("chats")
                    .document(receiverId)
                    .set(recentChats)
                    .addOnSuccessListener { }

                    .addOnFailureListener { }
            }
    }


    fun getCurrentUser(onResult: (User?) -> Unit) {
        if (currentUserId == null) {
            onResult(null)
            return
        }

        collection.document(currentUserId)
            .addSnapshotListener { snapshot, _ ->
                val user = snapshot?.toObject(User::class.java)
                onResult(user)
            }

    }

    fun sendMessage(
        context: Context,
        receiverId: String,
        receiverPlayerId: String,
        senderId: String,
        senderName: String,
        text: String,
        onResult: (Boolean) -> Unit
    ) {

        val chatId = Utils.Companion.getChatId(senderId, receiverId)

        val message = Message(
            senderId = senderId,
            receivedId = receiverId,
            receiverPlayerId = receiverPlayerId,
            text = text,
            time = System.currentTimeMillis()
        )

        Firebase.firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message)
            .addOnSuccessListener {
                onResult(true)

                Toast.makeText(context, "from $senderId to $receiverId", Toast.LENGTH_SHORT).show()

                        updateUserChats(
                            senderId = senderId,
                            receiverId = receiverId,
                            senderName=senderName,
                            lastMessage = text,
                            time=  message.time,
                        )
                        updateUserChats(
                            senderId = receiverId,
                            receiverId = senderId,
                            senderName=senderName,
                            lastMessage = text,
                            time=  message.time,
                        )


                       // val currentChatWith = doc.getString("currentChatWith")
                        //if(currentChatWith!=senderId){ }
//                        if(senderId!=currentUserId) {
//                            sendOneSignalNotification(
//                                context = context,
//                                receiverPlayerId = receiverPlayerId,
//                                senderName = senderName,
//                                messageText = text,
//                                false
//                            )
//                            Log.d("OneSignal", "✅ Notification sent2$receiverPlayerId")
//                        }


                    }

                    .addOnFailureListener { onResult(false) }
            }

        fun listenForMessages(
            context: Context,
            otherUserId: String,
            onMessages: (List<Message>) -> Unit
        ) {
            val senderId = currentUserId ?: return
            val chatId = Utils.Companion.getChatId(senderId, otherUserId)

            Firebase.firestore.collection("chats")
                .document(chatId)
                .collection("messages")
                .orderBy("time", Query.Direction.ASCENDING)
                .addSnapshotListener { snapShot, e ->
                    if (e != null || snapShot == null) {
                        onMessages(emptyList())
                        return@addSnapshotListener
                    }

                    for (docChange in snapShot.documentChanges) {
                        if (docChange.type == DocumentChange.Type.ADDED) {
                            val message = docChange.document.toObject(Message::class.java)
                            if (message.senderId != currentUserId) {

                            }
                            //showLocalNotification(message,context)
                        }
                    }

                    val messages = snapShot?.documents?.mapNotNull {
                        it.toObject(Message::class.java)
                    } ?: emptyList()
                    onMessages(messages)

                }

        }


        fun showLocalNotification(message: Message, context: Context) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val channelId = "chat_notifications"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId, "Chat Notifications",
                    NotificationManager.IMPORTANCE_HIGH
                )
                notificationManager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setContentTitle("New message")
                .setContentText(message.text)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        }

        fun logOut() {
            FirebaseAuth.getInstance().signOut()
        }

        fun updateUser(uid: String, updates: Map<String, Any>, onResult: (Boolean) -> Unit) {
            collection.document(uid)
                .update(updates)
                .addOnSuccessListener { onResult(true) }
                .addOnFailureListener { onResult(false) }
        }

        fun setPlayerId(uid: String?) {
            if (uid == null) return
//            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
//                updateUser(uid, mapOf("token" to token)) { success ->
//
//                }
//            }
            val playerId= OneSignal.User.pushSubscription.id
            if(playerId!=null){
               updateUser(uid,mapOf("playerId" to playerId)){}
            }

        }

        fun setStatus(status: String) {
            if (currentUserId == null) return
            updateUser(currentUserId, mapOf("status" to status)) { success ->

            }
        }

        fun updateChatScreenState(id: String) {
            if (currentUserId == null) return
            updateUser(currentUserId, mapOf("currentChatWith" to id)) {}
        }

}