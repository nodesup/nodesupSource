package com.museum.xrguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.museum.xrguide.ui.MuseumGuideApp
import com.museum.xrguide.ui.theme.MuseumXRGuideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MuseumXRGuideTheme {
                MuseumGuideApp()
            }
        }
    }
}
