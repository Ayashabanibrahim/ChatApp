package com.example.chatapp.feature.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.example.chatapp.ui.theme.ChatAppTheme
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private   var  repo= FireStoreRepositoryImp()
    private val auth= FirebaseAuth.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            WindowCompat.setDecorFitsSystemWindows(window,false)
            ChatAppTheme {
                Surface(modifier = Modifier.Companion.fillMaxSize()) {
                    MainApp()
                }
            }
        }
    }

  //  @SuppressLint("SuspiciousIndentation")
//    override fun onResume() {
//        super.onResume()
//        if(auth.currentUser!=null)
//        repo.setStatus("Online")
//    }
//    override fun onStart() {
//        super.onStart()
//        if(auth.currentUser!=null)
//        repo.setStatus("Online")
//    }

//    override fun onPause() {
//        super.onPause()
//        if(auth.currentUser!=null)
//        repo.setStatus("Offline")
//    }

//    override fun onStop() {
//        super.onStop()
//        if(auth.currentUser!=null)
//            repo.setStatus("Offline")
//    }
    override fun onDestroy() {
        super.onDestroy()
    if(auth.currentUser!=null)
           repo.setStatus("Offline")
    }
}