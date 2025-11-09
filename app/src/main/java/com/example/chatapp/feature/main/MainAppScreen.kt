package com.example.chatapp.feature.main

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chatapp.feature.chat.ChatScreen
import com.example.chatapp.feature.profile.ProfileScreen
import com.example.chatapp.feature.auth.signin.SignInScreen
import com.example.chatapp.feature.auth.signup.SignUpScreen
import com.example.chatapp.feature.home.HomeScreen

@Composable
fun MainApp( ) {
    //Surface(modifier = Modifier.fillMaxSize().padding( )  ) {
        val navController = rememberNavController()


       // Box(modifier = Modifier.fillMaxSize().imePadding()) {
            NavHost(
                navController = navController,
                startDestination =  "splash_screen"
            ) {
            composable("splash_screen"){
                SplashScreen(navController)
            }
                composable("login") {
                    SignInScreen(navController)
                }
                composable("signup") {
                    SignUpScreen(navController)
                }
                composable("home") {
                    HomeScreen(navController)
                }
                composable("profile") {
                    ProfileScreen(navController)
                }
                composable(
                    "chat_screen/{userId}",
                    arguments = listOf(
                        navArgument("userId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getString("userId") ?: ""
                    if (userId.isNotBlank())
                        ChatScreen(userId, navController)
                    else return@composable
                }
          //  }
       // }
    }
}