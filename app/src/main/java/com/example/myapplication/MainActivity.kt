package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.WaterRepository
import com.example.myapplication.ui.compose.WaterApp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.WaterViewModel
import com.example.myapplication.ui.viewmodel.WaterViewModelFactory

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { WaterRepository(database.waterIntakeDao()) }
    private val viewModel: WaterViewModel by viewModels {
        WaterViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                WaterApp(viewModel = viewModel)
            }
        }
    }
}
