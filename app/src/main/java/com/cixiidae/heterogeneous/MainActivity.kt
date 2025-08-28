package com.cixiidae.heterogeneous

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.cixiidae.heterogeneous.navigation.NavGraph
import com.cixiidae.heterogeneous.ui.theme.HeterogeneousTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HeterogeneousTheme {
                // Create a NavController to manage app navigation
                val navController = rememberNavController()
                // Set up the navigation graph, which defines all the screens
                NavGraph(navController = navController)
            }
        }
    }
}
