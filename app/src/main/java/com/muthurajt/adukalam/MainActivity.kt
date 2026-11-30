package com.muthurajt.adukalam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.muthurajt.adukalam.ui.home.HomeScreen
import com.muthurajt.adukalam.ui.theme.AdukalamTheme
import com.muthurajt.adukalam.ui.welcome.WelcomeScreen

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdukalamTheme {
                val isWelcomeCompleted by viewModel.isWelcomeCompleted.collectAsState()

                if (isWelcomeCompleted) {
                    HomeScreen(
                        onResetWelcomeClick = { viewModel.resetWelcome() }
                    )
                } else {
                    WelcomeScreen(
                        onGetStartedClick = { viewModel.completeWelcome() }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    AdukalamTheme {
        WelcomeScreen(onGetStartedClick = {})
    }
}
