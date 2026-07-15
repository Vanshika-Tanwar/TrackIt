package com.example.trackit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.trackit.navigation.MainNavHost
import com.example.trackit.ui.AuthState
import com.example.trackit.ui.RootViewModel
import com.example.trackit.ui.auth.AuthScreen
import com.example.trackit.ui.components.LoadingScreen
import com.example.trackit.ui.theme.TrackItTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val rootViewModel: RootViewModel = hiltViewModel()
            val state by rootViewModel.authState.collectAsState()

            when (state) {
                is AuthState.Loading -> LoadingScreen()
                is AuthState.SignedOut -> AuthScreen(onSignedIn = { rootViewModel.checkAuthState() })
                is AuthState.SignedIn-> MainNavHost()
            }
        }
    }
}



