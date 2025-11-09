package com.example.chatapp.feature.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.chatapp.data.model.Message
import com.example.chatapp.data.model.RecentChats
import com.example.chatapp.data.model.User
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import java.io.ByteArrayOutputStream

@HiltViewModel
class ChatViewModel @Inject constructor(): ViewModel() {

     val repo= FireStoreRepositoryImp()

     private val _users = mutableStateListOf< User>()
     val users:List<User> = _users
     private val _recentChats = mutableStateListOf< RecentChats>()
     val recentChats:List<RecentChats> = _recentChats

     private val _currentUser = mutableStateOf<User?>(null)
       val currentUser: State<User?> = _currentUser

//     var tempImage by mutableStateOf<Bitmap?>(null)
//          private set
//     fun setTempImage(bitmap: Bitmap){
//          tempImage=bitmap
//     }
//     private val _selectedUser = mutableStateOf<User?>(null)
//     val selectedUser: State<User?> = _currentUser

     private val _messages = mutableStateListOf<Message>()
     val messages: List<Message> = _messages


     init {
          loadUsers()
          loadCurrentUser()

     }
     fun loadUsers(){
          repo.getUsers {  list->
               _users.clear()
               _users.addAll(list)
          }
     }
     fun loadCurrentUser(){
          repo.getCurrentUser { user->
               if(user!=null) {
                    _currentUser.value = user
                    Log.d( "load", "loadCurrentUser: user is  not null")
               }
               else
                    Log.d( "load", "loadCurrentUser: user is null")
          }
     }
     fun loadMessages(context:Context,otherUserId:String){
          repo.listenForMessages(context,otherUserId){list->
               _messages.clear()
               _messages.addAll(list)
          }
     }
     fun sendMessages(context: Context, receiverId:String, receiverPlayerId:String, senderId:String, senderName:String, message:String){
          repo.sendMessage(
               context,
               receiverId,
               receiverPlayerId,
               senderId,
               senderName,
               message
          ){success->
               //toast
          }
     }

     fun getAllChats(senderId:String){
          repo.getAllChatList(
               senderId = senderId,
               onResult={list->
                    _recentChats.clear()
                    _recentChats.addAll(list)

               }
          )
     }
     fun updateChatState(id:String){
          repo.updateChatScreenState(id)
     }

     fun logOut(){
          repo.logOut()
     }
     private fun bitmapToBase64(bitmap: Bitmap): String {
          val byteArrayOutputStream = ByteArrayOutputStream()
          bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
          val bytes = byteArrayOutputStream.toByteArray()
          return Base64.encodeToString(bytes, Base64.DEFAULT)
     }

     // 🔹 تحويل Base64 إلى Bitmap (للعرض)
     fun base64ToBitmap(base64String: String): Bitmap? {
          return try {
               val bytes = Base64.decode(base64String, Base64.DEFAULT)
               BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          } catch (e: Exception) {
               null
          }
     }

     fun updateCurrentUser(name: String, bitmap: Bitmap?) {
          val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

          val updates = if (bitmap != null) {
               val imageString = bitmapToBase64(bitmap)

               Log.d( "upload", "updateCurrentUser: bitmap not null  ")
               mapOf("name" to name, "imageBase64" to imageString)
          } else {
               Log.d( "upload", "updateCurrentUser: bitmap is  null   ")
               mapOf("name" to name)
          }

          repo.updateUser(uid, updates) { success ->
               if (success) {
                  // loadCurrentUser()
                    Log.d( "upload", "updateCurrentUser: done ")
               }else{
                    Log.e( "upload", "updateCurrentUser:failed ", )
               }
          }
     }
//     fun updateCurrentUser(name:String, bitmap: Bitmap?){
//          val uid= FirebaseAuth.getInstance().currentUser?.uid?:return
//           if(bitmap!=null){
//                uploadImageToFirebase(bitmap){imageUri->
//                     if(imageUri!=null){
//                          val updates=
//                               mapOf("name" to name,"imageUri" to imageUri)
//                          updateUserInFirestore(uid,updates)
//
//                     }else{
//                          val updates=
//                               mapOf("name" to name)
//                          updateUserInFirestore(uid,updates)
//                     }
//                }
//           }
//
//     }

     private fun updateUserInFirestore(uid:String,updates:Map<String,Any>){
          repo.updateUser(uid,updates){success->
               if(success){
                    _currentUser.value= (updates["imageUri"] as? String?: _currentUser.value?.imageBase64)?.let {
                        _currentUser.value?.copy(
                            name = updates["name"] as String,
                            imageBase64 =  it
                        )
                    }
                   // Toast.makeText(context, "Changes are saved successfully", Toast.LENGTH_SHORT).show()
               }else{
                    //Toast.makeText(context, "Failed to Save Changes", Toast.LENGTH_SHORT).show()
               }
          }
     }




}