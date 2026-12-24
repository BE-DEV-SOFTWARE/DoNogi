package com.bereydev.donogi.ui.common.screens

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.R
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.ui.common.screens.SignUpEvent.OnContinueClick
import com.bereydev.donogi.ui.common.screens.SignUpEvent.OnErrorsClean
import com.bereydev.donogi.ui.common.screens.SignUpEvent.OnUserEmailChange
import com.bereydev.donogi.ui.common.screens.SignUpEvent.OnUserPasswordChange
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
class SignUpViewModel @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignUpState())
    val state: StateFlow<SignUpState> = _state.asStateFlow()

    private val eventChannel = Channel<SignUpViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onEvent(signUpEvent: SignUpEvent) {
        when(signUpEvent) {
            is OnUserEmailChange -> handleOnUserEmailChange(signUpEvent.email)
            is OnUserPasswordChange -> handleOnUserPasswordChange(signUpEvent.password)
            OnContinueClick -> handleOnContinueClick()
            OnErrorsClean -> handleOnErrorsClean()
        }
    }

    private fun handleOnContinueClick() {
        _state.update { it.copy(isLoading = true) }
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
                suspendRunCatching {
                    authRepository.registerWithEmail(
                        email = email,
                        password = password
                    )
                    _state.update { it.copy(isLoggedIn = true, isLoading = false) }
                }.onFailure {
                    withContext(dispatcherHolder.Main.immediate) {
                        eventChannel.send(
                            when(it) {
                                is AuthException -> {
                                    SignUpViewModelEvent.EmailOrPasswordInvalidError
                                }
                                else -> {
                                    SignUpViewModelEvent.EmailAlreadyTakenError
                                }
                            }
                        )
                    }

                    Timber.e(it, "Sign up error")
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

data class SignUpState(
    val isLoading: Boolean = false,
    val userEmail: String = "",
    val userPassword: String = "",
    val isLoggedIn: Boolean = false,
    val emailError: UiText? = null,
    val passwordError: UiText? = null
)

sealed interface SignUpEvent {
    data class OnUserEmailChange(val email: String) : SignUpEvent
    data class OnUserPasswordChange(val password: String) : SignUpEvent
    data object OnContinueClick : SignUpEvent
    data object OnErrorsClean : SignUpEvent
}

sealed interface SignUpViewModelEvent {
    data object EmailOrPasswordInvalidError : SignUpViewModelEvent
    data object EmailAlreadyTakenError : SignUpViewModelEvent
}

