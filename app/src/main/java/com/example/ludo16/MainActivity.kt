package com.example.ludo16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ludo16.ui.Ludo16Theme
import com.example.ludo16.ui.LudoAppRoot
import com.example.ludo16.ui.LudoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val vm: LudoViewModel = viewModel()
            val isDark by vm.isDarkTheme.collectAsState()

            Ludo16Theme(darkTheme = isDark) {
                LudoAppRoot(vm = vm)
            }
        }
    }
}
