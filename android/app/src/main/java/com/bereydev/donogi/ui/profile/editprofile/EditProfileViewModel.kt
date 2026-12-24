package com.bereydev.donogi.ui.profile.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.network.model.UpdateUserDto
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _editProfileState = MutableStateFlow(EditProfileState())
    val editProfileState: StateFlow<EditProfileState> = _editProfileState.asStateFlow()

    init {
        fetchUser()
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            EditProfileEvent.OnGenerateUniqueUserNameEvent -> {
                generateUniqueUserName()
            }
            is EditProfileEvent.OnNewNicknameInput -> {
                _editProfileState.update {
                    it.copy(
                        nicknameToUpdate = event.nickname
                    )
                }
            }
            is EditProfileEvent.OnSaveNickname -> {
                updateUser(
                    nickname = _editProfileState.value.nicknameToUpdate
                )
            }

            is EditProfileEvent.OnNewEmailInput -> {
                _editProfileState.update {
                    it.copy(
                        emailToUpdate = event.email
                    )
                }
            }
            is EditProfileEvent.OnConfirmEmail -> {
                updateUser(
                    email = _editProfileState.value.emailToUpdate
                )
            }
            is EditProfileEvent.OnChangePassword -> {
                updateUser(
                    password = event.password // _editProfileState.value.password
                )
            }
        }
    }

    private fun updateUser(
        nickname: String? = null,
        email: String? = null,
        password: String? = null,
        language: String? = null
    ) {
        viewModelScope.launch {
            _editProfileState.update { it.copy(isLoading = true) }
            suspendRunCatching {
                val updatedUserResponse = userRepository.updateUser(
                    UpdateUserDto(
                        email = email,
                        password = password,
                        language = language
                    )
                )
                _editProfileState.update {
                    it.copy(
                        isLoading = false,
                        username = updatedUserResponse.username.orEmpty(),
                        email = updatedUserResponse.email.orEmpty(),
                        nicknameToUpdate = null,
                        emailToUpdate = null
                    )
                }
            }.onFailure {
                _editProfileState.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }

    private fun fetchUser() {
        viewModelScope.launch {
            suspendRunCatching {
                _editProfileState.update {
                    it.copy(
                        isLoading = true
                    )
                }
                val user = userRepository.fetchUser()
                _editProfileState.update {
                    it.copy(
                        username = user.username.orEmpty(),
                        email = user.email.orEmpty(),
                        isLoading = false,
                        isError = false,
                        isUserLoggedIn = user.isUser()
                    )
                }
            }.onFailure {
                _editProfileState.update {
                    it.copy(
                        isError = true,
                        isLoading = false
                    )
                }
                Timber.e("Error fetching user: $it")
            }
        }
    }

    private fun generateUniqueUserName() {
        _editProfileState.update {
            it.copy(isLoading = true)
        }
        viewModelScope.launch {
            suspendRunCatching {
                val uniqueUserName = userRepository.generateUniqueUsername()
                _editProfileState.update {
                    it.copy(
                        nicknameToUpdate = uniqueUserName,
                        isLoading = false
                    )
                }
            }.onFailure {
                _editProfileState.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
            }
        }
    }
}

data class EditProfileState(
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val username: String = "",
    val nicknameToUpdate: String? = null,
    val email: String = "",
    val emailToUpdate: String? = null,
    val passwordPlaceholder: String = "12345678",
    val isUserLoggedIn: Boolean = true,
)

sealed interface EditProfileEvent {
    data class OnNewNicknameInput(val nickname: String) : EditProfileEvent
    data class OnNewEmailInput(val email: String) : EditProfileEvent
    data class OnSaveNickname(val nickname: String) : EditProfileEvent
    data class OnConfirmEmail(val email: String) : EditProfileEvent

    data object OnGenerateUniqueUserNameEvent : EditProfileEvent
    data class OnChangePassword(val password: String) : EditProfileEvent
}
