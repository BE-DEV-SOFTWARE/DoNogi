package com.bereydev.donogi.ui.common.screens

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.R
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.utils.UiText
import com.bereydev.donogi.utils.suspendRunCatching
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.network.DataLoadingException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/** Log in or register with a 6 digit code sent by email */
@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    fun onEvent(signInEvent: SignInEvent) {
        when (signInEvent) {
            is SignInEvent.OnEmailChange -> _state.update {
                it.copy(email = signInEvent.email.trim(), error = null)
            }
            is SignInEvent.OnCodeChange -> _state.update {
                it.copy(code = signInEvent.code.filter(Char::isDigit).take(CODE_LENGTH), error = null)
            }
            SignInEvent.OnChangeEmailClick -> _state.update {
                it.copy(isCodeSent = false, code = "", error = null)
            }
            SignInEvent.OnContinueClick -> if (state.value.isCodeSent) logIn() else requestCode()
        }
    }

    private fun requestCode() {
        val email = state.value.email
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(UiText.StringResource(R.string.invalid_email_error))
            return
        }
        launchWithLoading {
            authRepository.requestCode(email)
            _state.update { it.copy(isCodeSent = true) }
        }
    }

    private fun logIn() {
        val (email, code) = state.value
        if (code.length != CODE_LENGTH) {
            showError(UiText.StringResource(R.string.invalid_code_error))
            return
        }
        launchWithLoading {
            authRepository.logIn(email, code)
            _state.update { it.copy(isLoggedIn = true) }
        }
    }

    private fun launchWithLoading(block: suspend () -> Unit) {
        if (state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            suspendRunCatching { block() }.onFailure { throwable ->
                Timber.e(throwable, "Sign in error")
                showError(throwable.toUiText())
            }
            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun showError(error: UiText) = _state.update { it.copy(error = error) }

    // The API writes these messages in the language of the user
    private fun Throwable.toUiText(): UiText = when (this) {
        is AuthException, is DataLoadingException -> UiText.DynamicString(message.orEmpty())
        else -> UiText.StringResource(R.string.connection_error)
    }

    private companion object {
        const val CODE_LENGTH = 6
    }
}

data class SignInState(
    val email: String = "",
    val code: String = "",
    val isCodeSent: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: UiText? = null
)

sealed interface SignInEvent {
    data class OnEmailChange(val email: String) : SignInEvent
    data class OnCodeChange(val code: String) : SignInEvent
    data object OnContinueClick : SignInEvent
    data object OnChangeEmailClick : SignInEvent
}
