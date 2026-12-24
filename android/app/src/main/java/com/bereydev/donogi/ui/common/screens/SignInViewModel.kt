package com.bereydev.donogi.ui.common.screens

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.R
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.ui.common.screens.SignInEvent.OnErrorsClean
import com.bereydev.donogi.ui.common.screens.SignInEvent.OnLoginClick
import com.bereydev.donogi.ui.common.screens.SignInEvent.OnUserEmailChange
import com.bereydev.donogi.ui.common.screens.SignInEvent.OnUserPasswordChange
import com.bereydev.donogi.utils.UiText
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    private val eventChannel = Channel<SignInViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onEvent(signInEvent: SignInEvent) {
        when(signInEvent) {
            is OnUserEmailChange -> handleOnUserEmailChange(signInEvent.email)
            is OnUserPasswordChange -> handleOnUserPasswordChange(signInEvent.password)
            OnLoginClick -> handleOnLoginClick()
            OnErrorsClean -> handleOnErrorsClean()
        }
    }

    private fun handleOnLoginClick() {
        val email = state.value.userEmail
        val password = state.value.userPassword
        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _state.update {
                it.copy(
                    emailError = UiText.StringResource(R.string.invalid_email_error),
                    passwordError = if(email.isBlank()) UiText.StringResource(R.string.empty_password_error) else null
                )
            }
        } else if(email.isNotBlank() && password.isNotBlank()) {
            viewModelScope.launch {
                _state.update { it.copy(isLoading = true) }
                suspendRunCatching {
                    authRepository.loginWithEmail(
                        email = email,
                        password = password
                    )
                    _state.update { it.copy(isLoggedIn = true, isLoading = false) }
                }.onFailure {
                    if(it is AuthException) {
                        withContext(dispatcherHolder.Main.immediate) {
                            eventChannel.send(SignInViewModelEvent.EmailOrPasswordInvalidError)
                        }
                    }
                    Timber.e(it, "Sign in error")
                    _state.update { it.copy(isLoggedIn = false, isLoading = false) }
                }
            }

        } else {
            _state.update {
                it.copy(
                    emailError = if (email.isBlank()) UiText.StringResource(R.string.empty_email_error) else null,
                    passwordError = if (password.isBlank()) {
                        UiText.StringResource(R.string.empty_password_error)
                    } else null
                )
            }
        }
    }

    private fun handleOnUserEmailChange(email: String) {
        _state.update {
            it.copy(
                userEmail = email,
                emailError = null
            )
        }
    }

    private fun handleOnUserPasswordChange(password: String) {
        _state.update {
            it.copy(
                userPassword = password,
                passwordError = null
            )
        }
    }

    private fun handleOnErrorsClean() {
        _state.update {
            it.copy(
                emailError = null,
                passwordError = null
            )
        }
    }
}

data class SignInState(
    val isLoading: Boolean = false,
    val userEmail: String = "",
    val userPassword: String = "",
    val isLoggedIn: Boolean = false,
    val emailError: UiText? = null,
    val passwordError: UiText? = null
)

sealed interface SignInEvent {
    data class OnUserEmailChange(val email: String) : SignInEvent
    data class OnUserPasswordChange(val password: String) : SignInEvent
    data object OnLoginClick : SignInEvent
    data object OnErrorsClean : SignInEvent
}

sealed interface SignInViewModelEvent {
    data object EmailOrPasswordInvalidError : SignInViewModelEvent
}
