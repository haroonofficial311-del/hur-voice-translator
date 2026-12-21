package com.hur.translator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hur.translator.core.History
import com.hur.translator.ui.HurApp
import com.hur.translator.ui.HurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        History.load(this)
        enableEdgeToEdge()
        setContent { HurTheme { HurApp() } }
    }
}
