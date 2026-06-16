package com.carhire.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carhire.app.ui.navigation.CarHireNavGraph
import com.carhire.app.ui.theme.CarHireTheme
import com.carhire.app.ui.theme.ConfigureSystemBars
import com.carhire.app.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarHireApp()
        }
    }
}

@Composable
fun CarHireApp(appViewModel: AppViewModel = viewModel()) {
    CarHireTheme(
        darkTheme = appViewModel.isDarkMode,
        useDarkThemeOverride = true
    ) {
        ConfigureSystemBars(darkTheme = appViewModel.isDarkMode)
        Surface(modifier = Modifier.fillMaxSize()) {
            CarHireNavGraph(appViewModel = appViewModel)
        }
    }
}
