package com.bereydev.donogi.ui.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.ConversationState
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.repository.MessagesRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.utils.TimeFormatter
import com.bereydev.donogi.utils.suspendRunCatching
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.Duration
import javax.inject.Inject

data class MessagesScreenState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isAuthError: Boolean = false,
    val isUserLoggedIn: Boolean = true,
    val conversation: ConversationState = ConversationState(), // fixme RENAME
)

sealed interface MessageScreenEvent {
    data object Init : MessageScreenEvent
    data class OnSendMessage(val content: String): MessageScreenEvent
    data object OnBlockUserClick : MessageScreenEvent
    data object OnReportClick : MessageScreenEvent
}

sealed interface MessagesViewModelEvent {
    data object UserBlocked : MessagesViewModelEvent
    data object Reported : MessagesViewModelEvent
}

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val messagesRepository: MessagesRepository,
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle,
    private val timeFormatter: TimeFormatter,
    private val dispatcherHolder: CoroutineDispatcherHolder
) : ViewModel() {

    // fixme maybe keep it in state, OR MAYBE JUST HAVE SEPEARATE VM FOR MESSAGES FROM AD SCREEN?
    private var currentConversationId: String = ""

    private val advertisementId by lazy {
        savedStateHandle.get<String>("adId")
    }

    private val conversationId by lazy {
        savedStateHandle.get<String>("conversationId")
    }

    private val userId by lazy {
        savedStateHandle.get<String>("userId")
    }

    private val _state = MutableStateFlow(MessagesScreenState())
    val state = _state.asStateFlow()

    private val eventChannel = Channel<MessagesViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    private var fetchMessagesJob: Job? = null
    private var fetchingMessagesInProgress: Boolean = false

//    init {
//        init()
//    }

    fun onEvent(event: MessageScreenEvent) {
        when (event) {
            MessageScreenEvent.Init -> init()
            is MessageScreenEvent.OnSendMessage -> sendMessage(event.content)
            MessageScreenEvent.OnBlockUserClick -> handleOnBlockUserClick()
            MessageScreenEvent.OnReportClick -> handleOnReportClick()
        }
    }

    private fun init() {
        viewModelScope.launch {
            suspendRunCatching {
                val user = userRepository.fetchUser()
                _state.update { oldState ->
                    oldState.copy(
                        isUserLoggedIn = user.isUser()
                    )
                }
                if(state.value.isUserLoggedIn) {
                    // we have this data when we are coming from ad
                    conversationId?.let {
                        currentConversationId = it
                        startFetchingMessages(it)
                    }
                    // we have this data when we are coming from conversations
                    advertisementId?.let {
                        createEmptyConversation(it)
                    }
                }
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

    private fun sendMessage(content: String) {
        if (content.isNotBlank()) {
            viewModelScope.launch {
                suspendRunCatching {
                    _state.update { it.copy(isLoading = true) }
                    val result = messagesRepository.sendMessage(
                        currentConversationId,
                        content,
                        userId!!
                    )
                    _state.value.conversation.onNewMessage(
                        result.copy(
                            time = timeFormatter.getReadableComponentPublishTime(result.time).orEmpty()
                        )
                    )
                    _state.update {
                        it.copy(
                            isLoading = false,
                            conversation = it.conversation.copy(
                                initialMessages = it.conversation.messages
                            ),
                        )
                    }
                }.onFailure {
                    _state.update { it.copy(isLoading = false, isError = true) }
                    Timber.e(it, "Failed to send message")
                }
            }
        }
    }

    private fun handleOnBlockUserClick() {
        viewModelScope.launch {
            withContext(dispatcherHolder.Main.immediate) {
                eventChannel.send(MessagesViewModelEvent.UserBlocked)
            }
        }
    }

    private fun handleOnReportClick() {
        viewModelScope.launch {
            withContext(dispatcherHolder.Main.immediate) {
                eventChannel.send(MessagesViewModelEvent.Reported)
            }
        }
    }

    private fun createEmptyConversation(advertisementId: String) {
        viewModelScope.launch {
            suspendRunCatching {
                _state.update { it.copy(isLoading = true) }
                val newConversation = messagesRepository.createEmptyConversation(advertisementId)
                currentConversationId = newConversation.id
                // check for existing messages if we have already created conversation before
                val existingMessages = messagesRepository.fetchConversationMessages(newConversation.id, userId!!)
                _state.update {
                    it.copy(
                        isLoading = false,
                        conversation = existingMessages
                    )
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false, isError = true) }
                Timber.e(it, "Failed to create empty conversation")
            }
        }
    }

    private fun startFetchingMessages(conversationId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            fetchingMessagesInProgress = true
            markRead(conversationId)
            fetchMessages(conversationId)
            fetchingMessagesInProgress = false
            _state.update { it.copy(isLoading = false) }
        }
        fetchMessagesJob = viewModelScope.launch {
            while(true) {
                if(!fetchingMessagesInProgress) {
                    delay(duration = Duration.ofSeconds(15))
                    fetchingMessagesInProgress = true
                    markRead(conversationId)
                    fetchMessages(conversationId)
                    fetchingMessagesInProgress = false
                } else {
                    delay(duration = Duration.ofSeconds(3))
                }
            }
        }
    }

    private suspend fun markRead(conversationId: String) {
        suspendRunCatching {
            messagesRepository.markConversationRead(conversationId)
        }.onFailure {
            Timber.e(it, "Failed to mark conversation as read")
        }
    }

    private suspend fun fetchMessages(conversationId: String) {
        suspendRunCatching {
            val conversation = messagesRepository
                .fetchConversationMessages(conversationId, userId!!)
            val conversationMapped = withContext(dispatcherHolder.Default) {
                conversation.copy(
                    initialMessages = conversation.initialMessages.map {
                        it.copy(
                            time = timeFormatter.getReadableComponentPublishTime(it.time).orEmpty()
                        )
                    }
                )
            }
            _state.update {
                it.copy(conversation = conversationMapped)
            }
        }.onFailure {
            _state.update { it.copy(isLoading = false, isError = true) }
            Timber.e(it, "Failed to fetch messages")
        }
    }

    override fun onCleared() {
        fetchMessagesJob?.cancel()
    }
}
