package com.example.chatapp.feature.main

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import com.example.chatapp.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController ) {

    val currentUser = FirebaseAuth.getInstance().currentUser
    val start = if (currentUser != null) "home" else "login"

    var startAnimation by remember { mutableStateOf(false) }

    val alphaAnima= animateFloatAsState(
        targetValue = if(startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 3000,
            easing = {
                OvershootInterpolator(2f).getInterpolation(it)
            }
        )
    )
    LaunchedEffect(key1 = true) {
        startAnimation=true
        delay(3000L)
        navController.navigate( start){
            popUpTo("splash_screen") { inclusive = true }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        val img=if(isSystemInDarkTheme()) R.drawable.dark_splash_img else R.drawable.light_splash_img
        Image(
            painter = painterResource( img),
            //if(isSystemInDarkTheme()) R.drawable.img_1 else R.drawable.img),
            contentDescription = "image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
                .alpha(alpha =alphaAnima.value )
        )
    }
}