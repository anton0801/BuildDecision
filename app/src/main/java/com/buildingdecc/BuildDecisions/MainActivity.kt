package com.buildingdecc.BuildDecisions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.buildingdecc.BuildDecisions.navigation.AppNavigation
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.ui.theme.BuildDecisionsTheme
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            BuildDecisionsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BDColors.Background
                ) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
