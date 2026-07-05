package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TtsDatabase
import com.example.data.TtsRepository
import com.example.ui.TtsScreen
import com.example.ui.TtsViewModel
import com.example.ui.TtsViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val database = TtsDatabase.getDatabase(applicationContext)
        val repository = TtsRepository(database.ttsDao())
        val viewModel: TtsViewModel = viewModel(
          factory = TtsViewModelFactory(application, repository)
        )

        TtsScreen(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
