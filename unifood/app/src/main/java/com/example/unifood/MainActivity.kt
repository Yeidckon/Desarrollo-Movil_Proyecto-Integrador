package com.example.unifood

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.unifood.ui.theme.UnifoodTheme
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = "UniFood-UAS/1.0 (contact: unifood.app)"
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().osmdroidTileCache = cacheDir
        enableEdgeToEdge()
        setContent {
            UnifoodTheme(dynamicColor = false) {
                HomeScreen()
            }
        }
    }
}
