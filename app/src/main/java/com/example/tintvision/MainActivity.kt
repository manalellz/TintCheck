package com.example.tintvision

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.tintvision.ui.navigation.NavGraph
import com.example.tintvision.ui.theme.Background
import com.example.tintvision.ui.theme.AppAppearance
import com.example.tintvision.ui.theme.TintVisionTheme
import com.example.tintvision.ui.preferences.AppLocale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppAppearance.load(this)
        enableEdgeToEdge()
        setContent {
            TintVisionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    NavGraph()
                }
            }
        }
    }
}