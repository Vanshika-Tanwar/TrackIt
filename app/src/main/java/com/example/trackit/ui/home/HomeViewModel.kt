package com.example.trackit.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackit.data.model.AppStatus
import com.example.trackit.data.model.Application
import com.example.trackit.data.repository.ApplicationRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


enum class SortOrder { NEWEST_FIRST, OLDEST_FIRST}
data class HomeUiState(
    val applications : List<Application> = emptyList(),
    val isLoading : Boolean = true,
    val sortOrder: SortOrder = SortOrder.NEWEST_FIRST,
    val userName :String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ApplicationRepository,
    private val auth : FirebaseAuth
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState : StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val name = auth.currentUser?.displayName?.split(" ")?.first() ?: "there"
        _uiState.value = _uiState.value.copy(userName = name)
        loadApplications()
    }

    private fun loadApplications(){
        viewModelScope.launch {
            repository.getApplications().collect {
                list ->
                _uiState.value = _uiState.value.copy(
                    applications = sortedList(list, _uiState.value.sortOrder),
                    isLoading = false
                )
            }
        }
    }
    fun toggleSortOrder() {
        val newOrder = if (_uiState.value.sortOrder == SortOrder.NEWEST_FIRST)
            SortOrder.OLDEST_FIRST else SortOrder.NEWEST_FIRST
        _uiState.value = _uiState.value.copy(
            sortOrder = newOrder,
            applications = sortedList(_uiState.value.applications, newOrder)
        )
    }

    fun deleteApplication(applicationId: String) {
        viewModelScope.launch {
            repository.deleteApplication(applicationId)
        }
    }

    private fun sortedList(list: List<Application>, order: SortOrder) =
        if (order == SortOrder.NEWEST_FIRST)
            list.sortedByDescending { it.dateApplied }
        else
            list.sortedBy { it.dateApplied }

    val appliedCount get() = _uiState.value.applications.size
    val outreachCount get() = _uiState.value.applications.count { it.outreachDone }
    val interviewCount get() = _uiState.value.applications.count { it.status == AppStatus.INTERVIEWED }

}