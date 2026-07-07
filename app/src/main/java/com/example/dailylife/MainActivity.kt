package com.example.dailylife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.dailylife.ui.navigation.MainNavGraph
import com.example.dailylife.ui.theme.DailyLifeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyLifeTheme {
                MainNavGraph()
            }
        }
    }
}
