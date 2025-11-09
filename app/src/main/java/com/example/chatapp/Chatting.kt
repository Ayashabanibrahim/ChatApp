package com.example.chatapp

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.chatapp.data.repo.FireStoreRepositoryImp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltAndroidApp
class Chatting: Application() {
    private   val  repo by lazy{ FireStoreRepositoryImp() }
    private val auth by lazy { FirebaseAuth.getInstance()}
    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)
        ProcessLifecycleOwner.Companion.get().lifecycle.addObserver(object:
            DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                super.onStart(owner)
                if(auth.currentUser!=null)
                    repo.setStatus("Online")
            }

            override fun onStop(owner: LifecycleOwner) {
                super.onStop(owner)
                if(auth.currentUser!=null)
                    repo.setStatus("Offline")
            }
        })

        // Enable verbose logging for debugging (remove in production)
        OneSignal.Debug.logLevel = LogLevel.VERBOSE
        // Initialize with your OneSignal App ID
        OneSignal.initWithContext(this, "3f8898e6-6a36-454a-9c4a-751d135380ab")
        // Use this method to prompt for push notifications.
        // We recommend removing this method after testing and instead use In-App Messages to prompt for notification permission.
        CoroutineScope(Dispatchers.IO).launch {
            OneSignal.Notifications.requestPermission(true)
        }
    }



}