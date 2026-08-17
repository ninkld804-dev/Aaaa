package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.TankCraftApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TankCraftViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TankCraftViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TankCraftApp(viewModel = viewModel)
            }
        }
    }
}

