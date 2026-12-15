package com.lisss79.smt2.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.lisss79.smt2.presentation.screens.MainScreen
import com.lisss79.smt2.presentation.theme.SpeechmaticsTranscription2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpeechmaticsTranscription2Theme {
                MainScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
