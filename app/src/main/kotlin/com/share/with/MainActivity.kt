package com.share.with

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.share.with.state.AppState
import com.share.with.ui.AppUI
import com.share.with.ui.theme.ShareWithTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize global crash handler
        GlobalExceptionHandler.initialize(this)

        // Initialize AppState and load settings
        AppState.initialize(this)

        setContent {
            ShareWithTheme {
                AppUI()
            }
        }
    }
}
