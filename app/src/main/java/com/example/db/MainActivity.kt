package com.example.db

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.db.ui.theme.DBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.getDatabase(this).workoutDao()

        enableEdgeToEdge()
        setContent {
            DBTheme {
                WorkoutDiaryScreen(dao = dao)
            }
        }
    }
}
