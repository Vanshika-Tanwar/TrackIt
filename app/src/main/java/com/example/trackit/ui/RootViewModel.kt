package com.example.trackit.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


sealed class AuthState {
    object Loading : AuthState()
    object SignedOut : AuthState()
    object SignedIn : AuthState()
}

@HiltViewModel
class RootViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthState()
    }

    fun checkAuthState() {
        _authState.value = if (auth.currentUser != null) AuthState.SignedIn
        else AuthState.SignedOut
    }
}