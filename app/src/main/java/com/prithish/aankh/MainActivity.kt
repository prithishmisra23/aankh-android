package com.prithish.aankh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.prithish.aankh.navigation.AankhNavHost
import com.prithish.aankh.ui.theme.AankhTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AankhTheme {
                AankhNavHost()
            }
        }
    }
}
