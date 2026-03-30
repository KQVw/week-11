package com.example.week11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.week11.ui.soccer.SoccerManagementScreen
import com.example.week11.ui.theme.Week11Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Week11Theme {
                SoccerManagementScreen()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SoccerManagementPreview() {
    Week11Theme {
        SoccerManagementScreen()
    }
}
