package com.example.carnetdedpenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.carnetdedpenses.ui.screen.BudgetScreen
import com.example.carnetdedpenses.ui.theme.CarnetDeDépensesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarnetDeDépensesTheme {
                BudgetScreen()
            }
        }
    }
}