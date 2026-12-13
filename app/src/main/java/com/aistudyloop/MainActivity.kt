package com.aistudyloop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudyloop.ui.App
import com.aistudyloop.ui.theme.StudyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Transparent system bars whose icons follow the system light/dark mode, matching
        // StudyTheme. Content insets are applied once by the screens (safeDrawingPadding in App).
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { StudyTheme { App() } }
    }
}
