package com.nyp.scaffoldingapp.ui.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.data.UserApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

class UserViewModel : ViewModel()
{

    // Private and mutable inside; public and read-only outside.
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    init
    {
        load()
    }

    fun load()
    {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try
            {
                val user = UserApi.fetchUser()
                _state.value = UiState.Ready(user)
            }
            catch (e: SocketTimeoutException)
            { // 1. too slow
                _state.value = UiState.Failed("The server took too long to answer. Try again.")
            }
            catch (e: CancellationException)
            { // 2. the ViewModel is closing
                throw e
            }
            catch (e: Exception)
            { // 3. everything else
                _state.value = UiState.Failed("No connection. Check your network and try again.")
            }
        }
    }
}
