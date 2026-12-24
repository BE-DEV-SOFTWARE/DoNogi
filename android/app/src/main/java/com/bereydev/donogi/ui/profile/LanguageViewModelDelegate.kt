package com.bereydev.donogi.ui.profile

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.repository.LanguageRepository
import com.bereydev.donogi.utils.suspendRunCatching
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class LanguageViewModelDelegateImpl @Inject constructor(
    private val languageRepository: LanguageRepository
): LanuguageViewModelDelegate {

    private val _languageState = MutableStateFlow<LanguageSheetState>(LanguageSheetState())
    override val languageState: StateFlow<LanguageSheetState> = _languageState.asStateFlow()

    private val eventChannel = Channel<LanguageIntent>(Channel.BUFFERED)
    override val eventsFlow = eventChannel.receiveAsFlow()

    private fun saveLanguage(language: LanguageUiModel, viewModelScope: CoroutineScope) {
        viewModelScope.launch {
            suspendRunCatching {
                languageRepository.updateUserLanguage(language.locale.language)
                languageRepository.setAppLocale(language.locale)
                _languageState.update {
                    it.copy(
                        currentLanguage = language
                    )
                }
                eventChannel.send(LanguageIntent.OnLanguageUpdated(language))
            }.onFailure {
                Timber.e(it, "Error while updating language")
                _languageState.update {
                    it.copy(
                        isError = true
                    )
                }
            }
        }
    }

    override fun <T> T.handleLanguageEvent(event: LanguageEvent) where T : ViewModel {
        when (event) {
            is LanguageEvent.OnLanguageSelected -> {
                saveLanguage(event.language, viewModelScope)
            }
        }
    }

    override fun <T> T.getLanguages() where T : ViewModel {
        viewModelScope.launch {
            val languageModels = languageRepository.getLanguages()
            val languageUiModels = languageModels.toUiModel()
            val currentLanguageModel = languageModels.firstOrNull {
                it.isCurrent
            }?.toUiModel()

            _languageState.update {
                it.copy(
                    availableLanguages = languageUiModels,
                    currentLanguage = currentLanguageModel
                )
            }
        }
    }
}

data class LanguageSheetState(
    val currentLanguage: LanguageUiModel? = null,
    val availableLanguages: List<LanguageUiModel> = emptyList(),
    val isError: Boolean = false,
    val isLoading: Boolean = false,
)

sealed interface LanguageEvent : ProfileEvent {
    data class OnLanguageSelected(val language: LanguageUiModel): LanguageEvent
}

sealed interface LanguageIntent : ProfileIntent {
    data class OnLanguageUpdated(val language: LanguageUiModel): LanguageIntent
}

data class LanguageUiModel(
    val languageName: String,
    @DrawableRes val flagRes: Int,
    val locale: Locale
)

interface LanuguageViewModelDelegate {

    val languageState: StateFlow<LanguageSheetState>
    val eventsFlow: Flow<LanguageIntent>

    fun <T> T.handleLanguageEvent(event: LanguageEvent) where T : ViewModel
    fun <T> T.getLanguages() where T : ViewModel
}
