package com.example.chatapp.utils

import android.content.Context
import android.util.Log
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.google.auth.oauth2.GoogleCredentials
import org.json.JSONObject
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Utils {
    companion object{
        fun getTime():String{
            val formatter= SimpleDateFormat("HH:mm a")
            val date: Date = Date(System.currentTimeMillis())
            val stringDate=formatter.format(date)
            return stringDate
        }
        fun formatTime(timestamp: Long): String {
            val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
            return formatter.format(Date(timestamp))
        }
        fun getChatId(user1:String,user2:String):String{
            return if(user1<user2) "${user1}_${user2}" else "${user2}_$user1"
        }



        fun sendNotification(
            context: Context,
            receiverToken: String,
            senderName: String,
            messageText: String
        ) {
            try {
                val stream: InputStream = context.resources.openRawResource(
                    context.resources.getIdentifier("service_account", "raw", context.packageName)
                )

                val credentials = GoogleCredentials.fromStream(stream)
                    .createScoped(listOf("https://www.googleapis.com/auth/firebase.messaging"))
                credentials.refreshIfExpired()
                val accessToken = credentials.accessToken.tokenValue

                val url = "https://fcm.googleapis.com/v1/projects/chat-app-2b6d4/messages:send"

                val message = JSONObject()
                val notification = JSONObject()
                notification.put("title", senderName)
                notification.put("body", messageText)

                val messageObj = JSONObject()
                messageObj.put("token", receiverToken)
                messageObj.put("notification", notification)

                message.put("message", messageObj)

                val request = object : JsonObjectRequest(
                    Method.POST, url, message,
                    { Log.d("FCM", "✅ Notification sent") },
                    { error -> Log.e("FCM", "❌ Error: ${error.message}") }
                ) {
                    override fun getHeaders(): MutableMap<String, String> {
                        val headers = HashMap<String, String>()
                        headers["Content-Type"] = "application/json"
                        headers["Authorization"] = "Bearer $accessToken"
                        return headers
                    }
                }

                Volley.newRequestQueue(context).add(request)

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("FCM", "❌ Error: notification not sent")
            }
        }










//        fun uploadImageToFirebase(bitmap: Bitmap, onResult:(String?)->Unit){
//            val storageRef= FirebaseStorage
//                .getInstance("gs://chat-app-2b6d4.appspot.com").reference
//            val imageRef=storageRef.child("images/${UUID.randomUUID()}.jpg")
//            val baos= ByteArrayOutputStream()
//            bitmap.compress(Bitmap.CompressFormat.JPEG,100,baos)
//            val imageData=baos.toByteArray()
//            val uploadTask=imageRef.putBytes(imageData)
//            uploadTask.addOnSuccessListener {
//                imageRef.downloadUrl.addOnSuccessListener { uri ->
//                    Log.d("upload", "uploadImageToFirebase:done $uri ")
//                    onResult(uri.toString())
//                }.addOnFailureListener {
//                    Log.e( "upload", "uploadImageToFirebase: failed",it )
//                    onResult(null)
//                }
//            }.addOnFailureListener {
//                Log.e( "upload", "uploadImageToFirebase: failed",it )
//                onResult(null)
//            }
//        }
    }
}