package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.uicontroller.TernakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKuTheme(){
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TernakApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}