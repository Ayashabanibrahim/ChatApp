package com.example.chatapp.feature.home

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.chatapp.R
import com.example.chatapp.utils.Utils.Companion.formatTime
import com.example.chatapp.data.model.RecentChats
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SuspiciousIndentation")
@Composable
fun HomeScreen(navController: NavHostController) {
    val viewModel: ChatViewModel= hiltViewModel()
    val users=viewModel.users
    val currentUser = viewModel.currentUser
    val recentChats = viewModel.recentChats
    var bitmap by remember  { mutableStateOf<Bitmap?>(null) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val lifeCycleOwner= LocalLifecycleOwner.current
    val  repo=FireStoreRepositoryImp()
    val auth= FirebaseAuth.getInstance()

    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
    }
    LaunchedEffect(currentUser.value?.id) {

        val userId=currentUser.value?.id
        if(userId!=null) {
            userId?.let { viewModel.getAllChats(it) }
            currentUser.value?.imageBase64?.let { bitmap = viewModel.base64ToBitmap(it) }
        }
    }



if(currentUser!=null){//&&(bitmap!=null||currentUser.value?.imageBase64?.let { viewModel.base64ToBitmap(it) }!=null)) {
    Scaffold(
        topBar = {
            TopAppBar(

                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.logOut()
                            if(auth.currentUser!=null)
                              repo.setStatus("Offline")
                            navController.popBackStack()
                            navController.navigate("login")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                        contentDescription = null,
                            tint= MaterialTheme.colorScheme.background
                    )

                    }

                },
                title = {
                    Text(
                        text = "Chat App",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier,
                        color= MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                    )
                },
                actions = {
                    val profileBitmab=
                        currentUser.value?.imageBase64?.let { viewModel.base64ToBitmap(it) } ?:bitmap

                    Image(
                        bitmap =  profileBitmab?.asImageBitmap()
                            ?:ImageBitmap.imageResource(R.drawable.default_profile)  ,
                        contentDescription = "profile picture",
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable {
                                navController.navigate("profile")
                            },
                        contentScale = ContentScale.Crop
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            )
        }
    ) { paddingValues ->


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                items(users) { user ->
                    UserItem(
                        name = user.name,
                        state=user.status?:"Offline",
                        bitmap = user?.imageBase64?.let { viewModel.base64ToBitmap(it) } as Bitmap
                    ) {
                        // viewModel.setSelectedUser(user.second)
                        navController.navigate("chat_screen/${user.id}")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .padding(16.dp)
                    .background(color = Color.Green)
            ) {
                items(recentChats){
                    RecentChatsItem(
                        image=it?.friendImage?.let { viewModel.base64ToBitmap(it) } as Bitmap,
                        recentChat = it
                    ){
                        navController.navigate("chat_screen/${it.friendId}")
                    }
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
fun RecentChatsItem(recentChat: RecentChats, image: Bitmap?,StartChating: () -> Unit) {


    Row (
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 10.dp, horizontal = 5.dp)
            .clickable {
                StartChating()
            }
            ,
        verticalAlignment = Alignment.CenterVertically,
    ){
        Box(
            contentAlignment = Alignment.BottomEnd
        ) {

                Image(
                    bitmap = image?.asImageBitmap()?:
                    ImageBitmap.imageResource(R.drawable.default_profile),
                    contentDescription = "profile picture",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable {
                            //chat
                        },
                    contentScale = ContentScale.Crop
                )

            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .padding(0.5.dp)
                    .background(
                        color = if (recentChat.status == "Online") Color.Green else Color.Gray,
                        CircleShape
                    )
                    .offset(x = 0.5.dp, y = 0.5.dp)
                    ,
                contentAlignment = Alignment.BottomEnd
            ) {}

        }

        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
             Row(
                 modifier = Modifier.fillMaxWidth(),
                 horizontalArrangement = Arrangement.SpaceBetween
             ) {
                 Text(
                     text=recentChat.name,
                     fontFamily = FontFamily.Cursive,
                     textAlign = TextAlign.Center,
                     fontSize = 24.sp,
                     fontWeight = FontWeight.SemiBold
                 )
                 Text(
                     text=formatTime(recentChat.time),
                     fontFamily = FontFamily.Default,
                     textAlign = TextAlign.Center,
                     fontSize = 12.sp,
                 )
             }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text=recentChat.message,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontFamily = FontFamily.Default,
                textAlign = TextAlign.Center,
                fontSize = 18.sp
            )
        }

    }
}


@Composable
fun UserItem(name: String, bitmap: Bitmap?, state: String, StartChating: () -> Unit) {


    Column(
        modifier = Modifier
            .padding(4.dp)
            .clickable {
                //chat screen
                StartChating()
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
           contentAlignment = Alignment.BottomEnd
        ){

         Image(
             //bitmap?.asImageBitmap()?:
            bitmap =  bitmap?.asImageBitmap()?:ImageBitmap.imageResource(R.drawable.default_profile) ,
            contentDescription = "profile picture",
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable {
                    //chat
                },
            contentScale = ContentScale.Crop
        )


                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(
                            color = if (state == "Online") Color.Green else Color.Gray, CircleShape
                        )
                        .offset(x = 0.5.dp, y = 0.5.dp)
                        .padding(0.5.dp),
                    contentAlignment = Alignment.BottomEnd
                ){}


    }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text=name,
            fontFamily = FontFamily.Cursive,
            textAlign = TextAlign.Center
        )
}

}