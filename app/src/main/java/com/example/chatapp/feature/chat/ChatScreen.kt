package com.example.chatapp.feature.chat

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.chatapp.R
import com.example.chatapp.utils.Utils.Companion.formatTime
import com.example.chatapp.feature.home.ChatViewModel
import com.example.chatapp.data.model.ChatMessage
import com.example.chatapp.data.model.User
import com.example.chatapp.ui.theme.ReceivedMessageDark
import com.example.chatapp.ui.theme.ReceivedMessageLight
import com.example.chatapp.ui.theme.SentMessageDark
import com.example.chatapp.ui.theme.SentMessageLight
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(otherUserId:String,navController: NavHostController){
    val viewModel: ChatViewModel= hiltViewModel()
    val messages=viewModel.messages
    val currentUser = viewModel.currentUser
    var otherUser by remember { mutableStateOf<User?>(null) }
    var bitmap by remember  { mutableStateOf<Bitmap?>(null) }
    var message by rememberSaveable { mutableStateOf("") }
    val context= LocalContext.current
    val listState= rememberLazyListState()

    LaunchedEffect(key1=currentUser, key2 = otherUser) {
        viewModel.loadCurrentUser()
        if(otherUserId.isNotBlank()) {
            viewModel.loadMessages(context,otherUserId)
            viewModel.updateChatState(otherUserId)
            Firebase.firestore.collection("users")
                .document(otherUserId)
                .addSnapshotListener { snap, e->
                    if(e!=null||snap==null){
                        return@addSnapshotListener
                    }

                    otherUser = snap?.toObject(User::class.java)
                    bitmap=
                        otherUser?.imageBase64?.let { viewModel.base64ToBitmap(it) }
                }
        }

    }
    LaunchedEffect(messages.size) {
        if(messages.isNotEmpty()){
            listState.scrollToItem(messages.lastIndex)
        }
    }
    val insets= WindowInsets.ime
    val imeVisible=insets.getBottom(LocalDensity.current)>0

    LaunchedEffect(imeVisible) {
        if(messages.isNotEmpty()&&imeVisible){
            listState.animateScrollToItem(messages.size-1)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.updateChatState("")
        }
    }

    if(otherUser!=null ) {
        Box( modifier = Modifier.fillMaxSize().imePadding()) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Icon(
                                    Icons.Default.ArrowBack, contentDescription = "back",
                                    modifier = Modifier.size(30.dp),
                                    tint= MaterialTheme.colorScheme.background
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))

                            Image(
                                bitmap = bitmap?.asImageBitmap()
                                    ?: ImageBitmap.imageResource(R.drawable.default_profile) as  ImageBitmap,
                                contentDescription = "profile picture",
                                modifier = Modifier.size(50.dp).clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary , CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween
                            ){
                                Text(
                                    text = otherUser?.name ?: "user",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    color=MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = otherUser?.status ?: "Offline",
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Default,
                                    color=MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                                )
                            }
                        }

                    }
                )

                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    state = listState
                ) {
                    items(messages) { message ->
                        val isFromCurrentUser =
                            message.senderId == currentUser.value?.id
                        ChatBubble(
                            ChatMessage(
                                isFromCurrentUser = isFromCurrentUser,
                                message = message.text,
                                time = formatTime(message.time)
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                        .padding(  5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                      TextField(
                        value = message,
                        onValueChange = {
                            message = it
                        },
                       placeholder = {
                            Text("Enter Message" )
                        },
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(MaterialTheme.colorScheme.secondary),
                          colors= TextFieldDefaults.colors(
                              focusedIndicatorColor = Color.Transparent,
                              unfocusedIndicatorColor = Color.Transparent
                          )
                    )
                    IconButton(
                        onClick = {
                            //send message if not empty
                            if (message.isNotBlank()) {
                                viewModel.sendMessages(
                                    context,
                                    otherUserId,
                                    otherUser?.playerId.toString(),
                                    currentUser.value?.id.toString(),
                                    currentUser.value?.name.toString(),
                                    message
                                )
                                message = ""
                            }
                        },
                        modifier = Modifier.background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(size = 30.dp)
                        )
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "send",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }


            }
        }


    }else{
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ){
            CircularProgressIndicator()
        }
    }
}
@Composable
fun ChatBubble(message: ChatMessage) {

    val materialTheme= MaterialTheme.colorScheme
    val sentMessageColor= if(isSystemInDarkTheme()) SentMessageDark.copy(alpha = 0.6f) else SentMessageLight.copy(alpha = 0.55f)
    val receivedMessageColor= if(isSystemInDarkTheme()) ReceivedMessageDark.copy(alpha = 0.6f) else ReceivedMessageLight.copy(alpha = 0.55f)

    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = if (message.isFromCurrentUser) Arrangement.End else Arrangement.Start
    ) {
    Column(
        modifier = Modifier.padding(8.dp).background(
            color = if (message.isFromCurrentUser)  sentMessageColor
                else receivedMessageColor,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomEnd = if (message.isFromCurrentUser) 0.dp else 18.dp,
                bottomStart = if (message.isFromCurrentUser) 18.dp else 0.dp
            )
        )
            .widthIn(min=80.dp,max=280.dp)
            .wrapContentWidth()

    ) {
            Text(
                text = message.message,
                color = materialTheme.onBackground.copy(alpha = 0.9f),
                fontSize = 22.sp,
                modifier = Modifier.padding(top = 5.dp, start = 5.dp,end=5.dp) ,//.defaultMinSize(150.dp) ,
                maxLines = 10
            )
        Text(
            text = message.time,
            color = materialTheme.onBackground.copy(alpha = 0.6f),
            fontSize = 10.sp,
            modifier = Modifier.padding(top=1.dp, end = 2.dp).align(Alignment.End),
            maxLines = 10
        )
        }
    }
}
