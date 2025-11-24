package com.tanuh.phq9.presentation.history

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanuh.phq9.domain.model.Submission
import com.tanuh.phq9.domain.usecase.GetHistoryUseCase
import com.tanuh.phq9.domain.usecase.LogoutUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getHistoryUseCase: GetHistoryUseCase,
    private val logoutUserUseCase: LogoutUserUseCase
) : ViewModel() {

    private val _submissions = mutableStateOf<List<Submission>>(emptyList())
    val submissions: State<List<Submission>> = _submissions

    private val _logoutTriggered = mutableStateOf(false)
    val logoutTriggered: State<Boolean> = _logoutTriggered

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            getHistoryUseCase().collectLatest {
                _submissions.value = it
            }
        }
    }

    fun onLogoutClick() {
        viewModelScope.launch {
            logoutUserUseCase()
            _logoutTriggered.value = true
        }
    }
}
