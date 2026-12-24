package com.bereydev.donogi.ui.profile.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
}

data class EditProfileState(
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val username: String = "",
    val email: String = "",
    val isUserLoggedIn: Boolean = true,
)
