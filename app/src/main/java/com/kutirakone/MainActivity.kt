package com.kutirakone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.kutirakone.data.repo.KutiraRepository
import com.kutirakone.ui.navigation.NavGraph
import com.kutirakone.ui.theme.KutiraKoneTheme
import com.kutirakone.viewmodel.MainViewModel
import com.kutirakone.viewmodel.RequestViewModel
import com.kutirakone.viewmodel.ScrapViewModel
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            Log.e("MainActivity", "Firebase initialization failed", e)
        }
        
        val repository = KutiraRepository()
        val mainViewModel = MainViewModel(repository)
        val scrapViewModel = ScrapViewModel(repository)
        val requestViewModel = RequestViewModel(repository)
        
        // Seed dummy data for demo
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repository.addDummyData()
            } catch (e: Exception) {
                Log.e("MainActivity", "Dummy data seeding failed", e)
            }
        }

        setContent {
            KutiraKoneTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        mainViewModel = mainViewModel,
                        scrapViewModel = scrapViewModel,
                        requestViewModel = requestViewModel
                    )
                }
            }
        }
    }
}
