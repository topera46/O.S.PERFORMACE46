package br.com.osstore.performace46

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.com.osstore.performace46.ui.OSPerformanceApp
import br.com.osstore.performace46.ui.theme.OSPerformanceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OSPerformanceTheme {
                OSPerformanceApp()
            }
        }
    }
}
