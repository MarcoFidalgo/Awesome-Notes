package com.marcofidalgo.awesomenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.marcofidalgo.awesomenotes.navigation.NavigationRoot
import com.marcofidalgo.awesomenotes.ui.theme.AwesomeNotesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AwesomeNotesTheme {
                NavigationRoot(modifier = Modifier.fillMaxSize())
            }
        }
    }
}