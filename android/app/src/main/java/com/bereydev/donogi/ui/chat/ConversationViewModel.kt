package com.bereydev.donogi.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.Conversation
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.MessagesRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.TimeFormatter
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ConversationScreenState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isAuthError: Boolean = false,
    val isUserLoggedIn: Boolean = true,
    val userId: String? = null,
    val conversations: List<Conversation> = emptyList()
)

sealed class ConversationEvent {
    data object Init : ConversationEvent()
}

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val messagesRepository: MessagesRepository,
    private val timeFormatter: TimeFormatter
) : ViewModel() {

    private val _state = MutableStateFlow(ConversationScreenState())
    val state = _state.asStateFlow()

    fun onEvent(event: ConversationEvent) {
        when (event) {
            ConversationEvent.Init -> init()
        }
    }

    private fun init() {
        _state.update {
            it.copy(
                isAuthError = false,
                isError = false,
                isLoading = true
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                val user = userRepository.fetchUser()
                _state.update { oldState ->
                    oldState.copy(
                        isUserLoggedIn = user.isUser(),
                        userId = user.id
                    )
                }
                if(state.value.isUserLoggedIn) {
                    fetchConversations()
                }
                _state.update { it.copy(isLoading = false) }
            }.onFailure {
                if(it is AuthException) {
                    Timber.e("$it")
                    _state.update { it.copy(isAuthError = true) }
                } else {
                    Timber.e(it.message)
                    _state.update { it.copy(isError = true) }
                }
            }
        }
    }

    private fun fetchConversations() {
        viewModelScope.launch {
            suspendRunCatching {
                val conversations = messagesRepository.fetchConversations()
                val mappedConversations = conversations.map {
                    it.copy(
                        lastMessageTime = timeFormatter.getReadableComponentPublishTime(it.lastMessageTime).orEmpty()
                    )
                }
                _state.update { it.copy(conversations = mappedConversations) }
            }.onFailure {
                Timber.e(it, "Error fetching conversations")
                _state.update { it.copy(isLoading = false, isError = true) }
            }
        }
    }
}
