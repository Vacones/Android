package com.example.vacones

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.vacones.Navigation.VaconesNavGraph
import com.example.vacones.presentation.viewmodel.AuthViewModel
import com.example.vacones.ui.theme.VaconesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val auth = ViewModelProvider(this)[AuthViewModel::class.java]
        setContent {
            VaconesTheme {
                VaconesNavGraph(auth)
            }
        }
    }
}
