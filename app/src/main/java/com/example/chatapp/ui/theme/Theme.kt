package com.example.chatapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext



private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0B93F6),
    background = BackgroundLight,
    onBackground = TextPrimaryLight,

    surface = BottomBarLight,
    onSurface = TextPrimaryLight,

    secondary = TopBarLight,
    onSecondary = TextPrimaryLight,

    surfaceVariant = Color(0xFFC5ECC2),
    onSurfaceVariant = ReceivedMessageLight,

    tertiary = IconColorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0B93F6),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,

    surface = BottomBarDark,
    onSurface = TextPrimaryDark,

    secondary = TopBarDark,
    onSecondary = TextPrimaryDark,

    surfaceVariant = SentMessageDark,
    onSurfaceVariant = ReceivedMessageDark,
    //primary = SendButtonDark,
    //secondary = TopBarDark,
    //background = Color(0xFF121212),
    //surface = BottomBarDark,
    //surfaceVariant = SentMessageDark,
    //onSurfaceVariant = ReceivedMessageDark,
    //onBackground = Color.White,
    tertiary = IconColorDark
)


@Composable
fun ChatAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }


    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}